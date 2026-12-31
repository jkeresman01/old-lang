package com.keresman.parser;

import com.keresman.ir.*;
import com.keresman.lexer.IrLexer;
import com.keresman.lexer.Token;
import com.keresman.lexer.TokenKind;

import java.util.ArrayList;
import java.util.List;

/**
 * A recursive-descent parser for one line of three-address code.
 *
 * <pre>
 * line     : label* [ instr | 'end' IDENT ] NEWLINE
 * label    : IDENT ':'
 * header   : 'function' IDENT ':' NEWLINE
 *
 * instr    : 'nop' | 'pop_recover'
 *          | 'goto' IDENT
 *          | ('if' | 'iffalse' | 'iftrue') operand [relop operand] 'goto' IDENT
 *          | 'return' [operand]
 *          | 'param' operand
 *          | 'push_recover' IDENT
 *          | ('raise' | 'halt') IDENT operand
 *          | 'call' IDENT ',' INT
 *          | IDENT '[' operand ']' '=' operand
 *          | IDENT '=' rhs
 * rhs      : 'arg' INT | 'recover_code' | 'call' IDENT ',' INT
 *          | 'minus' operand | '!' operand
 *          | operand [ binop operand | '[' operand ']' ]
 * operand  : IDENT | 'true' | 'false' | INT | FLOAT | '-' (INT | FLOAT)
 * </pre>
 *
 * <p>Keywords are only keywords where the grammar expects one, so a variable
 * may be called {@code call} or {@code end}. The exceptions are {@code true}
 * and {@code false}, which are always constants. {@code minus} is read as the
 * negation operator only when an operand follows it.
 *
 * <p>Position decides what a token means: {@code -} is a sign where an
 * operand is expected and subtraction after one, and {@code x = a [ i ]} is
 * a load because a bracket follows the first operand.
 */
public final class IrParser {

    private final List<Token> tokens;
    private final String source;
    private final int lineNo;
    private int pos = 0;

    /**
     * Creates a parser for one source line of TAC.
     *
     * @param source original line, retained for diagnostics
     * @param lineNo one-based line number in the input file
     */
    public IrParser(String source, int lineNo) {
        this.source = source;
        this.lineNo = lineNo;
        this.tokens = IrLexer.lex(source);
    }

    /** Returns whether the next token is the end-of-line marker. */
    public boolean atEnd() {
        return peek().kind() == TokenKind.NEWLINE;
    }

    /** Returns whether the current line starts a {@code function NAME:} header. */
    public boolean atFunctionHeader() {
        return atWord("function") && peek(1).kind() == TokenKind.IDENT;
    }

    /**
     * Consumes and returns the function name from a function header.
     *
     * @return the declared function name
     * @throws IrFormatException if the remaining line is not a valid header
     */
    public String functionHeader() {
        next();
        String name = expect(TokenKind.IDENT).lexeme();
        expect(TokenKind.COLON);
        expectEnd();
        return name;
    }

    /**
     * Consumes and returns all labels at the current position.
     *
     * @return labels preceding the next instruction
     */
    public List<String> labels() {
        List<String> labels = new ArrayList<>();
        while (peek().kind() == TokenKind.IDENT && peek(1).kind() == TokenKind.COLON) {
            labels.add(next().lexeme());
            next();
        }
        return labels;
    }

    /** Returns whether the current line starts an {@code end NAME} marker. */
    public boolean atEndMarker() {
        return atWord("end") && peek(1).kind() == TokenKind.IDENT;
    }

    /**
     * Parses {@code end NAME}, which must name the function it closes.
     *
     * @param expectedFunction name of the open function
     * @throws IrFormatException if the marker names another function
     */
    public void endMarker(String expectedFunction) {
        next();
        Token name = expect(TokenKind.IDENT);
        if (!name.lexeme().equals(expectedFunction)) {
            throw error(name, "'end " + name.lexeme() + "' closes function " + expectedFunction);
        }
        expectEnd();
    }

