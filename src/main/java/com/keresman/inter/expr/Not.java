package com.keresman.inter.expr;

import com.keresman.diagnostics.SourcePosition;
import com.keresman.types.Token;

/**
 * Not is technically a unary operator, but it shares enough with Logical
 * (boolean operand check, conversion of jumping code to a value through
 * generate) to extend it. The single operand is passed to the superclass as
 * both left and right.
 *
 * Negation needs no code of its own: it jumps to the operand's code with the
 * true and false labels swapped.
 */
public class Not extends Logical {

    /**
     * Creates a negation node.
     *
     * @param token the operator token (!)
     * @param operand the boolean expression being negated
     */
    public Not(Token token, Expr operand) {
        super(token, operand, operand);
    }

    public Not(Token token, Expr operand, SourcePosition sourcePosition) {
        super(token, operand, operand, sourcePosition);
    }

    /**
     * Emits jumping code for this negation by swapping the labels and
     * delegating to the operand. A true operand therefore leads to the false
     * target, and the other way round.
     *
     * @param trueLabel label to jump to if the negation is true, or FALLTHROUGH
     * @param falseLabel label to jump to if the negation is false, or FALLTHROUGH
     */
    @Override
    public void jumping(int trueLabel, int falseLabel) {
        right.jumping(falseLabel, trueLabel);
    }

    /**
     * Returns the expression in source-like form, for example "! a".
     *
     * @return the operator followed by the operand
     */
    @Override
    public String toString() {
        return op + " " + right;
    }
}
