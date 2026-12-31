package com.keresman.optimizer;

import com.keresman.cfg.ControlFlowGraph;

/**
 * One optimization. Passes edit the function in place and must leave it
 * valid; the {@link Optimizer} calls {@code relink()} around every pass.
 */
public interface OptimizationPass {

    /**
     * Applies this pass in place.
     *
     * @param controlFlowGraph function to transform
     * @return {@code true} if the graph changed
     */
    boolean run(ControlFlowGraph controlFlowGraph);

    /** Returns the pass name used in optimization traces. */
    default String name() {
        return getClass().getSimpleName();
    }
}