    /**
     * Attaches a format error to the start of this line.
     *
     * @param message diagnostic description
     * @return the formatted input error
     */
    public IrFormatException errorAtStart(String message) {
        return error(tokens.get(0), message);
    }

    /**
     * Parses one instruction and requires it to consume the rest of the line.
     *
     * @return the parsed instruction
     * @throws IrFormatException if the line does not contain a valid instruction
     */
    public Instr instr() {
        Token first = peek();
        if (first.kind() != TokenKind.IDENT) {
            throw unexpected(first, "an instruction");
        }

        TokenKind following = peek(1).kind();
        Instr instr = following == TokenKind.EQUALS || following == TokenKind.LBRACKET
                ? assignment()
                : keywordInstr();
        expectEnd();
        return instr;
    }

    private Instr keywordInstr() {
        Token keyword = next();
        return switch (keyword.lexeme()) {
            case "nop" -> new Nop();
            case "pop_recover" -> new PopRecover();
            case "return" -> atEnd() ? new Return(null) : new Return(operand());
            case "goto" -> new Jump(expect(TokenKind.IDENT).lexeme());
            case "if", "iffalse" -> condJump(keyword.lexeme());
            case "param" -> new Param(operand());
            case "push_recover" -> new PushRecover(expect(TokenKind.IDENT).lexeme());
            case "raise" -> new Raise(expect(TokenKind.IDENT).lexeme(), operand());
            case "halt" -> new Halt(expect(TokenKind.IDENT).lexeme(), operand());
            case "call" -> call(null);
            default -> throw error(keyword, "unknown instruction '" + keyword.lexeme() + "'");
        };
    }

    private Instr condJump(String keyword) {
        Operand left = operand();
        RelOp op = RelOp.NE;
        Operand right = new IntConst(0);

        if (peek().kind() == TokenKind.OP) {
            Token opToken = next();
            op = RelOp.fromSymbol(opToken.lexeme()).orElseThrow();
            if (!RelOp.isRelational(op.getSymbol())) {
                throw error(opToken, "expected a comparison but found '" + opToken.lexeme() + "'");
            }
            right = operand();
        }

        expectWord("goto");
        String target = expect(TokenKind.IDENT).lexeme();
        return new CondJump(left, keyword.equals("iffalse") ? op.negate() : op, right, target);
    }

    /** {@code dest = ...} or {@code array [ index ] = value}. */
    private Instr assignment() {
        Token name = next();
        if (name.lexeme().equals("true") || name.lexeme().equals("false")) {
            throw error(name, "cannot assign to '" + name.lexeme() + "'");
        }
        Var dest = new Var(name.lexeme());

        if (accept(TokenKind.LBRACKET)) {
            Operand index = operand();
            expect(TokenKind.RBRACKET);
            expect(TokenKind.EQUALS);
            return new Store(dest, index, operand());
        }

        expect(TokenKind.EQUALS);
        return rhs(dest);
    }

    private Instr rhs(Var dest) {
        if (atWord("arg") && peek(1).kind() == TokenKind.INT) {
            next();
            return new Arg(dest, integer());
        }
        if (atWord("call") && peek(1).kind() == TokenKind.IDENT) {
            next();
            return call(dest);
        }
        if (atWord("recover_code") && peek(1).kind() == TokenKind.NEWLINE) {
            next();
            return new RecoverCode(dest);
        }
        if (atWord("minus") && startsOperand(peek(1))) {
            next();
            return new Unary(dest, UnOp.NEG, operand());
        }
        if (accept(TokenKind.BANG)) {
            return new Unary(dest, UnOp.NOT, operand());
        }

        Operand first = operand();

        if (peek().kind() == TokenKind.OP) {
            ArithOp op = ArithOp.fromSymbol(next().lexeme()).orElseThrow();
            return new Binary(dest, first, op, operand());
        }
        if (peek().kind() == TokenKind.LBRACKET) {
            Token bracket = next();
            if (!(first instanceof Var array)) {
                throw error(bracket, "only a variable can be indexed");
            }
            Operand index = operand();
            expect(TokenKind.RBRACKET);
            return new Load(dest, array, index);
        }
        return new Copy(dest, first);
    }

