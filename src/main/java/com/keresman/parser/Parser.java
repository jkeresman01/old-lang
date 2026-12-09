package com.keresman.parser;

import com.keresman.diagnostics.SourcePosition;
import com.keresman.inter.expr.Access;
import com.keresman.inter.expr.And;
import com.keresman.inter.expr.Arith;
import com.keresman.inter.expr.Call;
import com.keresman.inter.expr.Constant;
import com.keresman.inter.expr.Expr;
import com.keresman.inter.expr.FieldAccess;
import com.keresman.inter.expr.Id;
import com.keresman.inter.expr.Not;
import com.keresman.inter.expr.Or;
import com.keresman.inter.expr.Rel;
import com.keresman.inter.expr.Unary;
import com.keresman.inter.stmt.Break;
import com.keresman.inter.stmt.AssignField;
import com.keresman.inter.stmt.Do;
import com.keresman.inter.stmt.Dotimes;
import com.keresman.inter.stmt.Else;
import com.keresman.inter.decls.FunctionDecl;
import com.keresman.inter.stmt.If;
import com.keresman.inter.stmt.Return;
import com.keresman.inter.stmt.Seq;
import com.keresman.inter.stmt.Assign;
import com.keresman.inter.stmt.SetElem;
import com.keresman.inter.stmt.Stmt;
import com.keresman.inter.stmt.Switch;
import com.keresman.inter.stmt.While;
import com.keresman.inter.stmt.WindowClose;
import com.keresman.inter.stmt.WindowScope;
import com.keresman.lexer.Lexer;
import com.keresman.types.Array;
import com.keresman.types.Num;
import com.keresman.types.Real;
import com.keresman.types.Tag;
import com.keresman.types.Token;
import com.keresman.types.Type;
import com.keresman.types.Word;
import com.keresman.types.WindowType;
import com.keresman.environment.Environment;
import com.keresman.diagnostics.SyntaxException;
import com.keresman.diagnostics.UndeclaredSymbolException;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * A recursive-descent parser.
 *
 * Grammar, where a name in lower case is a method of this class:
 *
 * program -> block | functionModule | { functionModule }
 * functionModule -> (function | window)*
 * function -> func ID [(type ID, ...)] [: type] block
 * window -> window ID (type ID)* open() block close() block
 * windowScope -> ID ID block
 * block   -> { decls stmts }
 * decls   -> (type ID ;?)*
 * type    -> basic dims?
 * dims    -> [ NUM ] dims?
 * stmts   -> (stmt)*
 * stmt    -> if { bool } stmt [else stmt]
 *          | while { bool } stmt | do stmt while { bool }
 *          | dotimes { type ID bool } stmt
 *          | switch guardedArm*
 *          | break | return [bool] | windowScope | block | assignment
 * bool    -> join (|| join)*
 * join    -> equality (&& equality)*
 * equality-> rel ((== | !=) rel)*
 * rel     -> expr ((< | <= | >= | >) expr)?
 * expr    -> term ((+ | -) term)*
 * term    -> unary ((* | /) unary)*
 * unary   -> - unary | ! unary | factor
 * factor  -> ( bool ) | { ID bool* } | NUM | REAL | true | false
 *          | ID | ID arrayAccess | ID . ID
 *
 * Each binary level loops, which makes the operators left associative.
 * Relational operators do not chain, so a < b < c is a syntax error.
 *
 * Nested blocks get their own Environment, chained to the enclosing one.
 * Loops register themselves in Stmt.ENCLOSING while their body is parsed, so
 * that a break inside knows which loop to leave.
 *
 * A function module has one outer brace pair and must define a parameterless,
 * valueless {@code main}. Helper functions declare parameters in parentheses,
 * a result type after a colon, and must precede their callers.
 *
 * A window declares fields followed by its {@code open()} and
 * {@code close()} hooks. A scoped instance invokes those hooks on entry and
 * exit; cleanup is emitted for normal completion, {@code break}, and
 * {@code return}.
 */
public class Parser {

    private final Lexer lexer;
    private Token lookahead;
    private SourcePosition lookaheadPosition;
    private Environment symbols;
    private int usedStorage = 0;
    private final Map<String, FunctionInfo> functionTable = new HashMap<>();
    private final List<FunctionDecl> functions = new ArrayList<>();
    private final Map<String, WindowType> windowTypes = new HashMap<>();
    private final List<ActiveWindow> activeWindows = new ArrayList<>();
    private Type currentReturnType;
    private boolean inFunction;
    private boolean returnSeen;
    private WindowType currentWindowType;
    private Id currentWindowSelf;

