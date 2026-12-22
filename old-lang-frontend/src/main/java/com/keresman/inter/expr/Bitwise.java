package com.keresman.inter.expr;

import com.keresman.diagnostics.SourcePosition;
import com.keresman.types.Token;
import com.keresman.types.Type;

/**
 * An integer bitwise expression, such as {@code a & b} or {@code a | b}.
 */
public class Bitwise extends Op {

    private final Expr left;
    private final Expr right;

    /**
     * Creates a bitwise expression with the operator's source location.
     *
     * @param token bitwise operator
     * @param left left operand
     * @param right right operand
     * @param sourcePosition location of the operator in source
     */
    public Bitwise(Token token, Expr left, Expr right, SourcePosition sourcePosition) {
        super(token, Type.INT, sourcePosition);
        this.left = left;
        this.right = right;

        if (!isIntegral(left.getType()) || !isIntegral(right.getType())) {
            error("type error, bitwise operands must be int or char, left type: %s - right type: %s"
                    .formatted(left.getType(), right.getType()), sourcePosition);
        }
    }

    private static boolean isIntegral(Type type) {
        return type == Type.INT || type == Type.CHAR;
    }

    @Override
    public Expr generate() {
        return new Bitwise(op, left.reduce(), right.reduce(), getSourcePosition());
    }

    @Override
    public String toString() {
        return left + " " + op + " " + right;
    }
}
