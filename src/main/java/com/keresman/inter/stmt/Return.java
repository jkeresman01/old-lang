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

    /**
     * Creates a return statement.
     *
     * @param value returned expression, or {@code null} for a void return
     * @param sourcePosition position of the {@code return} keyword
     */
    public Return(Expr value, SourcePosition sourcePosition) {
        this(value, sourcePosition, List.of());
    }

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