    /**
     * Creates a parser and reads the first token.
     *
     * @param lexer the token source
     * @throws IOException if the first token cannot be read
     */
    public Parser(Lexer lexer) throws IOException {
        this.lexer = lexer;
        move();
    }

    private void move() throws IOException {
        this.lookahead = lexer.scan();
        this.lookaheadPosition = lexer.getLastTokenPosition();
    }

    /**
     * Aborts parsing with a message that includes the current line.
     * @param message description of the problem
     * @throws SyntaxException always
     */
    public void error(String message) {
        throw new SyntaxException(lookaheadPosition, message);
    }

    /**
     * Consumes the lookahead token if it has the expected tag, otherwise
     * reports a syntax error.
     *
     * @param tag the expected tag
     * @throws IOException if the next token cannot be read
     */
    public void match(int tag) throws IOException {
        if (lookahead.getTag() == tag) {
            move();
        } else {
            error("syntax error, expected tag %s but found %s"
                    .formatted(String.valueOf((char)tag), lookahead));
        }
    }

    /**
     * Parses a whole program and prints its three-address code. The program
     * is one block, bracketed by a begin label and an after label.
     *
     * @throws IOException if the input cannot be read
     */
    public void parse() throws IOException {
        if (lookahead.getTag() == Tag.FUNC || lookahead.getTag() == Tag.WINDOW) {
            functionProgram(false);
            return;
        }

        match('{');
        if (lookahead.getTag() == Tag.FUNC || lookahead.getTag() == Tag.WINDOW) {
            functionProgram(true);
            return;
        }
        Stmt program = blockAfterOpen();
        generateProgram(program);
    }

    private void generateProgram(Stmt program) {
        int beginLabel = program.generateNewLabel();
        int afterLabel = program.generateNewLabel();
        program.emitLabel(beginLabel);
        program.generate(beginLabel, afterLabel);
        program.emitLabel(afterLabel);
    }

    private void functionProgram(boolean braced) throws IOException {
        Environment enclosingSymbols = symbols;
        symbols = new Environment(null);
        while (lookahead.getTag() == Tag.FUNC || lookahead.getTag() == Tag.WINDOW) {
            if (lookahead.getTag() == Tag.WINDOW) {
                windowDeclaration();
            } else {
                functionDeclaration();
            }
        }

        if (braced) {
            match('}');
        }
        if (lookahead.getTag() != Tag.EOF) {
            error("unexpected input after function program");
        }

        if (!functionTable.containsKey("main")) {
            error("function program requires func main");
        }

        FunctionInfo main = functionTable.get("main");
        if (!main.parameterTypes().isEmpty() || main.returnType() != null) {
            error("main must have no parameters or return type");
        }

        System.out.println("\tcall main, 0");
        for (FunctionDecl function : functions) {
            function.generate();
        }
        symbols = enclosingSymbols;
    }

    /**
     * Parses a window's fields and required lifecycle-hook bodies.
     */
    private void windowDeclaration() throws IOException {
        SourcePosition windowPosition = lookaheadPosition;
        match(Tag.WINDOW);
        Token name = lookahead;
        match(Tag.ID);
        String windowName = ((Word) name).getLexeme();
        if (windowTypes.containsKey(windowName) || functionTable.containsKey(windowName)) {
            throw new SyntaxException(windowPosition, "duplicate window or function " + windowName);
        }
        match('{');

        List<WindowType.Field> fields = new ArrayList<>();
        int width = 0;
        while (lookahead.getTag() == Tag.BASIC
                || (lookahead.getTag() == Tag.ID
                && windowTypes.containsKey(((Word) lookahead).getLexeme()))) {
            Type fieldType = type();
            Token fieldName = lookahead;
            SourcePosition fieldPosition = lookaheadPosition;
            match(Tag.ID);
            String fieldLexeme = ((Word) fieldName).getLexeme();
            if (fields.stream().anyMatch(field -> field.name().equals(fieldLexeme))) {
                throw new SyntaxException(fieldPosition, "duplicate window field " + fieldLexeme);
            }
            if (fieldLexeme.equals("self")) {
                throw new SyntaxException(fieldPosition, "self is reserved inside window hooks");
            }
            fields.add(new WindowType.Field(fieldLexeme, fieldType, width));
            width = Math.addExact(width, fieldType.getWidth());
            if (lookahead.getTag() == ';') {
                move();
            }
        }

        WindowType windowType = new WindowType(windowName, fields);
        windowTypes.put(windowName, windowType);
        Stmt openBody = parseWindowHook(windowType, true);
        Stmt closeBody = parseWindowHook(windowType, false);
        match('}');

        functions.add(new FunctionDecl(windowType.openFunctionName(), List.of("self"), false, openBody));
        functions.add(new FunctionDecl(windowType.closeFunctionName(), List.of("self"), false, closeBody));
    }

