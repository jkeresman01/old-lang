package com.keresman.inter.expr;

import com.keresman.diagnostics.SourcePosition;
import java.util.Optional;

import com.keresman.types.Token;
import com.keresman.types.Type;

/**
 * Common base for the logical operators and, or and not, and for relational
 * expressions that share their boolean result handling.
 *
 * The node holds two operands and checks that they are both boolean. Subclasses
 * provide the short-circuit jumping code. This class supplies generate, which
 * turns a jumping expression into a value by storing true or false in a
 * temporary.
 */
public class Logical extends Expr {

    protected final Expr left;
    protected final Expr right;

    /**
     * Creates a logical expression and computes its result type.
     *
     * @param token the operator token
     * @param left the left operand
     * @param right the right operand; for a unary operator such as not, pass
     *        the same expression as left
     */
    public Logical(Token token, Expr left, Expr right) {
        this(token, left, right, left.getSourcePosition());
    }

    public Logical(Token token, Expr left, Expr right, SourcePosition sourcePosition) {
        super(token, null, sourcePosition);

        this.left = left;
        this.right = right;

        Optional<Type> resultType = check(left.getType(), right.getType());
        if (resultType.isEmpty()) {
            error("type error, left type: %s - right type: %s"
                    .formatted(left.getType(), right.getType()), sourcePosition);
        }
        this.type = resultType.get();
    }

    /**
     * Checks the operand types and gives the result type. The default accepts
     * only two booleans and yields bool. Subclasses may override it to accept
     * other operand types, as a relational operator does.
     *
     * @param leftType the type of the left operand
     * @param rightType the type of the right operand
     * @return bool if both operands are boolean, otherwise an empty Optional
     */
    public Optional<Type> check(Type leftType, Type rightType) {
        if (leftType == Type.BOOL && rightType == Type.BOOL) {
            return Optional.of(Type.BOOL);
        }

        return Optional.empty();
    }

    /**
     * Converts the jumping code of this expression into a value. Emits code
     * that assigns true or false to a new temporary and returns that temporary.
     *
     * @return the temporary holding the boolean result
     */
    @Override
    public Expr generate() {
        int falseLabel = generateNewLabel();
        int afterLabel = generateNewLabel();

        Temp temp = new Temp(type);
        jumping(FALLTHROUGH, falseLabel);

        emit(temp + " = true");
        emit("goto L" + afterLabel);

        emitLabel(falseLabel);
        emit(temp + " = false");
        emitLabel(afterLabel);

        return temp;
    }

    /**
     * Returns the expression in source-like form, for example "a && b".
     *
     * @return the left operand, the operator and the right operand
     */
    @Override
    public String toString() {
        return left + " " + op + " " + right;
    }
}