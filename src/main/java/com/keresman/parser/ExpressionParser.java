package com.keresman.parser;

import com.keresman.diagnostics.SourcePosition;
import com.keresman.diagnostics.SyntaxException;
import com.keresman.diagnostics.UndeclaredSymbolException;
import com.keresman.inter.expr.Access;
import com.keresman.inter.expr.And;
import com.keresman.inter.expr.Arith;
import com.keresman.inter.expr.Bitwise;
import com.keresman.inter.expr.FunctionCall;
import com.keresman.inter.expr.Constant;
import com.keresman.inter.expr.Expr;
import com.keresman.inter.expr.FieldAccess;
import com.keresman.inter.expr.Id;
import com.keresman.inter.expr.Not;
import com.keresman.inter.expr.Or;
import com.keresman.inter.expr.Rel;
import com.keresman.inter.expr.Unary;
import com.keresman.types.Array;
import com.keresman.types.Tag;
import com.keresman.types.Token;
import com.keresman.types.Type;
import com.keresman.types.WindowType;
import com.keresman.types.Word;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * Parses expressions, from {@code bool} down to {@code factor}, together
 * with the lvalue forms that share their syntax: array subscripts and
 * window member access.
 *
 * <p>Each binary level loops, which makes the operators left associative.
 * Relational operators do not chain, so {@code a < b < c} is a syntax error.
 */
final class ExpressionParser {

    private final TokenStream in;
    private final ParseContext ctx;

    /** Creates an expression parser using the shared token stream and context. */
    ExpressionParser(TokenStream in, ParseContext ctx) {
        this.in = in;
        this.ctx = ctx;
    }

    /** Parses a condition enclosed in braces. */
    Expr condition() throws IOException {
        if (!in.is('{')) {
            throw in.syntaxError("expected a braced condition");
        }
        in.move();
        Expr result = bool();
        in.match('}');
        return result;
    }

    /** Parses disjunctions, the lowest-precedence expression operators. */
    Expr bool() throws IOException {
        Expr expr = logicalAnd();

        while (in.is(Tag.OR)) {
            Token operator = in.getLookahead();
            SourcePosition position = in.getLookaheadPosition();
            in.move();
            expr = new Or(operator, expr, logicalAnd(), position);
        }
        return expr;
    }

    /** Parses conjunctions, which bind more tightly than disjunctions. */
    private Expr logicalAnd() throws IOException {
        Expr expr = bitwiseOr();

        while (in.is(Tag.AND)) {
            Token operator = in.getLookahead();
            SourcePosition position = in.getLookaheadPosition();
            in.move();
            expr = new And(operator, expr, bitwiseOr(), position);
        }
        return expr;
    }

    /** Parses bitwise disjunctions. */
    private Expr bitwiseOr() throws IOException {
        Expr expr = bitwiseAnd();

        while (in.is('|')) {
            Token operator = in.getLookahead();
            SourcePosition position = in.getLookaheadPosition();
            in.move();
            expr = new Bitwise(operator, expr, bitwiseAnd(), position);
        }
        return expr;
    }

    /** Parses bitwise conjunctions, which bind more tightly than bitwise OR. */
    private Expr bitwiseAnd() throws IOException {
        Expr expr = equality();

        while (in.is('&')) {
            Token operator = in.getLookahead();
            SourcePosition position = in.getLookaheadPosition();
            in.move();
            expr = new Bitwise(operator, expr, equality(), position);
        }
        return expr;
    }

    /** Parses equality comparisons. */
    private Expr equality() throws IOException {
        Expr expr = rel();

        while (in.is(Tag.EQ) || in.is(Tag.NE)) {
            Token operator = in.getLookahead();
            SourcePosition position = in.getLookaheadPosition();
            in.move();
            expr = new Rel(operator, expr, rel(), position);
        }
        return expr;
    }

    /** Parses at most one relational comparison. */
    private Expr rel() throws IOException {
        Expr expr = expr();

        if (!in.is('<') && !in.is(Tag.LE) && !in.is(Tag.GE) && !in.is('>')) {
            return expr;
        }

        Token operator = in.getLookahead();
        SourcePosition position = in.getLookaheadPosition();
        in.move();
        return new Rel(operator, expr, expr(), position);
    }

    /** Parses addition and subtraction. */
    private Expr expr() throws IOException {
        Expr expr = term();

        while (in.is('+') || in.is('-')) {
            Token operator = in.getLookahead();
            SourcePosition position = in.getLookaheadPosition();
            in.move();
            expr = new Arith(operator, expr, term(), position);
        }
        return expr;
    }

    /** Parses multiplication and division. */
    private Expr term() throws IOException {
        Expr expr = unary();

        while (in.is('*') || in.is('/')) {
            Token operator = in.getLookahead();
            SourcePosition position = in.getLookaheadPosition();
            in.move();
            expr = new Arith(operator, expr, unary(), position);
        }
        return expr;
    }

    /** Parses unary negation or logical not before a factor. */
    private Expr unary() throws IOException {
        if (in.is('-')) {
            SourcePosition position = in.getLookaheadPosition();
            in.move();
            return new Unary(Word.MINUS, unary(), position);
        }
        if (in.is('!')) {
            Token operator = in.getLookahead();
            SourcePosition position = in.getLookaheadPosition();
            in.move();
            return new Not(operator, unary(), position);
        }
        return factor();
    }

