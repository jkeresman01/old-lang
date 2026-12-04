package com.keresman.inter.expr;

import com.keresman.diagnostics.SourcePosition;
import com.keresman.types.Token;

/**
 * Logical conjunction (a && b) with short-circuit evaluation.
 *
 * Generates jumping code: if the first operand is false, control goes straight
 * to the false target without evaluating the second operand.
 */
public class And extends Logical {

    /**
     * Creates a conjunction node.
     *
     * @param token the operator token (&&)
     * @param left the left operand, evaluated first
     * @param right the right operand, evaluated only if the left is true
     */
    public And(Token token, Expr left, Expr right) {
        super(token, left, right);
    }

    public And(Token token, Expr left, Expr right, SourcePosition sourcePosition) {
        super(token, left, right, sourcePosition);
    }

    /**
     * Emits short-circuit jumping code for this conjunction.
     *
     * If the false label is 0 (fall through), a fresh label is allocated for
     * the "left operand was false" exit and emitted after the second operand,
     * so a false left operand skips past this expression's code.
     *
     * @param t label to jump to if the conjunction is true, or 0 to fall through
     * @param f label to jump to if the conjunction is false, or 0 to fall through
     */
    @Override
    public void jumping(int t, int f) {
        int label = f != FALLTHROUGH ? f : generateNewLabel();

        left.jumping(FALLTHROUGH, label);
        right.jumping(t, f);

        if (f == 0) {
            emitLabel(label);
        }
    }
}