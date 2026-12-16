package com.keresman.inter.stmt;

import com.keresman.diagnostics.SourcePosition;
import com.keresman.inter.expr.Expr;
import com.keresman.types.Type;

/**
 * Raises a recoverable warning with an integer code.
 */
public final class Warn extends Stmt {

    private final Expr code;

    public Warn(Expr code, SourcePosition sourcePosition) {
        super(sourcePosition);
        if (code.getType() != Type.INT) {
            error("warning code must have type int", code.getSourcePosition());
        }
        this.code = code;
    }

    @Override
    public void generate(int beginLabel, int afterLabel) {
        emit("raise recoverable " + code.reduce());
    }
}