    /**
     * Parses an open/close body with {@code self} and bare field names in scope.
     */
    private Stmt parseWindowHook(WindowType windowType, boolean open) throws IOException {
        match(open ? Tag.OPEN : Tag.CLOSE);
        match('(');
        match(')');

        Environment enclosingSymbols = symbols;
        int enclosingStorage = usedStorage;
        WindowType enclosingWindowType = currentWindowType;
        Id enclosingSelf = currentWindowSelf;
        Type enclosingReturnType = currentReturnType;
        boolean enclosingFunction = inFunction;
        boolean enclosingReturnSeen = returnSeen;

        symbols = new Environment(null);
        usedStorage = windowType.getWidth();
        currentWindowType = windowType;
        Token selfName = new Word(Tag.ID, "self");
        SourcePosition selfPosition = lookaheadPosition;
        currentWindowSelf = new Id((Word) selfName, windowType, 0, selfPosition);
        symbols.put(selfName, currentWindowSelf);
        currentReturnType = null;
        inFunction = true;
        returnSeen = false;

        try {
            return block();
        } finally {
            symbols = enclosingSymbols;
            usedStorage = enclosingStorage;
            currentWindowType = enclosingWindowType;
            currentWindowSelf = enclosingSelf;
            currentReturnType = enclosingReturnType;
            inFunction = enclosingFunction;
            returnSeen = enclosingReturnSeen;
        }
    }

    private void functionDeclaration() throws IOException {
        SourcePosition functionPosition = lookaheadPosition;
        match(Tag.FUNC);
        Token name = lookahead;
        match(Tag.ID);
        String functionName = ((Word) name).getLexeme();
        if (functionTable.containsKey(functionName) || windowTypes.containsKey(functionName)) {
            error("duplicate function " + functionName);
        }

        Environment enclosingSymbols = symbols;
        int enclosingStorage = usedStorage;
        symbols = new Environment(null);
        usedStorage = 0;

        List<Id> parameters = new ArrayList<>();
        List<Type> parameterTypes = new ArrayList<>();
        if (lookahead.getTag() == '(') {
            match('(');
            while (lookahead.getTag() != ')') {
                Type parameterType = type();
                Token parameterName = lookahead;
                SourcePosition parameterPosition = lookaheadPosition;
                match(Tag.ID);
                Id parameter = new Id((Word) parameterName, parameterType,
                        usedStorage, parameterPosition);
                symbols.put(parameterName, parameter);
                usedStorage += parameterType.getWidth();
                parameters.add(parameter);
                parameterTypes.add(parameterType);

                if (lookahead.getTag() == ',') {
                    move();
                } else if (lookahead.getTag() != ')') {
                    error("expected ',' or ')' after function parameter");
                }
            }
            match(')');
        }

        Type returnType = null;
        if (lookahead.getTag() == ':') {
            move();
            returnType = type();
        }
        if (!functionName.equals("main") && returnType == null) {
            error("non-main functions must declare a return type");
        }

        FunctionInfo signature = new FunctionInfo(List.copyOf(parameterTypes), returnType);
        functionTable.put(functionName, signature);
        Type enclosingReturnType = currentReturnType;
        boolean enclosingFunction = inFunction;
        boolean enclosingReturnSeen = returnSeen;
        currentReturnType = returnType;
        inFunction = true;
        returnSeen = false;

        try {
            Stmt body = block();
            if (returnType != null && !returnSeen) {
                throw new SyntaxException(functionPosition,
                        "function %s must return a value".formatted(functionName));
            }
            functions.add(new FunctionDecl(functionName,
                    parameters.stream().map(parameter -> parameter.toString()).toList(),
                    returnType != null, body));
        } finally {
            currentReturnType = enclosingReturnType;
            inFunction = enclosingFunction;
            returnSeen = enclosingReturnSeen;
            symbols = enclosingSymbols;
            usedStorage = enclosingStorage;
        }
    }

    private record FunctionInfo(List<Type> parameterTypes, Type returnType) {
    }

    private record ActiveWindow(WindowClose close, Stmt breakTarget) {
    }

    private record CondArm(Expr condition, Stmt statement) {
    }

    private Stmt block() throws IOException {
        match('{');
        return blockAfterOpen();
    }

    private Stmt blockAfterOpen() throws IOException {
        Environment enclosing = symbols;
        symbols = new Environment(symbols);

        try {
            declarations();
            Stmt body = statements();
            match('}');
            return body;
        } finally {
            symbols = enclosing;
        }
    }

