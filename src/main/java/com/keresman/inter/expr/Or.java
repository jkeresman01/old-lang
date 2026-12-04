
package com.keresman.inter.expr;

import com.keresman.diagnostics.SourcePosition;
import com.keresman.types.Token;

/**
 * Logical disjunction (a || b) with short-circuit evaluation.
 *
 * Generates jumping code: if the left operand is true, control goes straight
 * to the true target without evaluating the right operand. And has the mirror
 * image of this logic, with true and false swapped.
 */
public class Or extends Logical {

    /**
     * Creates a disjunction node.
     *
     * @param token the operator token (||)
     * @param left the left operand, evaluated first
     * @param right the right operand, evaluated only if the left is false
     */
    public Or(Token token, Expr left, Expr right) {
        super(token, left, right);
    }

    public Or(Token token, Expr left, Expr right, SourcePosition sourcePosition) {
        super(token, left, right, sourcePosition);
    }

    /**
     * Emits short-circuit jumping code for this disjunction.
     *
     * The disjunction is true if the left operand is true, so the true exit of
     * the left operand is the true target of the whole expression, and its
     * false exit falls through to the first instruction of the right operand.
     *
     * If trueLabel is FALLTHROUGH, a fresh label is allocated as the exit for
     * "left operand was true" and emitted after the right operand, so a true
     * left operand skips past this expression's code. If trueLabel is given,
     * the caller owns that label and it is not emitted here.
     *
     * @param trueLabel label to jump to if the disjunction is true, or FALLTHROUGH
     * @param falseLabel label to jump to if the disjunction is false, or FALLTHROUGH
     */
    @Override
    public void jumping(int trueLabel, int falseLabel) {
        boolean ownsTrueExit = trueLabel == FALLTHROUGH;
        int trueExit = ownsTrueExit ? generateNewLabel() : trueLabel;

        left.jumping(trueExit, FALLTHROUGH);
        right.jumping(trueLabel, falseLabel);

        if (ownsTrueExit) {
            emitLabel(trueExit);
        }
    }
}