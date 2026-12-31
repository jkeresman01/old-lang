package com.keresman.inter.stmt;

import com.keresman.inter.expr.Expr;
import com.keresman.types.Type;

/**
 * A conditional with an else part: if (condition) thenBranch else elseBranch.
 *
 * The condition is compiled as jumping code that falls through into the then
 * branch when true and jumps to the else branch when false. After the then
 * branch, control jumps over the else branch to the first instruction after
 * the whole statement.
 */
public class Else extends Stmt {

    private final Expr condition;
    private final Stmt thenBranch;
    private final Stmt elseBranch;

    /**
     * Creates a conditional and checks that the condition is boolean.
     *
     * @param condition the expression to test
     * @param thenBranch the statement executed when the condition is true
     * @param elseBranch the statement executed when the condition is false
     */
    public Else(Expr condition, Stmt thenBranch, Stmt elseBranch) {
        this.condition = condition;
        this.thenBranch = thenBranch;
        this.elseBranch = elseBranch;

        if (condition.getType() != Type.BOOL) {
            error("Boolean expression is required in if (bool) stmt1 else stmt2",
                    condition.getSourcePosition());
        }
    }

    /** Creates a builder for a conditional with an else branch. */
    public static Builder builder() {
        return new Builder();
    }

    /** Fluent builder for the condition and its two branches. */
    public static final class Builder {
        private Expr condition;
        private Stmt thenBranch;
        private Stmt elseBranch;

        private Builder() {
        }

        public Builder condition(Expr condition) {
            this.condition = condition;
            return this;
        }

        public Builder thenBranch(Stmt thenBranch) {
            this.thenBranch = thenBranch;
            return this;
        }

        public Builder elseBranch(Stmt elseBranch) {
            this.elseBranch = elseBranch;
            return this;
        }

        /** Creates the conditional from the configured fields. */
        public Else build() {
            return new Else(condition, thenBranch, elseBranch);
        }
    }

    /**
     * Emits code for the conditional. Layout of the generated code:
     *
     * condition jumping code (jumps to the else label when false),
     * then label, then branch, goto after, else label, else branch.
     *
     * @param beginLabel label marking the beginning of this statement
     * @param afterLabel label marking the first instruction after this statement
     */
    @Override
    public void generate(int beginLabel, int afterLabel) {
        int thenLabel = generateNewLabel();
        int elseLabel = generateNewLabel();

        condition.jumping(FALLTHROUGH, elseLabel);

        emitLabel(thenLabel);
        thenBranch.generate(thenLabel, afterLabel);
        emit("goto L" + afterLabel);

        emitLabel(elseLabel);
        elseBranch.generate(elseLabel, afterLabel);
    }
}