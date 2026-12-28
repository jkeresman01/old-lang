package com.keresman.optimizer;

import com.keresman.cfg.ControlFlowGraph;
import com.keresman.jndi.ConfigurationKey;
import com.keresman.jndi.ConfigurationReader;

import java.util.List;

/**
 * Runs a list of passes over a function until none of them changes it
 * (or a round limit is hit, as a guard against two passes undoing each
 * other).
 */
public final class Optimizer {

    @FunctionalInterface
    public interface Listener {
        void afterPass(String passName, ControlFlowGraph function);
    }

    private final List<OptimizationPass> passes;

    public Optimizer(List<OptimizationPass> passes) {
        this.passes = List.copyOf(passes);
    }

    /**
     * The default pipeline. Order matters: copy propagation,
     * constants folding, branch folding, dead code elimination
     */
    public static Optimizer optimize() {
        return new Optimizer(List.of(
                new CopyPropagation(),
                new ConstantFolding(),
                new BranchFolding(),
                new CleanupBlocks()));

    }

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
