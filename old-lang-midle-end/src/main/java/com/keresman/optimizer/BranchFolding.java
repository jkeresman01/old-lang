package com.keresman.optimizer;

import com.keresman.cfg.BasicBlock;
import com.keresman.ir.CondJump;
import com.keresman.ir.Jump;
import com.keresman.cfg.ControlFlowGraph;

import java.util.Optional;

/**
 * Resolves conditional jumps whose operands are both constant: an
 * always-taken jump becomes a plain {@code goto}, a never-taken one is
 * deleted. {@link CleanupBlocks} then removes what became unreachable.
 */
public final class BranchFolding implements OptimizationPass {

    /**
     * Replaces constant conditional branches with a jump or fall-through.
     *
     * @param controlFlowGraph function to transform
     * @return {@code true} if any conditional branch was folded
     */
    @Override
    public boolean run(ControlFlowGraph controlFlowGraph) {
        boolean changed = false;

        for (BasicBlock basicBlock : controlFlowGraph.basicBlocks) {
            if (!(basicBlock.last() instanceof CondJump jump)) {
                continue;
            }
            Optional<Boolean> taken = InstructionRewriter.evaluateCondition(jump);
            if (taken.isEmpty()) {
                continue;
            }

            basicBlock.instrs.remove(basicBlock.instrs.size() - 1);

            if (taken.get()) {
                basicBlock.instrs.add(new Jump(jump.target()));
            }
            changed = true;
        }
        return changed;
    }
}
