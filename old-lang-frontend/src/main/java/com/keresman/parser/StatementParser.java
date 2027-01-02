package com.keresman.parser;

import com.keresman.diagnostics.SourcePosition;
import com.keresman.diagnostics.SyntaxException;
import com.keresman.diagnostics.TypeException;
import com.keresman.diagnostics.UndeclaredSymbolException;
import com.keresman.environment.Environment;
import com.keresman.inter.expr.Access;
import com.keresman.inter.expr.ArrayElementId;
import com.keresman.inter.expr.Constant;
import com.keresman.inter.expr.Expr;
import com.keresman.inter.expr.FieldAccess;
import com.keresman.inter.expr.Id;
import com.keresman.inter.expr.Rel;
import com.keresman.inter.expr.Temp;
import com.keresman.inter.expr.TypeIs;
import com.keresman.inter.expr.Unwrap;
import com.keresman.inter.stmt.Assign;
import com.keresman.inter.stmt.AssignField;
import com.keresman.inter.stmt.Break;
import com.keresman.inter.stmt.Do;
import com.keresman.inter.stmt.Dotimes;
import com.keresman.inter.stmt.Else;
import com.keresman.inter.stmt.FatalError;
import com.keresman.inter.stmt.Foreach;
import com.keresman.inter.stmt.If;
import com.keresman.inter.stmt.PopRecover;
import com.keresman.inter.stmt.Return;
import com.keresman.inter.stmt.Seq;
import com.keresman.inter.stmt.SetElem;
import com.keresman.inter.stmt.Stmt;
import com.keresman.inter.stmt.Switch;
import com.keresman.inter.stmt.Typecase;
import com.keresman.inter.stmt.TryRecover;
import com.keresman.inter.stmt.Unless;
import com.keresman.inter.stmt.DoUntil;
import com.keresman.inter.stmt.While;
import com.keresman.inter.stmt.Warn;
import com.keresman.inter.stmt.WindowClose;
import com.keresman.inter.stmt.WindowScope;
import com.keresman.types.Array;
import com.keresman.types.Num;
import com.keresman.types.Real;
import com.keresman.types.Tag;
import com.keresman.types.Token;
import com.keresman.types.Type;
import com.keresman.types.TypeUtils;
import com.keresman.types.WindowType;
import com.keresman.types.Word;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Parses blocks, declarations and statements.
 *
 * <p>Nested blocks get their own Environment, chained to the enclosing one.
 * Loops and switches register themselves in {@code Stmt.ENCLOSING} while
 * their body is parsed, so that a break inside knows what to leave.
 *
 * <p>In a dotimes header the type defaults to int and the iterator name
 * defaults to {@code it}. A leading type or identifier is consumed as the
 * optional declaration, so an implicit-iterator count cannot start with a
 * bare ID.
 *
 * <p>An assignment's {@code =} is optional, but when it is written the
 * statement must end with {@code ;}. Without it the {@code ;} is optional.
 */
final class StatementParser {

    @FunctionalInterface
    private interface Parse<T> {
        T get() throws IOException;
    }

    private final TokenStream in;
    private final ParseContext ctx;
    private final TypeParser types;
    private final ExpressionParser exprs;

    StatementParser(TokenStream in, ParseContext ctx, TypeParser types, ExpressionParser exprs) {
        this.in = in;
        this.ctx = ctx;
        this.types = types;
        this.exprs = exprs;
    }

    Stmt block() throws IOException {
        in.match('{');
        return blockAfterOpen();
    }

    Stmt blockAfterOpen() throws IOException {
        Environment enclosing = ctx.symbols;
        ctx.symbols = new Environment(ctx.symbols);

        try {
            Stmt body = statements();
            in.match('}');
            return body;
        } finally {
            ctx.symbols = enclosing;
        }
    }

    private Stmt statements() throws IOException {
        List<Stmt> parsed = new ArrayList<>();

        declarations();
        while (!in.is('}')) {
            parsed.add(statement());
            declarations();
        }

        Stmt result = Stmt.NULL;
        for (int i = parsed.size() - 1; i >= 0; i--) {
            result = new Seq(parsed.get(i), result);
        }
        return result;
    }

    /**
     * Reads declarations. Each one adds an entry to the current symbol table
     * and reserves storage for the variable, starting at the next free
     * relative address.
     */
    private void declarations() throws IOException {
        while (in.is(Tag.BASIC)) {
            Type type = types.type();
            SourcePosition position = in.getLookaheadPosition();
            Word name = in.matchIdentifier();

            ctx.symbols.put(name, new Id(name, type, ctx.allocateStorage(type.getWidth()), position));
        }
    }