    /** Parses a literal, identifier, parenthesized expression, or function call. */
    private Expr factor() throws IOException {

        return switch (in.getLookahead().getTag()) {
            case '{' -> functionCall();
            case Tag.NUM -> literal(Type.INT);
            case Tag.REAL -> literal(Type.FLOAT);
            case Tag.TRUE -> {
                in.move();
                yield Constant.TRUE;
            }
            case Tag.FALSE -> {
                in.move();
                yield Constant.FALSE;
            }
            case Tag.ID -> identifier();
            default -> throw in.syntaxError("syntax error, unexpected " + in.getLookahead());
        };
    }

    private Expr literal(Type type) throws IOException {
        Expr constant = new Constant(in.getLookahead(), type, in.getLookaheadPosition());
        in.move();
        return constant;
    }

    private Expr identifier() throws IOException {
        SourcePosition position = in.getLookaheadPosition();
        Word name = in.matchIdentifier();

        Id declaration = ctx.symbols.get(name);
        if (declaration == null) {
            FieldAccess field = ctx.implicitFieldAccess(name, position);
            if (field == null) {
                throw new UndeclaredSymbolException(position, name.toString());
            }
            return field;
        }

        Id id = reference(declaration, name, position);
        if (in.is('[')) {
            return arrayAccess(id);
        }
        return in.is('.') ? memberAccess(id) : id;
    }

    /** Returns whether the lookahead can begin a function-call argument. */
    private boolean startsExpression() {
        return switch (in.getLookahead().getTag()) {
            case Tag.ID, Tag.NUM, Tag.REAL, Tag.TRUE, Tag.FALSE, '(', '{', '-', '!' -> true;
            default -> false;
        };
    }

    /**
     * Parses {@code { name arg ... }}. Arguments may be separated by commas
     * or by whitespace aloneint res { res add }
     */
    private Expr functionCall() throws IOException {
        in.match('{');
        SourcePosition callPosition = in.getLookaheadPosition();
        Word name = in.matchIdentifier();

        ParseContext.FunctionInfo function = ctx.functionTable.get(name.getLexeme());

        if (!ctx.functionTable.containsKey(name.getLexeme())) {
            throw new SyntaxException(callPosition, "unknown function " + name);
        }

        if (function.isVoid()) {
            throw new SyntaxException(callPosition, "void function cannot be used as an expression");
        }

        List<Expr> arguments = new ArrayList<>();
        while (!in.is('}')) {
            arguments.add(bool());
            if (in.is(',')) {
                in.move();
            } else if (!in.is('}') && !startsExpression()) {
                throw in.syntaxError("expected another function argument or '}'");
            }
        }
        in.match('}');

        List<Type> parameterTypes = function.parameterTypes();
        if (arguments.size() != parameterTypes.size()) {
            throw new SyntaxException(callPosition,
                    "function %s expects %d arguments but received %d"
                            .formatted(name, parameterTypes.size(), arguments.size()));
        }
        for (int i = 0; i < arguments.size(); i++) {
            Expr argument = arguments.get(i);
            if (!TypeUtils.isAssignable(parameterTypes.get(i), argument.getType())) {
                throw new SyntaxException(argument.getSourcePosition(),
                        "%s was called with incompatible types, expected %s, recived: %S"
                                .formatted(name, parameterTypes.get(i), argument.getType()));
            }
        }

        return new FunctionCall(name, function.returnType(), arguments, in.getLookaheadPosition());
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
    Access arrayAccess(Id id) throws IOException {
        SourcePosition accessPosition = in.getLookaheadPosition();
        Type type = id.getType();
        Expr location = null;

        do {
            if (!(type instanceof Array array)) {
                throw in.syntaxError(location == null
                        ? "%s is not an array".formatted(id)
                        : "too many subscripts for %s".formatted(id));
            }

            in.match('[');
            Expr index = bool();
            in.match(']');

            type = array.getElementType();
            Expr offset = offset(index, type.getWidth());
            location = location == null
                    ? offset
                    : new Arith(new Token('+'), location, offset, accessPosition);
        } while (in.is('['));

        return new Access(id, location, type, accessPosition);
    }

    /** {@code index * width}, positioned at the index. */
    private static Expr offset(Expr index, int width) {
        SourcePosition position = index.getSourcePosition();
        return new Arith(new Token('*'), index, new Constant(width, position), position);
    }

    /** Parses {@code .field} after a window instance. */
    FieldAccess memberAccess(Id instance) throws IOException {
        if (!(instance.getType() instanceof WindowType windowType)) {
            throw new SyntaxException(instance.getSourcePosition(),
                    "%s is not a window instance".formatted(instance));
        }

        in.match('.');
        SourcePosition fieldPosition = in.getLookaheadPosition();
        Word fieldName = in.matchIdentifier();

        WindowType.Field field = windowType.field(fieldName.getLexeme());
        if (field == null) {
            throw new SyntaxException(fieldPosition,
                    "window %s has no field %s".formatted(windowType, fieldName));
        }
        return new FieldAccess(instance, field, fieldPosition);
    }

    static Id reference(Id declaration, Word name, SourcePosition position) {
        return new Id(name, declaration.getType(), declaration.getRelativeAddress(), position);
    }
}