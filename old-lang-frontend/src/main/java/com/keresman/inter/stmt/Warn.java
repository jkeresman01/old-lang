package com.keresman.inter.stmt;

import com.keresman.diagnostics.SourcePosition;
import com.keresman.inter.expr.Expr;
import com.keresman.types.Type;

/**
 * Raises a recoverable warning with an integer code.
 *
 * <p>The runtime transfers to the nearest active recovery handler. If none is
 * active, it reports the warning and continues after this instruction.
 */
public final class Warn extends Stmt {

    private final Expr code;

    /**
     * Creates a warning after checking that its code is an integer.
     *
     * @param code warning code expression
     * @param sourcePosition location of the {@code warn} keyword
     */
    public Warn(Expr code, SourcePosition sourcePosition) {
        super(sourcePosition);
        if (code.getType() != Type.INT) {
            error("warning code must have type int", code.getSourcePosition());
        }
        this.code = code;
    }

    /** Emits a recoverable raise with the evaluated warning code. */
    @Override
    public void generate(int beginLabel, int afterLabel) {
        emit("raise recoverable " + code.reduce());
    }
}
