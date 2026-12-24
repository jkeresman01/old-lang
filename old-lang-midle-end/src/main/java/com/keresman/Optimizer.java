package com.keresman;

import com.keresman.ir.opt.BranchFolding;
import com.keresman.ir.opt.CleanupBlocks;
import com.keresman.ir.opt.ConstantFolding;
import com.keresman.ir.opt.CopyPropagation;
import com.keresman.ir.opt.Pass;

import java.util.List;
import java.util.Set;

/**
 * Runs a list of passes over a function until none of them changes it
 * (or a round limit is hit, as a guard against two passes undoing each
 * other).
 */
public final class Optimizer {

    @FunctionalInterface
    public interface Listener {
        void afterPass(String passName, IrFunction function);
    }

    private static final int MAX_ROUNDS = 32;

    private final List<Pass> passes;

    public Optimizer(List<Pass> passes) {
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

    /** @return the number of rounds that ran */
    public int run(IrFunction function, Listener listener) {
        int rounds = 0;
        boolean changed;

        do {
            changed = false;
            for (Pass pass : passes) {
                function.relink();
                if (pass.run(function)) {
                    changed = true;
                    function.relink();
                    if (listener != null) {
                        listener.afterPass(pass.name(), function);
                    }
                }
            }
            rounds++;
        } while (changed && rounds < MAX_ROUNDS);

        return rounds;
    }
}
