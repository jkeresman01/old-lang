package com.keresman.inter.stmt;

import com.keresman.inter.expr.Expr;
import com.keresman.types.Type;

/**
 * A do-while loop: the body runs once, then repeats while the condition is
 * true.
 *
  */
public class Do extends Stmt {

    private Expr condition;
    private Stmt body;

    /**
     * Supplies the condition and body, and checks that the condition is boolean.
     *
     * @param condition the loop condition, evaluated after each pass of the body
     * @param body the statement executed on each pass
     */
    public void init(Expr condition, Stmt body) {
        this.condition = condition;
        this.body = body;

        if (condition.getType() != Type.BOOL) {
            error("Boolean expression is required in do", condition.getSourcePosition());
        }
    }

    /**
     * Emits code for the loop. The body comes first, followed by a label for
     * the condition, and the condition jumps back to the beginning while it is
     * true. When it is false, control falls through to the code after the loop.
     *
     * The label for the beginning is emitted by the caller. The after label
     * is saved so that a break inside the body can jump to it.
     *
     * @param beginLabel label marking the beginning of the loop
     * @param afterLabel label marking the first instruction after the loop
     */
    @Override
    public void generate(int beginLabel, int afterLabel) {
        after = afterLabel;

        int conditionLabel = generateNewLabel();
        body.generate(beginLabel, conditionLabel);
        emitLabel(conditionLabel);

        condition.jumping(beginLabel, FALLTHROUGH);
    }
}