    private Instr call(Var dest) {
        String function = expect(TokenKind.IDENT).lexeme();
        expect(TokenKind.COMMA);
        return new Call(dest, function, integer());
    }

    private Operand operand() {
        Token t = peek();
        return switch (t.kind()) {
            case INT -> {
                next();
                yield new IntConst(parseLong(t, t.lexeme()));
            }
            case FLOAT -> {
                next();
                yield new FloatConst(t.lexeme());
            }
            case OP -> signedLiteral(t);
            case IDENT -> identifier(t);
            default -> throw unexpected(t, "an operand");
        };
    }

    private Operand signedLiteral(Token sign) {
        Token number = peek(1);
        if (!sign.lexeme().equals("-")
                || (number.kind() != TokenKind.INT && number.kind() != TokenKind.FLOAT)) {
            throw unexpected(sign, "an operand");
        }
        next();
        next();
        return number.kind() == TokenKind.INT
                ? new IntConst(parseLong(number, "-" + number.lexeme()))
                : new FloatConst("-" + number.lexeme());
    }

    private Operand identifier(Token t) {
        if (t.lexeme().equals("minus") && startsOperand(peek(1))) {
            throw error(t, "'minus ...' is an expression, not an operand; "
                    + "compute it into a temporary first");
        }
        next();
        return switch (t.lexeme()) {
            case "true" -> new BoolConst(true);
            case "false" -> new BoolConst(false);
            default -> new Var(t.lexeme());
        };
    }

    private static boolean startsOperand(Token t) {
        return t.kind() == TokenKind.IDENT || t.kind() == TokenKind.INT || t.kind() == TokenKind.FLOAT;
    }

    private long parseLong(Token at, String text) {
        try {
            return Long.parseLong(text);
        } catch (NumberFormatException e) {
            throw error(at, "integer out of range: " + text);
        }
    }

    private int integer() {
        Token t = expect(TokenKind.INT);
        try {
            return Integer.parseInt(t.lexeme());
        } catch (NumberFormatException e) {
            throw error(t, "integer out of range: " + t.lexeme());
        }
    }

    private Token peek() {
        return peek(0);
    }

    private Token peek(int ahead) {
        return tokens.get(Math.min(pos + ahead, tokens.size() - 1));
    }

    private Token next() {
        Token t = tokens.get(pos);
        if (pos < tokens.size() - 1) {
            pos++;
        }
        return t;
    }

    private boolean atWord(String word) {
        return peek().kind() == TokenKind.IDENT && peek().lexeme().equals(word);
    }

    private boolean accept(TokenKind kind) {
        if (peek().kind() == kind) {
            next();
            return true;
        }
        return false;
    }

    private Token expect(TokenKind kind) {
        if (peek().kind() != kind) {
            throw unexpected(peek(), kind.getDescription());
        }
        return next();
    }

    private void expectWord(String word) {
        if (!atWord(word)) {
            throw unexpected(peek(), "'" + word + "'");
        }
        next();
    }

    private void expectEnd() {
        if (!atEnd()) {
            throw unexpected(peek(), "end of line");
        }
    }

    private IrFormatException error(Token at, String message) {
        return new IrFormatException(lineNo, at.column(), source, message);
    }

    private IrFormatException unexpected(Token found, String expected) {
        if (found.kind() == TokenKind.ERROR) {
            return error(found, "unexpected '" + found.lexeme() + "'");
        }
        String what = found.kind() == TokenKind.NEWLINE ? "end of line" : "'" + found.lexeme() + "'";
        return error(found, "expected " + expected + " but found " + what);
    }
}
