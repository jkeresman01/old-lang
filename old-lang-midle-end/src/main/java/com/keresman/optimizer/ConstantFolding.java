package com.keresman.optimizer;

import com.keresman.cfg.BasicBlock;
import com.keresman.ir.Copy;
import com.keresman.ir.Instr;
import com.keresman.cfg.ControlFlowGraph;

/**
 * Evaluates integer operations on constants, applies a few algebraic
 * identities ({@code x + 0}, {@code x * 1}, ...) and drops {@code x = x}.
 */
public final class ConstantFolding implements OptimizationPass {

    /**
     * Folds constant expressions and removes self-copies in place.
     *
     * @param controlFlowGraph function to transform
     * @return {@code true} if any instruction changed
     */
    @Override
    public boolean run(ControlFlowGraph controlFlowGraph) {
        boolean changed = false;

        for (BasicBlock basicBlock : controlFlowGraph.basicBlocks) {
            for (int i = 0; i < basicBlock.instrs.size(); i++) {
                Instr old = basicBlock.instrs.get(i);
                Instr now = InstructionRewriter.rewrite(old);

                if (now instanceof Copy copy && copy.dest().equals(copy.src())) {
                    basicBlock.instrs.remove(i--);
                    changed = true;
                } else if (!now.equals(old)) {
                    basicBlock.instrs.set(i, now);
                    changed = true;
                }
            }
        }
        return changed;
    }
}