    /**
     * Reads declarations. Each one adds an entry to the current symbol table
     * and reserves storage for the variable, starting at the next free
     * relative address.
     */
    private void declarations() throws IOException {
        while (lookahead.getTag() == Tag.BASIC) {
            Type type = type();
            Token name = lookahead;
            SourcePosition namePosition = lookaheadPosition;
            match(Tag.ID);
            if (lookahead.getTag() == ';') {
                move();
            }

            Id id = new Id((Word) name, type, usedStorage, namePosition);
            symbols.put(name, id);
            usedStorage += type.getWidth();
        }
    }

    private Type type() throws IOException {
        Type type;
        if (lookahead.getTag() == Tag.BASIC) {
            type = (Type) lookahead;
            move();
        } else if (lookahead.getTag() == Tag.ID
                && windowTypes.containsKey(((Word) lookahead).getLexeme())) {
            type = windowTypes.get(((Word) lookahead).getLexeme());
            move();
        } else {
            error("expected a type but found " + lookahead);
            return Type.INT;
        }

        return lookahead.getTag() == '[' ? dimensions(type) : type;
    }

    /**
     * Builds an array type from one or more dimensions. For int[2][3] the
     * result is an array of 2 arrays of 3 ints.
     */
    private Type dimensions(Type elementType) throws IOException {
        match('[');
        Token size = lookahead;
        match(Tag.NUM);
        match(']');

        Type type = elementType;
        if (lookahead.getTag() == '[') {
            type = dimensions(type);
        }

        return new Array(((Num) size).getValue(), type);
    }

    private Stmt statements() throws IOException {
        if (lookahead.getTag() == '}') {
            return Stmt.NULL;
        }

        return new Seq(statement(), statements());
    }

    private Stmt statement() throws IOException {
        return switch (lookahead.getTag()) {
            case ';' -> {
                move();
                yield Stmt.NULL;
            }
            case Tag.IF -> ifStatement();
            case Tag.UNLESS -> unlessStatement();
            case Tag.WHILE -> whileStatement();
            case Tag.FOR -> forStatement();
            case Tag.SWITCH -> switchStatement();
            case Tag.COND -> condStatement();
            case Tag.DO -> doStatement();
            case Tag.DOTIMES -> dotimesStatement();
            case Tag.BREAK -> breakStatement();
            case Tag.RETURN -> returnStatement();
            case '{' -> block();
            default -> lookahead.getTag() == Tag.ID
                    && windowTypes.containsKey(((Word) lookahead).getLexeme())
                    ? windowScopeStatement()
                    : assignment();
        };
    }

    /**
     * Parses an instance declaration whose block owns its lifetime.
     */
    private Stmt windowScopeStatement() throws IOException {
        Token typeToken = lookahead;
        WindowType windowType = windowTypes.get(((Word) typeToken).getLexeme());
        move();
        Token instanceName = lookahead;
        SourcePosition instancePosition = lookaheadPosition;
        match(Tag.ID);

        Id instance = new Id((Word) instanceName, windowType, usedStorage, instancePosition);
        usedStorage = Math.addExact(usedStorage, windowType.getWidth());

        Environment enclosingSymbols = symbols;
        symbols = new Environment(symbols);
        symbols.put(instanceName, instance);

        WindowClose close = new WindowClose(instance, windowType);
        activeWindows.add(new ActiveWindow(close, Stmt.ENCLOSING));
        try {
            Stmt body = block();
            return new WindowScope(instance, windowType, body);
        } finally {
            activeWindows.remove(activeWindows.size() - 1);
            symbols = enclosingSymbols;
        }
    }
    private Stmt returnStatement() throws IOException {
        SourcePosition returnPosition = lookaheadPosition;
        match(Tag.RETURN);
        if (!inFunction) {
            throw new SyntaxException(returnPosition, "return is only valid inside a function");
        }
        Expr value = null;
        if (lookahead.getTag() != '}' && lookahead.getTag() != ';') {
            value = bool();
        }
        if (lookahead.getTag() == ';') {
            move();
        }

        if (currentReturnType == null && value != null) {
            throw new SyntaxException(returnPosition, "void function cannot return a value");
        }

        if (currentReturnType != null && value == null) {
            throw new SyntaxException(returnPosition, "function must return a value");
        }

        if (value != null && !isAssignable(currentReturnType, value.getType())) {
            throw new SyntaxException(returnPosition, "return type does not match function return type");
        }
        returnSeen = true;
        return new Return(value, returnPosition, activeWindowCleanups(null));
    }

    private boolean isAssignable(Type target, Type value) {
        if (target.equals(value)) {
            return true;
        }
        if (target instanceof Array || value instanceof Array) {
            return false;
        }
        return Type.max(target, value).filter(target::equals).isPresent();
    }

