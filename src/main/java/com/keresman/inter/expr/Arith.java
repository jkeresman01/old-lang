package com.keresman.inter.expr;

import com.keresman.diagnostics.SourcePosition;
import com.keresman.types.Token;
import com.keresman.types.Type;
import java.util.Optional;

/**
 * A binary arithmetic expression, such as a + b or a * b.
 *
 * The result type is the wider of the two operand types, following the
 * widening order char, int, float. If the operand types cannot be coerced to
 * a common numeric type, constructing the node is a type error.
 */
public class Arith extends Op {

    private final Expr left;
    private final Expr right;

    /**
     * Creates a binary arithmetic expression and computes its result type.
     *
     * @param token the operator token, for example the plus sign
     * @param left the left operand
     * @param right the right operand
     */
    public Arith(Token token, Expr left, Expr right) {
        this(token, left, right, left.getSourcePosition());
    }

    public Arith(Token token, Expr left, Expr right, SourcePosition sourcePosition) {
        super(token, null, sourcePosition);

        this.left = left;
        this.right = right;

        Optional<Type> resultType = Type.max(left.getType(), right.getType());
        if (resultType.isEmpty()) {
            error("type error, left type: %s - right type: %s"
                    .formatted(left.getType(), right.getType()), sourcePosition);
        }
        this.type = resultType.get();
    }

    /**
     * Returns an arithmetic expression whose operands have both been reduced
     * to single addresses, so the result can appear directly in a
     * three-address instruction such as t1 = a + b.
     *
     * @return a new arithmetic node with reduced operands
     */
    @Override
    public Expr generate() {
        return new Arith(op, left.reduce(), right.reduce(), getSourcePosition());
    }

    /**
     * Returns the expression in source-like form, for example "a + b".
     *
     * @return the left operand, the operator and the right operand
     */
    @Override
    public String toString() {
        return left + " " + op + " " + right;
    }
}