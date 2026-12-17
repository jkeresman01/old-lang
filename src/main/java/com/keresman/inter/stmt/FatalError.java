package com.keresman.inter.stmt;

import com.keresman.diagnostics.SourcePosition;
import com.keresman.inter.expr.Expr;
import com.keresman.types.Type;

/**
 * Halts execution immediately with an integer error code, bypassing recovery
 * handlers.
 */
public final class FatalError extends Stmt {

    private final Expr code;

    /**
     * Creates a fatal error after checking that its code is an integer.
     *
     * @param code fatal error code expression
     * @param sourcePosition location of the {@code error} keyword
     */
    public FatalError(Expr code, SourcePosition sourcePosition) {
        super(sourcePosition);
        if (code.getType() != Type.INT) {
            error("error code must have type int", code.getSourcePosition());
        }
        this.code = code;
    }

    /** Emits an immediate halt with the evaluated error code. */
    @Override
    public void generate(int beginLabel, int afterLabel) {
        emit("halt error " + code.reduce());
    }
}