    private Stmt breakStatement() throws IOException {
        SourcePosition breakPosition = lookaheadPosition;
        match(Tag.BREAK);
        Stmt target = Stmt.ENCLOSING;
        return new Break(target, breakPosition, activeWindowCleanups(target));
    }

    private List<WindowClose> activeWindowCleanups(Stmt breakTarget) {
        List<WindowClose> cleanups = new ArrayList<>();
        for (int i = activeWindows.size() - 1; i >= 0; i--) {
            ActiveWindow active = activeWindows.get(i);
            if (breakTarget == null || active.breakTarget() == breakTarget) {
                cleanups.add(active.close());
            }
        }
        return cleanups;
    }

    private Stmt switchStatement() throws IOException {
        SourcePosition switchPosition = lookaheadPosition;
        match(Tag.SWITCH);
        match('{');
        Expr value = bool();
        match('}');

        Switch switchStatement = new Switch(value, switchPosition);
        Stmt enclosing = Stmt.ENCLOSING;
        Stmt.ENCLOSING = switchStatement;

        try {
            match('{');
            List<Switch.CaseArm> cases = new ArrayList<>();
            Set<String> values = new HashSet<>();

            while (lookahead.getTag() == Tag.CASE) {
                match(Tag.CASE);
                Expr caseValue = caseValue();
                assert caseValue != null;
                String key = caseValue.getType() + ":" + caseValue;
                if (!values.add(key)) {
                    throw new SyntaxException(caseValue.getSourcePosition(),
                            "duplicate switch case value %s".formatted(caseValue));
                }
                match(':');
                Stmt statement = lookahead.getTag() == Tag.CASE ? Stmt.NULL : statement();
                cases.add(new Switch.CaseArm(caseValue, statement));
            }

            match(Tag.DEFAULT);
            match(':');
            Stmt defaultStatement = statement();
            match('}');

            switchStatement.init(cases, defaultStatement);
        } finally {
            Stmt.ENCLOSING = enclosing;
        }

        return switchStatement;
    }


    /**
    cond {
        { { a >= 10 } { a 21 } }
        { { a >= 20 } { a 11 } }
        { { a >= 30 } { a 21 } }
        { { a >= 40 } { a 31 } }
        { { default } { a 31 } }
    }**/

    private Stmt condStatement() throws IOException{
        SourcePosition condPosition = lookaheadPosition;
        List<CondArm> arms = new ArrayList<>();
        Stmt defaultStatement = null;

        match(Tag.COND);

        while (lookahead.getTag() == '{') {
            match('{');
            match('{');
            if (lookahead.getTag() == Tag.DEFAULT) {
                if (defaultStatement != null) {
                    error("duplicate default switch arm");
                }
                move();
                match('}');
                defaultStatement = block();
                match('}');
                if (lookahead.getTag() == '{') {
                    error("default switch arm must be last");
                }
                break;
            }

            Expr condition = bool();
            if (!(condition instanceof Rel)) {
                error("switch guards must be relational expressions");
            }
            match('}');
            Stmt statement = block();
            match('}');
            arms.add(new CondArm(condition, statement));
        }

        if (defaultStatement == null) {
            throw new SyntaxException(condPosition, "switch requires a default arm");
        }

        Stmt result = defaultStatement;
        for (int i = arms.size() - 1; i >= 0; i--) {
            CondArm arm = arms.get(i);
            result = new Else(arm.condition(), arm.statement(), result);
        }
        return result;
    }

    private Expr caseValue() throws IOException {
        SourcePosition sourcePosition = lookaheadPosition;
        boolean negative = false;
        if (lookahead.getTag() == '-') {
            negative = true;
            move();
        }

        switch (lookahead.getTag()) {
            case Tag.NUM:
                int integerValue = ((Num) lookahead).getValue();
                move();
                return new Constant(negative ? -integerValue : integerValue, sourcePosition);
            case Tag.REAL:
                float realValue = ((Real) lookahead).getValue();
                move();
                return new Constant(new Real(negative ? -realValue : realValue),
                        Type.FLOAT, sourcePosition);
            case Tag.TRUE:
            case Tag.FALSE:
                if (negative) {
                    error("boolean case values cannot be negated");
                }
                Token booleanValue = lookahead;
                move();
                return new Constant(booleanValue, Type.BOOL, sourcePosition);
            default:
                error("switch cases require numeric or boolean literal values");
                return null;
        }
    }

    private Stmt ifStatement() throws IOException {
        match(Tag.IF);
        Expr condition = condition();
        Stmt thenBranch = statement();

        if (lookahead.getTag() != Tag.ELSE) {
            return new If(condition, thenBranch);
        }

        match(Tag.ELSE);
        Stmt elseBranch = statement();
        return new Else(condition, thenBranch, elseBranch);
    }