   private Stmt statement() throws IOException {
        return switch (in.getLookahead().getTag()) {
            case ';' -> {
                in.move();
                yield Stmt.NULL;
            }
            case Tag.IF -> ifStatement();
            case Tag.UNLESS -> unlessStatement();
            case Tag.DOWHILE -> dowhileStatement();
            case Tag.DOUNTIL -> dountil();
            case Tag.FOR -> forStatement();
            case Tag.SWITCH -> switchStatement();
            case Tag.DOOPTION -> dooptionStatement();
            case Tag.TYPECASE -> typecaseStatement();
            case Tag.DO -> doStatement();
            case Tag.DOTIMES -> dotimesStatement();
            case Tag.FOREACH -> foreachStatement();
            case Tag.BREAK -> breakStatement();
            case Tag.TRYRECOVER -> tryRecoverStatement();
            case Tag.WARN -> warnStatement();
            case Tag.ERROR -> errorStatement();
            case Tag.RETURN -> returnStatement();
            case '{' -> block();
            default -> ctx.isWindowTypeName(in.getLookahead())
                    ? windowScopeStatement()
                    : assignment();
        };
    }

    /**
     * Runs {@code body} with {@code target} registered as the statement that
     * a {@code break} leaves, restoring the previous target afterwards.
     */
    private <T> T enclosedBy(Stmt target, Parse<T> body) throws IOException {
        Stmt previous = Stmt.ENCLOSING;
        Stmt.ENCLOSING = target;
        try {
            return body.get();
        } finally {
            Stmt.ENCLOSING = previous;
        }
    }

    /**
     * Parses an instance declaration whose block owns its lifetime.
     */
    private Stmt windowScopeStatement() throws IOException {
        WindowType windowType = ctx.windowTypes.get(TokenStream.toLexeme(in.getLookahead()));
        in.move();
        SourcePosition position = in.getLookaheadPosition();
        Word name = in.matchIdentifier();

        Id instance = new Id(name, windowType, ctx.allocateStorage(windowType.getWidth()), position);

        Environment enclosingSymbols = ctx.symbols;
        ctx.symbols = new Environment(ctx.symbols);
        ctx.symbols.put(name, instance);

        ctx.activeCleanups.add(new ParseContext.ActiveCleanup(
                new WindowClose(instance, windowType), Stmt.ENCLOSING));
        try {
            return WindowScope.builder()
                    .instance(instance)
                    .type(windowType)
                    .body(block())
                    .build();
        } finally {
            ctx.activeCleanups.remove(ctx.activeCleanups.size() - 1);
            ctx.symbols = enclosingSymbols;
        }
    }

    private Stmt returnStatement() throws IOException {
        SourcePosition position = in.getLookaheadPosition();
        in.match(Tag.RETURN);
        if (!ctx.inFunction) {
            throw new SyntaxException(position, "return is only valid inside a function");
        }

        Expr value = in.is('}') || in.is(';') ? null : exprs.bool();

        if (ctx.currentReturnType == null && value != null) {
            throw new SyntaxException(position, "void function cannot return a value");
        }
        if (ctx.currentReturnType != null && value == null) {
            throw new SyntaxException(position, "function must return a value");
        }
        if (value != null && !TypeUtils.isAssignable(ctx.currentReturnType, value.getType())) {
            throw new SyntaxException(position, "return type does not match function return type");
        }

        ctx.returnSeen = true;
        return new Return(value, position, ctx.cleanupsForReturn());
    }

    /** Parses a break and binds it to the innermost enclosing loop or switch. */
    private Stmt breakStatement() throws IOException {
        SourcePosition position = in.getLookaheadPosition();
        in.match(Tag.BREAK);
        Stmt target = Stmt.ENCLOSING;
        return new Break(target, position, ctx.cleanupsForBreak(target));
    }

