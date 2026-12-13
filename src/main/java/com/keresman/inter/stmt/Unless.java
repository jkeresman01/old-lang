package com.keresman.inter.stmt;

import com.keresman.inter.expr.Expr;
import com.keresman.types.Type;

/**
 * A conditional without an else part: if (condition) body.
 *
 * The condition is compiled as jumping code that falls through into the body
 * when false and jumps to the first instruction after the statement when
 * true.
 */
public class Unless extends Stmt {

    private final Expr condition;
    private final Stmt body;

    /**
     * Creates a conditional and checks that the condition is boolean.
     *
     * @param condition the expression to test
     * @param body the statement executed when the condition is true
     */
    public Unless(Expr condition, Stmt body) {
        this.condition = condition;
        this.body = body;

        if (condition.getType() != Type.BOOL) {
            error("Boolean expression is required in if", condition.getSourcePosition());
        }
    }

    /**
     * Emits code for the conditional. The condition jumps to the after label
     * when true and falls through into the body when false.
     *
     * @param beginLabel label marking the beginning of this statement (unused)
     * @param afterLabel label marking the first instruction after this statement
     */
    @Override
    public void generate(int beginLabel, int afterLabel) {
        int bodyLabel = generateNewLabel();

        condition.jumping(afterLabel, FALLTHROUGH);

        emitLabel(bodyLabel);
        body.generate(bodyLabel, afterLabel);
    }
}