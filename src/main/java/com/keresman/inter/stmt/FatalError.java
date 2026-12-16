package com.keresman.inter.stmt;

import com.keresman.diagnostics.SourcePosition;
import com.keresman.inter.expr.Expr;
import com.keresman.types.Type;

/**
 * Halts execution immediately with an integer error code.
 */
public final class FatalError extends Stmt {

    private final Expr code;

    public FatalError(Expr code, SourcePosition sourcePosition) {
        super(sourcePosition);
        if (code.getType() != Type.INT) {
            error("error code must have type int", code.getSourcePosition());
        }
        this.code = code;
    }

    @Override
    public void generate(int beginLabel, int afterLabel) {
        emit("halt error " + code.reduce());
    }
}