    /**
     * Parses a protected block and a recovery block whose local {@code it}
     * receives the warning code.
     */
    private Stmt tryRecoverStatement() throws IOException {
        in.match(Tag.TRYRECOVER);

        ctx.activeCleanups.add(new ParseContext.ActiveCleanup(
                new PopRecover(), Stmt.ENCLOSING));
        Stmt body;
        try {
            body = block();
        } finally {
            ctx.activeCleanups.remove(ctx.activeCleanups.size() - 1);
        }

        Environment enclosingSymbols = ctx.symbols;
        ctx.symbols = new Environment(ctx.symbols);
        try {
            SourcePosition bindingPosition = in.getLookaheadPosition();
            Word bindingName = new Word(Tag.ID, "it");
            Id recoveryCode = new Id(bindingName, Type.INT,
                    ctx.allocateStorage(Type.INT.getWidth()), bindingPosition);
            ctx.symbols.put(bindingName, recoveryCode);
            Stmt recoveryBody = block();
            return TryRecover.builder()
                    .body(body)
                    .recoveryCode(recoveryCode)
                    .recoveryBody(recoveryBody)
                    .build();
        } finally {
            ctx.symbols = enclosingSymbols;
        }
    }

    private Stmt warnStatement() throws IOException {
        SourcePosition position = in.getLookaheadPosition();
        in.match(Tag.WARN);
        Expr code = exprs.bool();
        return new Warn(code, position);
    }

    private Stmt errorStatement() throws IOException {
        SourcePosition position = in.getLookaheadPosition();
        in.match(Tag.ERROR);
        Expr code = exprs.bool();
        return new FatalError(code, position);
    }

    private Stmt ifStatement() throws IOException {
        in.match(Tag.IF);
        Expr condition = exprs.condition();
        Stmt thenBranch = statement();

        if (!in.is(Tag.ELSE)) {
            return new If(condition, thenBranch);
        }

        in.match(Tag.ELSE);
        return Else.builder()
                .condition(condition)
                .thenBranch(thenBranch)
                .elseBranch(statement())
                .build();
    }

    private Stmt unlessStatement() throws IOException {
        in.match(Tag.UNLESS);
        Expr condition = exprs.condition();
        return new Unless(condition, statement());
    }

    private Stmt dowhileStatement() throws IOException {
        in.match(Tag.DOWHILE);
        Expr condition = exprs.condition();

        While loop = new While();
        loop.init(condition, enclosedBy(loop, this::statement));
        return loop;
    }

    private Stmt dountil() throws IOException {
        in.match(Tag.DOUNTIL);
        Expr condition = exprs.condition();

        DoUntil loop = new DoUntil();
        loop.init(condition, enclosedBy(loop, this::statement));
        return loop;
    }

    private Stmt forStatement() throws IOException {
        in.match(Tag.FOR);
        in.match('(');

        Stmt initializer = in.is(';') ? Stmt.NULL : assignment();
        in.match(';');

        Expr condition = in.is(';') ? Constant.TRUE : exprs.bool();
        in.match(';');

        Stmt update = in.is(')') ? Stmt.NULL : assignment();
        in.match(')');

        While loop = new While();
        Stmt body = enclosedBy(loop, this::statement);
        loop.init(condition, update == Stmt.NULL ? body : new Seq(body, update));

        return initializer == Stmt.NULL ? loop : new Seq(initializer, loop);
    }

    private Stmt doStatement() throws IOException {
        in.match(Tag.DO);

        Do loop = new Do();
        Stmt body = enclosedBy(loop, this::statement);

        in.match(Tag.DOWHILE);
        Expr condition = exprs.condition();

        loop.init(condition, body);
        return loop;
    }

    private Stmt dotimesStatement() throws IOException {
        SourcePosition loopPosition = in.getLookaheadPosition();
        in.match(Tag.DOTIMES);
        in.match('{');

        Type type = in.is(Tag.BASIC) ? types.type() : Type.INT;
        SourcePosition variablePosition = in.getLookaheadPosition();
        Word name = in.is(Tag.ID) ? in.matchIdentifier() : new Word(Tag.ID, "it");

        Expr count = exprs.bool();
        in.match('}');

        Id variable = new Id(name, type, ctx.allocateStorage(type.getWidth()), variablePosition);
        Dotimes loop = Dotimes.builder()
                .variable(variable)
                .count(count)
                .sourcePosition(loopPosition)
                .build();

        Environment enclosingSymbols = ctx.symbols;
        ctx.symbols = new Environment(ctx.symbols);
        ctx.symbols.put(name, variable);
        try {
            loop.init(enclosedBy(loop, this::statement));
        } finally {
            ctx.symbols = enclosingSymbols;
        }

        return loop;
    }