    private Stmt unlessStatement() throws IOException{
        match(Tag.UNLESS);
        Expr condition = condition();
        Stmt thenBranch = statement();
        Stmt elseBranch = statement();
        return new Else(condition, thenBranch, elseBranch);

    }

    private Stmt whileStatement() throws IOException {
        While loop = new While();
        Stmt enclosing = Stmt.ENCLOSING;
        Stmt.ENCLOSING = loop;

        try {
            match(Tag.WHILE);
            Expr condition = condition();
            Stmt body = statement();
            loop.init(condition, body);
        } finally {
            Stmt.ENCLOSING = enclosing;
        }

        return loop;
    }

    private Stmt forStatement() throws IOException {
        match(Tag.FOR);
        match('(');

        Stmt initializer = lookahead.getTag() == ';' ? Stmt.NULL : assignment(false);
        match(';');

        Expr condition = lookahead.getTag() == ';' ? Constant.TRUE : bool();
        match(';');

        Stmt update = lookahead.getTag() == ')' ? Stmt.NULL : assignment(false);
        match(')');
        While loop = new While();
        Stmt enclosing = Stmt.ENCLOSING;
        Stmt.ENCLOSING = loop;

        try {
            Stmt body = statement();
            loop.init(condition, update == Stmt.NULL ? body : new Seq(body, update));
        } finally {
            Stmt.ENCLOSING = enclosing;
        }

        return initializer == Stmt.NULL ? loop : new Seq(initializer, loop);
    }

    private Stmt doStatement() throws IOException {
        Do loop = new Do();
        Stmt enclosing = Stmt.ENCLOSING;
        Stmt.ENCLOSING = loop;

        try {
            match(Tag.DO);
            Stmt body = statement();
            match(Tag.WHILE);
            Expr condition = condition();
            if (lookahead.getTag() == ';') {
                move();
            }
            loop.init(condition, body);
        } finally {
            Stmt.ENCLOSING = enclosing;
        }

        return loop;
    }

    private Stmt dotimesStatement() throws IOException {
        SourcePosition loopPosition = lookaheadPosition;
        match(Tag.DOTIMES);
        boolean braceHeader = lookahead.getTag() == '{';
        if (braceHeader) {
            match('{');
        } else {
            match('(');
        }

        Type variableType = type();
        Token name = lookahead;
        SourcePosition variablePosition = lookaheadPosition;
        match(Tag.ID);
        if (!braceHeader) {
            match(';');
        }
        Expr count = bool();
        match(braceHeader ? '}' : ')');

        Id variable = new Id((Word) name, variableType, usedStorage, variablePosition);
        usedStorage += variableType.getWidth();
        Dotimes loop = new Dotimes(variable, count, loopPosition);

        Environment enclosingSymbols = symbols;
        symbols = new Environment(symbols);
        symbols.put(name, variable);

        Stmt enclosing = Stmt.ENCLOSING;
        Stmt.ENCLOSING = loop;

        try {
            loop.init(statement());
        } finally {
            symbols = enclosingSymbols;
            Stmt.ENCLOSING = enclosing;
        }

        return loop;
    }

    /**
     * Parses an assignment to a variable (x = e;) or to an array element
     * (a[i] = e;).
     */
    private Stmt assignment() throws IOException {
        return assignment(true);
    }

    /**
     * Parses an assignment to a variable (x = e;) or to an array element
     * (a[i] = e;).
     */
    private Stmt assignment(boolean consumeSemicolon) throws IOException {
        Token name = lookahead;
        SourcePosition namePosition = lookaheadPosition;
        match(Tag.ID);

        Id declaration = symbols.get(name);
        if (declaration == null) {
            WindowType.Field field = currentWindowType == null
                    ? null
                    : currentWindowType.field(((Word) name).getLexeme());
            if (field == null || currentWindowSelf == null) {
                throw new UndeclaredSymbolException(namePosition, name.toString());
            }
            return fieldAssignment(
                    new FieldAccess(currentWindowSelf, field, namePosition), consumeSemicolon);
        }

        Id id = new Id((Word) name, declaration.getType(),
                declaration.getRelativeAddress(), namePosition);

        if (lookahead.getTag() == '.') {
            return fieldAssignment(memberAccess(id), consumeSemicolon);
        }

        Stmt statement;
        if (lookahead.getTag() == '=') {
            SourcePosition assignmentPosition = lookaheadPosition;
            move();
            statement = new Assign(id, bool(), assignmentPosition);
            match(';');
        } else if (lookahead.getTag() == '[') {
            Access target = arrayAccess(id);
            SourcePosition assignmentPosition = lookaheadPosition;
            if (lookahead.getTag() == '=') {
                move();
                statement = new SetElem(target, bool(), assignmentPosition);
                match(';');
            } else {
                statement = new SetElem(target, bool(), assignmentPosition);
                if (lookahead.getTag() == ';') {
                    move();
                }
            }
            return statement;
        } else {
            statement = new Assign(id, bool(), namePosition);
        }

        if (lookahead.getTag() == ';') {
            move();
        }

        return statement;
    }

