package com.keresman.optimizer;

import com.keresman.cfg.ControlFlowGraph;
import com.keresman.jndi.ConfigurationKey;
import com.keresman.jndi.ConfigurationReader;

import java.util.List;

/**
 * Runs a list of passes over a function until none of them changes it
 * (or the configured round limit is hit, as a guard against passes undoing
 * each other).
 */
public final class Optimizer {

    /** Receives the graph after an optimization pass changes it. */
    @FunctionalInterface
    public interface Listener {
        /**
         * Called after the graph has been rebuilt following a changed pass.
         *
         * @param passName name of the pass that changed the function
         * @param function updated function graph
         */
        void afterPass(String passName, ControlFlowGraph function);
    }

    private final List<OptimizationPass> passes;

    /**
     * Creates an optimizer with the supplied pass order.
     *
     * @param passes passes to execute on each optimization round
     */
    public Optimizer(List<OptimizationPass> passes) {
        this.passes = List.copyOf(passes);
    }

    /**
     * Creates the default pipeline: copy propagation, constant folding,
     * branch folding, and block cleanup.
     *
     * @return optimizer configured with the standard passes
     */
    public static Optimizer optimize() {
        return new Optimizer(List.of(
                new CopyPropagation(),
                new ConstantFolding(),
                new BranchFolding(),
                new CleanupBlocks()));

    }

    /**
     * Runs the configured passes until a round makes no changes or the
     * configured maximum number of rounds is reached.
     *
     * @param function graph to optimize
     * @param listener optional observer called after a changed pass; may be
     *                 {@code null}
     * @return number of optimization rounds performed
     */
    public int run(ControlFlowGraph function, Listener listener) {
        ConfigurationReader configurationReader = ConfigurationReader.getInstance();
        int maxRounds = configurationReader.getValue(ConfigurationKey.MAX_OPTIMIZATION_ROUNDS);

        int rounds = 0;
        boolean changed;

        do {
            changed = false;
            for (OptimizationPass pass : passes) {
                function.rebuild();
                if (pass.run(function)) {
                    changed = true;
                    function.rebuild();
                    if (listener != null) {
                        listener.afterPass(pass.name(), function);
                    }
                }
            }
            rounds++;
        } while (changed && rounds < maxRounds);

        return rounds;
    }
}