    private Stmt foreachStatement() throws IOException {
        SourcePosition loopPosition = in.getLookaheadPosition();
        in.match(Tag.FOREACH);
        in.match('{');
        Expr source = exprs.bool();
        in.match('}');

        if (!(source.getType() instanceof Array arrayType)) {
            throw new TypeException(source.getSourcePosition(), "foreach source must be an array");
        }

        Id arrayId;
        Expr initialOffset;
        if (source instanceof ArrayElementId element) {
            arrayId = element.getArrayId();
            initialOffset = element.getByteOffset();
        } else if (source instanceof Access access) {
            arrayId = access.getArrayId();
            initialOffset = access.getIndexExpr();
        } else if (source instanceof Id id) {
            arrayId = id;
            initialOffset = null;
        } else {
            throw new SyntaxException(source.getSourcePosition(),
                    "foreach source must be an array variable or element");
        }

        Word elementName = new Word(Tag.ID, "it");

        Foreach loop = Foreach.builder()
                .arrayId(arrayId)
                .arrayType(arrayType)
                .initialOffset(initialOffset)
                .elementName(elementName)
                .elementAddress(ctx.allocateStorage(arrayType.getElementType().getWidth()))
                .sourcePosition(loopPosition)
                .build();

        Environment enclosingSymbols = ctx.symbols;
        ctx.symbols = new Environment(ctx.symbols);
        ctx.symbols.put(elementName, loop.getElement());
        try {
            loop.init(enclosedBy(loop, this::statement));
        } finally {
            ctx.symbols = enclosingSymbols;
        }

        return loop;
    }

    private Stmt switchStatement() throws IOException {
        SourcePosition switchPosition = in.getLookaheadPosition();
        in.match(Tag.SWITCH);
        in.match('{');
        Expr value = exprs.bool();
        in.match('}');

        Switch result = Switch.builder()
                .value(value)
                .sourcePosition(switchPosition)
                .build();
        return enclosedBy(result, () -> switchBody(result));
    }

    private Stmt switchBody(Switch target) throws IOException {
        in.match('{');
        List<Switch.CaseArm> cases = new ArrayList<>();
        Set<String> seen = new HashSet<>();

        while (in.is(Tag.CASE)) {
            in.match(Tag.CASE);
            Expr caseValue = caseValue();
            if (!seen.add(caseValue.getType() + ":" + caseValue)) {
                throw new SyntaxException(caseValue.getSourcePosition(),
                        "duplicate switch case value %s".formatted(caseValue));
            }
            in.match(':');

            // An empty arm falls through to the next case.
            Stmt statement = in.is(Tag.CASE) ? Stmt.NULL : statement();
            cases.add(new Switch.CaseArm(caseValue, statement));
        }

        in.match(Tag.MAYBE);
        in.match(':');
        Stmt maybeStatement = statement();
        in.match('}');

        target.init(cases, maybeStatement);
        return target;
    }

    private Expr caseValue() throws IOException {
        SourcePosition position = in.getLookaheadPosition();
        boolean negative = in.is('-');
        if (negative) {
            in.move();
        }

        Token token = in.getLookahead();
        Expr value = switch (token.getTag()) {
            case Tag.NUM -> {
                int number = ((Num) token).getValue();
                yield new Constant(negative ? -number : number, position);
            }
            case Tag.REAL -> {
                float number = ((Real) token).getValue();
                yield new Constant(new Real(negative ? -number : number), Type.FLOAT, position);
            }
            case Tag.TRUE, Tag.FALSE -> {
                if (negative) {
                    throw in.syntaxError("boolean case values cannot be negated");
                }
                yield new Constant(token, Type.BOOL, position);
            }
            default -> throw in.syntaxError("switch cases require numeric or boolean literal values");
        };
        in.move();
        return value;
    }

    private Stmt dooptionStatement() throws IOException {
        SourcePosition dooptionStatement = in.getLookaheadPosition();
        in.match(Tag.DOOPTION);

        List<Switch.CaseArm> arms = new ArrayList<>();
        Stmt maybeStatement = null;

        while (in.is('{')) {
            in.match('{');
            in.match('{');

            if (in.is(Tag.MAYBE)) {
                in.move();
                in.match('}');
                maybeStatement = block();
                in.match('}');
                if (in.is('{')) {
                    throw in.syntaxError("dooption maybe arm must be last");
                }
                break;
            }

            Expr condition = exprs.bool();
            if (!(condition instanceof Rel)) {
                throw in.syntaxError("dooption guards must be relational expressions");
            }
            in.match('}');
            Stmt statement = block();
            in.match('}');
            arms.add(new Switch.CaseArm(condition, statement));
        }

        if (maybeStatement == null) {
            throw new SyntaxException(dooptionStatement, "doption requires a maybe arm");
        }

        Stmt result = maybeStatement;
        for (int i = arms.size() - 1; i >= 0; i--) {
            Switch.CaseArm arm = arms.get(i);
            result = Else.builder()
                    .condition(arm.value())
                    .thenBranch(arm.statement())
                    .elseBranch(result)
                    .build();
        }
        return result;
    }

