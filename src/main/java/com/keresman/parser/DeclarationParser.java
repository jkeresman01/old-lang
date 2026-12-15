package com.keresman.parser;

import com.keresman.diagnostics.SourcePosition;
import com.keresman.diagnostics.SyntaxException;
import com.keresman.environment.Environment;
import com.keresman.inter.decls.FunctionDecl;
import com.keresman.inter.expr.Id;
import com.keresman.inter.stmt.Stmt;
import com.keresman.types.Tag;
import com.keresman.types.Type;
import com.keresman.types.WindowType;
import com.keresman.types.Word;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * Parses the top-level declarations of a function module: functions and
 * windows.
 *
 * <p>Helper functions declare parameters in parentheses and a result type
 * after a colon. A function is registered before its body is parsed, so it
 * may call itself.
 *
 * <p>A window declares fields followed by its {@code open()} and
 * {@code close()} hooks. Each hook becomes a function taking {@code self}.
 */
final class DeclarationParser {

    private final TokenStream in;
    private final ParseContext ctx;
    private final TypeParser types;
    private final StatementParser statements;

    /** Creates a declaration parser sharing the module's parser state. */
    DeclarationParser(TokenStream in, ParseContext ctx, TypeParser types, StatementParser statements) {
        this.in = in;
        this.ctx = ctx;
        this.types = types;
        this.statements = statements;
    }

    /** Returns whether the lookahead begins a function or window declaration. */
    boolean startsDeclaration() {
        return in.is(Tag.FUNC) || in.is(Tag.WINDOW);
    }

    /** Parses one function or window declaration. */
    void declaration() throws IOException {
        if (in.is(Tag.WINDOW)) {
            windowDeclaration();
        } else {
            functionDeclaration();
        }
    }

    /** Rejects a function or window name already declared in the module. */
    private void requireUnusedName(String name, SourcePosition position) {
        if (ctx.windowTypes.containsKey(name) || ctx.functionTable.containsKey(name)) {
            throw new SyntaxException(position, "duplicate window or function " + name);
        }
    }

    /**
     * Parses a function signature and body, registering its signature before
     * parsing the body so recursive calls can be checked.
     */
    private void functionDeclaration() throws IOException {
        SourcePosition functionPosition = in.position();
        in.match(Tag.FUNC);
        String functionName = in.matchId().getLexeme();
        requireUnusedName(functionName, functionPosition);

        ParseContext.Snapshot saved = ctx.save();
        try {
            ctx.symbols = new Environment(null);
            ctx.usedStorage = 0;

            List<Id> parameters = in.is('(') ? parameterList() : List.of();

            Type returnType = null;
            if (in.is(':')) {
                in.move();
                returnType = types.type();
            }

            ctx.functionTable.put(functionName, new ParseContext.FunctionInfo(
                    parameters.stream().map(Id::getType).toList(), returnType));
            ctx.currentReturnType = returnType;
            ctx.inFunction = true;
            ctx.returnSeen = false;

            Stmt body = statements.block();
            if (returnType != null && !ctx.returnSeen) {
                throw new SyntaxException(functionPosition,
                        "function %s must return a value".formatted(functionName));
            }
            ctx.functions.add(new FunctionDecl(functionName,
                    parameters.stream().map(Object::toString).toList(),
                    returnType != null, body));
        } finally {
            ctx.restore(saved);
        }
    }

    /**
     * Parses {@code ( type ID, ... )} and declares each parameter in the
     * current scope.
     */
    private List<Id> parameterList() throws IOException {
        List<Id> parameters = new ArrayList<>();
        in.match('(');
        while (!in.is(')')) {
            Type type = types.type();
            SourcePosition position = in.position();
            Word name = in.matchId();

            Id parameter = new Id(name, type, ctx.allocate(type.getWidth()), position);
            ctx.symbols.put(name, parameter);
            parameters.add(parameter);

            if (in.is(',')) {
                in.move();
            } else if (!in.is(')')) {
                throw in.syntaxError("expected ',' or ')' after function parameter");
            }
        }
        in.match(')');
        return parameters;
    }

    /** Parses a window's fields and its {@code open()} and {@code close()} hooks. */
    private void windowDeclaration() throws IOException {
        SourcePosition windowPosition = in.position();
        in.match(Tag.WINDOW);
        String windowName = in.matchId().getLexeme();
        requireUnusedName(windowName, windowPosition);
        in.match('{');

        List<WindowType.Field> fields = new ArrayList<>();
        int width = 0;
        while (types.startsType()) {
            Type fieldType = types.type();
            SourcePosition fieldPosition = in.position();
            String fieldName = in.matchId().getLexeme();

            if (fields.stream().anyMatch(field -> field.name().equals(fieldName))) {
                throw new SyntaxException(fieldPosition, "duplicate window field " + fieldName);
            }
            if (fieldName.equals("self")) {
                throw new SyntaxException(fieldPosition, "self is reserved inside window hooks");
            }

            fields.add(new WindowType.Field(fieldName, fieldType, width));
            width = Math.addExact(width, fieldType.getWidth());
            in.acceptSemicolon();
        }

        WindowType windowType = new WindowType(windowName, fields);
        ctx.windowTypes.put(windowName, windowType);
        Stmt openBody = windowHook(windowType, true);
        Stmt closeBody = windowHook(windowType, false);
        in.match('}');

        ctx.functions.add(new FunctionDecl(windowType.openFunctionName(), List.of("self"), false, openBody));
        ctx.functions.add(new FunctionDecl(windowType.closeFunctionName(), List.of("self"), false, closeBody));
    }


    /** Parses one window lifecycle hook in a scope containing its {@code self}. */
    private Stmt windowHook(WindowType windowType, boolean open) throws IOException {
        in.match(open ? Tag.OPEN : Tag.CLOSE);
        in.match('(');
        in.match(')');

        ParseContext.Snapshot saved = ctx.save();
        try {
            Word selfName = new Word(Tag.ID, "self");
            ctx.currentWindowSelf = new Id(selfName, windowType, 0, in.position());
            ctx.currentWindowType = windowType;

            ctx.symbols = new Environment(null);
            ctx.symbols.put(selfName, ctx.currentWindowSelf);
            ctx.usedStorage = windowType.getWidth();
            ctx.currentReturnType = null;
            ctx.inFunction = true;
            ctx.returnSeen = false;

            return statements.block();
        } finally {
            ctx.restore(saved);
        }
    }
}