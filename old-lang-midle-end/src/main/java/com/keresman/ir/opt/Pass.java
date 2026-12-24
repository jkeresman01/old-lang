package com.keresman.ir.opt;

import com.keresman.IrFunction;
import com.keresman.Optimizer;

/**
 * One optimization. Passes edit the function in place and must leave it
 * valid; the {@link Optimizer} calls {@code relink()} around every pass.
 */
public interface Pass {

    /** @return true if the function was changed */
    boolean run(IrFunction function);

    default String name() {
        return getClass().getSimpleName();
    }
}
