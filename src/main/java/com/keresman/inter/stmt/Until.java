package com.keresman.inter.stmt;

import com.keresman.inter.Node;
import com.keresman.inter.expr.Expr;
import com.keresman.types.Type;

/**
 * A until loop: the body repeats as long as the condition is true.
 *
 * The node is built in two steps. The parser creates it first, so that it can
 * be registered as the enclosing statement for break, then parses the body
 * and calls init to supply the parts. generate must not be called before init.
 */
public class Until extends Stmt {

    private Expr condition;
    private Stmt body;

    /**
     * Supplies the condition and body, and checks that the condition is boolean.
     *
     * @param condition the loop condition, evaluated before each pass of the body
     * @param body the statement executed on each pass
     */
    public void init(Expr condition, Stmt body) {
        this.condition = condition;
        this.body = body;

        if (condition.getType() != Type.BOOL) {
            error("Boolean expression is required in until", condition.getSourcePosition());
        }
    }

    /**
     * Emits code for the loop. The condition is tested first and jumps to the
     * after label when false. When true it falls through into the body, and
     * after the body a jump returns to the beginning, where the condition is
     * tested again.
     *
     * The label for the beginning is emitted by the caller. The after label is
     * saved so that a break inside the body can jump to it.
     *
     * @param beginLabel label marking the beginning of the loop
     * @param afterLabel label marking the first instruction after the loop
     */
    @Override
    public void generate(int beginLabel, int afterLabel) {
        after = afterLabel;

        int bodyLabel = generateNewLabel();

        condition.jumping(afterLabel, FALLTHROUGH);

        emitLabel(bodyLabel);
        body.generate(bodyLabel, beginLabel);
        emit("goto L" + beginLabel);
    }
}