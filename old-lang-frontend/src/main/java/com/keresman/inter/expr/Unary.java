package com.keresman.inter.expr;

import com.keresman.diagnostics.SourcePosition;
import com.keresman.types.Token;
import com.keresman.types.Type;
import com.keresman.types.TypeUtils;

import java.util.Optional;

/**
 * A unary arithmetic expression, such as the negation -x. This is the
 * one-operand counterpart to Arith.
 */
public class Unary extends Expr {

    private final Expr operand;

    /**
     * Creates a unary arithmetic expression with its operator location.
     *
     * @param token unary operator
     * @param operand expression to which the operator applies
     * @param sourcePosition location of the operator in source
     */
    public Unary(Token token, Expr operand, SourcePosition sourcePosition) {
        super(token, null, sourcePosition);
        this.operand = operand;

        Optional<Type> resultType = TypeUtils.max(Type.INT, operand.getType());
        if (resultType.isEmpty()) {
            error("type error", sourcePosition);
        }
        this.type = resultType.get();
    }

    /**
     * Returns a unary expression whose operand has been reduced to a single
     * address, so the result can appear directly in a three-address
     * instruction.
     *
     * @return a new unary node with a reduced operand
     */
    @Override
    public Expr generate() {
        return new Unary(op, operand.reduce(), getSourcePosition());
    }

    /**
     * Returns the expression in source-like form, for example "- t1".
     *
     * @return the operator followed by the operand
     */
    @Override
    public String toString() {
        return op + " " + operand;
    }
}