    private Stmt fieldAssignment(FieldAccess target, boolean consumeSemicolon) throws IOException {
        SourcePosition assignmentPosition = lookaheadPosition;
        Expr value;
        if (lookahead.getTag() == '=') {
            move();
            value = bool();
            if (consumeSemicolon) {
                match(';');
            }
        } else {
            value = bool();
            if (lookahead.getTag() == ';') {
                move();
            }
        }
        return new AssignField(target, value, assignmentPosition);
    }

    private FieldAccess memberAccess(Id instance) throws IOException {
        if (!(instance.getType() instanceof WindowType windowType)) {
            throw new SyntaxException(instance.getSourcePosition(),
                    "%s is not a window instance".formatted(instance));
        }
        match('.');
        Token fieldName = lookahead;
        SourcePosition fieldPosition = lookaheadPosition;
        match(Tag.ID);
        WindowType.Field field = windowType.field(((Word) fieldName).getLexeme());
        if (field == null) {
            throw new SyntaxException(fieldPosition,
                    "window %s has no field %s".formatted(windowType, fieldName));
        }
        return new FieldAccess(instance, field, fieldPosition);
    }

    private Expr condition() throws IOException {
        int delimiter = lookahead.getTag();
        if (delimiter != '(' && delimiter != '{') {
            error("expected a parenthesized or braced condition");
        }
        move();
        Expr result = bool();
        match(delimiter == '(' ? ')' : '}');
        return result;
    }

    private Id lookupDeclared(Token name, SourcePosition position) {
        Id id = symbols.get(name);
        if (id == null) {
            throw new UndeclaredSymbolException(position, name.toString());
        }
        return id;
    }

    private Expr bool() throws IOException {
        Expr expr = join();

        while (lookahead.getTag() == Tag.OR) {
            Token operator = lookahead;
            SourcePosition operatorPosition = lookaheadPosition;
            move();
            expr = new Or(operator, expr, join(), operatorPosition);
        }

        return expr;
    }

    private Expr join() throws IOException {
        Expr expr = equality();

        while (lookahead.getTag() == Tag.AND) {
            Token operator = lookahead;
            SourcePosition operatorPosition = lookaheadPosition;
            move();
            expr = new And(operator, expr, equality(), operatorPosition);
        }

        return expr;
    }

    private Expr equality() throws IOException {
        Expr expr = rel();

        while (lookahead.getTag() == Tag.EQ || lookahead.getTag() == Tag.NE) {
            Token operator = lookahead;
            SourcePosition operatorPosition = lookaheadPosition;
            move();
            expr = new Rel(operator, expr, rel(), operatorPosition);
        }

        return expr;
    }

    private Expr rel() throws IOException {
        Expr expr = expr();

        switch (lookahead.getTag()) {
            case '<':
            case Tag.LE:
            case Tag.GE:
            case '>':
                Token operator = lookahead;
                SourcePosition operatorPosition = lookaheadPosition;
                move();
                return new Rel(operator, expr, expr(), operatorPosition);
            default:
                return expr;
        }
    }

    private Expr expr() throws IOException {
        Expr expr = term();

        while (lookahead.getTag() == '+' || lookahead.getTag() == '-') {
            Token operator = lookahead;
            SourcePosition operatorPosition = lookaheadPosition;
            move();
            expr = new Arith(operator, expr, term(), operatorPosition);
        }

        return expr;
    }

    private Expr term() throws IOException {
        Expr expr = unary();

        while (lookahead.getTag() == '*' || lookahead.getTag() == '/') {
            Token operator = lookahead;
            SourcePosition operatorPosition = lookaheadPosition;
            move();
            expr = new Arith(operator, expr, unary(), operatorPosition);
        }

        return expr;
    }

    private Expr unary() throws IOException {
        if (lookahead.getTag() == '-') {
            SourcePosition operatorPosition = lookaheadPosition;
            move();
            return new Unary(Word.MINUS, unary(), operatorPosition);
        } else if (lookahead.getTag() == '!') {
            Token operator = lookahead;
            SourcePosition operatorPosition = lookaheadPosition;
            move();
            return new Not(operator, unary(), operatorPosition);
        }

        return factor();
    }

