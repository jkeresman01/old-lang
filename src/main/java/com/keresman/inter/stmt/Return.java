package com.keresman.inter.stmt;

import com.keresman.diagnostics.SourcePosition;
import com.keresman.inter.expr.Expr;

import java.util.List;

/**
 * Returns from the current function, optionally carrying a value.
 */
public final class Return extends Stmt {

    private final Expr value;
    private final List<CleanupAction> cleanups;

    /**
     * Creates a return with the cleanups required for active window scopes.
     *
     * @param value returned expression, or {@code null} for a void return
     * @param sourcePosition location of the {@code return} keyword
     * @param cleanups scope cleanup actions in execution order
     */
    public Return(Expr value, SourcePosition sourcePosition, List<CleanupAction> cleanups) {
        super(sourcePosition);
        this.value = value;
        this.cleanups = List.copyOf(cleanups);
    }

    /**
     * Emits the return instruction after reducing its value, if present.
     */
    @Override
    public void generate(int beginLabel, int afterLabel) {
        Expr result = value == null ? null : value.reduce();
        cleanups.forEach(CleanupAction::generate);
        emit(result == null ? "return" : "return " + result);
    }
}
