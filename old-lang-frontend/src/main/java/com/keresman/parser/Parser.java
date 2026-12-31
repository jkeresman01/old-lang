package com.keresman.parser;

import com.keresman.environment.Environment;
import com.keresman.inter.decls.FunctionDecl;
import com.keresman.inter.stmt.Stmt;
import com.keresman.lexer.Lexer;
import com.keresman.types.Tag;

import java.io.IOException;

/**
 * A recursive-descent parser. This class is the entry point: it decides what
 * kind of program it is looking at and delegates to the sub-parsers.
 *
 * <pre>
 * Parser             program, main check, code emission
 * DeclarationParser  functions and windows
 * StatementParser    blocks, declarations, statements, assignments
 * ExpressionParser   expressions, calls, subscripts, member access
 * TypeParser         types and array dimensions
 * TokenStream        lookahead, matching, errors
 * ParseContext       scopes, tables and function state shared by all of them
 * </pre>
 *
 * <p>Grammar, where a name in lower case is (roughly) a method of one of the
 * parsers:
 *
 * <pre>
 * program        : block | functionModule | { functionModule }
 * functionModule : (function | window)*
 * function       : func ID [ ( [type ID (, type ID)*] ) ] [: type] block
 * window         : window ID { (type ID ;?)* open() block close() block }
 * block          : { (decl | stmt)* }
 * decl           : type ID ;?
 * type           : (basic | windowName) dims?
 * dims           : [ NUM ] dims?
 * cond           : { bool }
 *
 * stmt           : ;
 *                | block
 *                | if cond stmt [else stmt]
 *                | unless cond stmt
 *                | dowhile cond stmt
 *                | do stmt dowhile cond ;?
 *                | for ( [assignment] ; [bool] ; [assignment] ) stmt
 *                | dotimes { [type] [ID] bool } stmt
 *                | foreach { array } stmt
 *                | switch { bool } { (case literal : stmt)* default : stmt }
 *                | cond { { bool } block }* { { default } block }
 *                | typecase { bool } { { type [ID] } block }*
 *                            { { default } block }
 *                | tryrecover block block
 *                | warn bool | error bool
 *                | break
 *                | return [bool] ;?
 *                | windowName ID block
 *                | assignment
 * assignment     : lvalue [=] bool ;?
 * lvalue         : ID | ID . ID | ID subscripts
 *
 * bool           : logicalAnd (|| logicalAnd)*
 * logicalAnd     : bitwiseOr (&amp;&amp; bitwiseOr)*
 * bitwiseOr      : bitwiseAnd (| bitwiseAnd)*
 * bitwiseAnd     : equality (&amp; equality)*
 * equality       : rel ((== | !=) rel)*
 * rel            : expr ((&lt; | &lt;= | &gt;= | &gt;) expr)?
 * expr           : term ((+ | -) term)*
 * term           : unary ((* | /) unary)*
 * unary          : - unary | ! unary | factor
 * factor         : ( bool ) | { ID bool* } | NUM | REAL | true | false
 *                | ID | ID subscripts | ID . ID
 * </pre>
 *
 * <p>A function module has one outer brace pair and must define a
 * parameterless, valueless {@code main}.
 */
public class Parser {

    private final TokenStream in;
    private final ParseContext ctx;
    private final DeclarationParser declarations;
    private final StatementParser statements;

    /**
     * Creates a parser and reads the first token.
     *
     * @param lexer the token source
     * @throws IOException if the first token cannot be read
     */
    public Parser(Lexer lexer) throws IOException {
        this.in = new TokenStream(lexer);
        this.ctx = new ParseContext();

        TypeParser types = new TypeParser(in, ctx);
        ExpressionParser expressions = new ExpressionParser(in, ctx);
        this.statements = new StatementParser(in, ctx, types, expressions);
        this.declarations = new DeclarationParser(in, ctx, types, statements);
    }

    /**
     * Aborts parsing with a message that includes the current line.
     *
     * @param message description of the problem
     * @throws com.keresman.diagnostics.SyntaxException always
     */
    public void error(String message) {
        in.error(message);
    }

    /**
     * Parses a whole program and prints its three-address code. A plain
     * program is one block, bracketed by a begin label and an after label.
     *
     * @throws IOException if the input cannot be read
     */
    public void parse() throws IOException {
        if (declarations.startsDeclaration()) {
            functionProgram(false);
            return;
        }

        in.match('{');
        if (declarations.startsDeclaration()) {
            functionProgram(true);
            return;
        }
        generateProgram(statements.blockAfterOpen());
    }

    /** Emits a plain block between its entry and exit labels. */
    private void generateProgram(Stmt program) {
        int beginLabel = program.generateNewLabel();
        int afterLabel = program.generateNewLabel();
        program.emitLabel(beginLabel);
        program.generate(beginLabel, afterLabel);
        program.emitLabel(afterLabel);
    }

    /**
     * Parses a function module, validates its entry point, then emits its
     * functions.
     */
    private void functionProgram(boolean braced) throws IOException {
        Environment enclosingSymbols = ctx.symbols;
        ctx.symbols = new Environment(null);

        while (declarations.startsDeclaration()) {
            declarations.declaration();
        }

        if (braced) {
            in.match('}');
        }
        if (!in.is(Tag.EOF)) {
            throw in.syntaxError("unexpected input after function program");
        }
        checkMain();

        System.out.println("\tcall main, 0");
        for (FunctionDecl function : ctx.functions) {
            function.generate();
        }
        ctx.symbols = enclosingSymbols;
    }

    /** Requires a parameterless, valueless {@code main} function. */
    private void checkMain() {
        ParseContext.FunctionInfo main = ctx.functionTable.get("main");
        if (main == null) {
            throw in.syntaxError("function program requires func main");
        }
        if (!main.parameterTypes().isEmpty() || main.returnType() != null) {
            throw in.syntaxError("main must have no parameters or return type");
        }
    }
}