    private Expr functionCall() throws IOException {
        match('{');
        Token name = lookahead;
        SourcePosition callPosition = lookaheadPosition;
        match(Tag.ID);

        FunctionInfo function = functionTable.get(((Word) name).getLexeme());
        if (function == null) {
            throw new SyntaxException(callPosition, "unknown function " + name);
        }
        if (function.returnType() == null) {
            throw new SyntaxException(callPosition, "void function cannot be used as an expression");
        }

        List<Expr> arguments = new ArrayList<>();
        while (lookahead.getTag() != '}') {
            arguments.add(bool());
            if (lookahead.getTag() == ',') {
                move();
            } else if (lookahead.getTag() != '}'
                    && lookahead.getTag() != Tag.ID
                    && lookahead.getTag() != Tag.NUM
                    && lookahead.getTag() != Tag.REAL
                    && lookahead.getTag() != Tag.TRUE
                    && lookahead.getTag() != Tag.FALSE
                    && lookahead.getTag() != '('
                    && lookahead.getTag() != '{'
                    && lookahead.getTag() != '-'
                    && lookahead.getTag() != '!') {
                error("expected another function argument or '}'");
            }
        }
        match('}');

        if (arguments.size() != function.parameterTypes().size()) {
            throw new SyntaxException(callPosition,
                    "function %s expects %d arguments but received %d"
                            .formatted(name, function.parameterTypes().size(), arguments.size()));
        }
        for (int i = 0; i < arguments.size(); i++) {
            if (!isAssignable(function.parameterTypes().get(i), arguments.get(i).getType())) {
                throw new SyntaxException(arguments.get(i).getSourcePosition(),
                        "argument %d to %s has incompatible type"
                                .formatted(i + 1, name));
            }
        }

        return new Call((Word) name, function.returnType(), arguments, callPosition);
    }

    private Expr factor() throws IOException {
        Expr expr;

        switch (lookahead.getTag()) {
            case '{':
                return functionCall();
            case '(':
                move();
                expr = bool();
                match(')');
                return expr;
            case Tag.NUM:
                expr = new Constant(lookahead, Type.INT, lookaheadPosition);
                move();
                return expr;
            case Tag.REAL:
                expr = new Constant(lookahead, Type.FLOAT, lookaheadPosition);
                move();
                return expr;
            case Tag.TRUE:
                move();
                return Constant.TRUE;
            case Tag.FALSE:
                move();
                return Constant.FALSE;
            case Tag.ID:
                Token name = lookahead;
                SourcePosition namePosition = lookaheadPosition;
                Id declaration = symbols.get(name);
                if (declaration == null && currentWindowType != null) {
                    WindowType.Field field = currentWindowType.field(((Word) name).getLexeme());
                    if (field != null && currentWindowSelf != null) {
                        move();
                        return new FieldAccess(currentWindowSelf, field, namePosition);
                    }
                }
                if (declaration == null) {
                    throw new UndeclaredSymbolException(namePosition, name.toString());
                }
                Id id = new Id((Word) name, declaration.getType(),
                        declaration.getRelativeAddress(), namePosition);
                move();
                if (lookahead.getTag() == '[') {
                    return arrayAccess(id);
                }
                return lookahead.getTag() == '.' ? memberAccess(id) : id;
            default:
                error("syntax error, unexpected " + lookahead);
                return null;
        }
    }

    /**
     * Parses the subscripts of an array element and builds the access node.
     * The element's relative address is computed with ordinary arithmetic
     * nodes: each index is multiplied by the width of what it selects, and
     * the products are added up. For a[i][j] this gives i * w1 + j * w2.
     *
     * @param id the array variable being subscripted
     * @return an access node whose type is the element type
     */
    private Access arrayAccess(Id id) throws IOException {
        if (!(id.getType() instanceof Array)) {
            error("%s is not an array".formatted(id));
        }

        Type type = id.getType();

        SourcePosition accessPosition = lookaheadPosition;
        match('[');
        Expr index = bool();
        match(']');

        type = ((Array) type).getElementType();
        Expr location = new Arith(
                new Token('*'),
                index,
                new Constant(type.getWidth(), index.getSourcePosition()), index.getSourcePosition());

        while (lookahead.getTag() == '[') {
            if (!(type instanceof Array)) {
                error("too many subscripts for %s".formatted(id));
            }

            match('[');
            index = bool();
            match(']');

            assert type instanceof Array;
            type = ((Array) type).getElementType();
            Expr offset = new Arith(new Token('*'), index,
                    new Constant(type.getWidth(), index.getSourcePosition()), index.getSourcePosition());
            location = new Arith(new Token('+'), location, offset, accessPosition);
        }

        return new Access(id, location, type, accessPosition);
    }
}