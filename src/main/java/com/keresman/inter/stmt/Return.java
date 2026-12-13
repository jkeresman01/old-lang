package com.keresman.inter.stmt;

import com.keresman.diagnostics.SourcePosition;
import com.keresman.inter.expr.Expr;

import java.util.List;

/**
 * Returns from the current function, optionally carrying a value.
 */
public final class Return extends Stmt {

    private final Expr value;
    private final List<WindowClose> cleanups;

    public Return(Expr value, SourcePosition sourcePosition, List<WindowClose> cleanups) {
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
        cleanups.forEach(WindowClose::generate);
        emit(result == null ? "return" : "return " + result);
    }
}