    /**
     * Parses typecase statement, scopes optional payload bindings to their arm, and
     * lowers the result to a conditional chain over one saved scrutinee.
     */
    private Stmt typecaseStatement() throws IOException {
        SourcePosition typecasePosition = in.getLookaheadPosition();
        in.match(Tag.TYPECASE);

        Expr value = exprs.condition();
        Temp temp = new Temp(value.getType());
        List<Switch.CaseArm> typecaseArms = new ArrayList<>();
        Stmt maybeStatement = null;

        while (in.is('{')) {
            in.match('{');
            in.match('{');

            if (in.is(Tag.MAYBE)) {
                in.move();
                in.match('}');
                Environment enclosingSymbols = ctx.symbols;
                ctx.symbols = new Environment(ctx.symbols);
                try {
                    maybeStatement = block();
                } finally {
                    ctx.symbols = enclosingSymbols;
                }
                in.match('}');
                if (in.is('{')) {
                    throw in.syntaxError("typecase maybe arm must be last");
                }
                break;
            }

            Type armType = types.type();
            SourcePosition bindingPosition = in.getLookaheadPosition();
            Word bindingName = in.is(Tag.ID) ? in.matchIdentifier() : null;
            in.match('}');

            Environment enclosingSymbols = ctx.symbols;
            ctx.symbols = new Environment(ctx.symbols);
            Stmt armStatement;
            try {
                if (bindingName != null) {
                    Id binding = new Id(bindingName, armType,
                            ctx.allocateStorage(armType.getWidth()), bindingPosition);
                    ctx.symbols.put(bindingName, binding);
                    armStatement = new Seq(
                            new Assign(binding, new Unwrap(temp, armType, bindingPosition), bindingPosition),
                            block());
                } else {
                    armStatement = block();
                }
            } finally {
                ctx.symbols = enclosingSymbols;
            }
            in.match('}');
            typecaseArms.add(new Switch.CaseArm(
                    new TypeIs(temp, armType, bindingPosition), armStatement));
        }

        if (maybeStatement == null) {
            throw new SyntaxException(typecasePosition, "typecase requires a default arm");
        }

        Stmt result = maybeStatement;
        for (int i = typecaseArms.size() - 1; i >= 0; --i) {
            Switch.CaseArm arm = typecaseArms.get(i);
            result = Else.builder()
                    .condition(arm.value())
                    .thenBranch(arm.statement())
                    .elseBranch(result)
                    .build();
        }

        return Typecase.builder()
                .value(value)
                .temp(temp)
                .arms(result)
                .build();
    }

    /**
     * Parses an assignment to a variable, an array element or a window field.
     */
    private Stmt assignment() throws IOException {
        SourcePosition namePosition = in.getLookaheadPosition();
        Word name = in.matchIdentifier();

        Id declaration = ctx.symbols.get(name);
        if (declaration == null) {
            FieldAccess field = ctx.implicitFieldAccess(name, namePosition);
            if (field == null) {
                throw new UndeclaredSymbolException(namePosition, name.toString());
            }
            return fieldAssignment(field);
        }

        Id id = ExpressionParser.reference(declaration, name, namePosition);

        if (in.is('.')) {
            return fieldAssignment(exprs.memberAccess(id));
        }

        if (in.is('[')) {
            Access target = exprs.arrayAccess(id);
            SourcePosition position = in.getLookaheadPosition();
            Expr value = exprs.bool();
            return SetElem.builder()
                    .target(target)
                    .value(value)
                    .sourcePosition(position)
                    .build();
        }

        Expr value = exprs.bool();
        return new Assign(id, value, namePosition);
    }

    private Stmt fieldAssignment(FieldAccess target) throws IOException {
        SourcePosition position = in.getLookaheadPosition();
        Expr value = exprs.bool();
        return new AssignField(target, value, position);
    }
}