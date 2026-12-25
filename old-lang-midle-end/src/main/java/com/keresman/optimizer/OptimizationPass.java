package com.keresman.optimizer;

import com.keresman.cfg.ControlFlowGraph;

/**
 * One optimization. Passes edit the function in place and must leave it
 * valid; the {@link Optimizer} calls {@code relink()} around every pass.
 */
public interface OptimizationPass {

    boolean run(ControlFlowGraph controlFlowGraph);

    default String name() {
        return getClass().getSimpleName();
    }
}
