package com.keresman.inter.stmt;

import com.keresman.diagnostics.SourcePosition;
import com.keresman.inter.expr.Expr;

/**
 * Returns from the current function, optionally carrying a value.
 */
public final class Return extends Stmt {

    private final Expr value;

    /**
     * Creates a return statement.
     *
     * @param value returned expression, or {@code null} for a void return
     * @param sourcePosition position of the {@code return} keyword
     */
    public Return(Expr value, SourcePosition sourcePosition) {
        super(sourcePosition);
        this.value = value;
    }

    /**
     * Emits the return instruction after reducing its value, if present.
     */
    @Override
    public void generate(int beginLabel, int afterLabel) {
        emit(value == null ? "return" : "return " + value.reduce());
    }
}
