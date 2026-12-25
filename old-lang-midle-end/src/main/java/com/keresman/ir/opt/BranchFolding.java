package com.keresman.ir.opt;

import com.keresman.BasicBlock;
import com.keresman.Instr;
import com.keresman.IrFunction;

import java.util.Optional;

/**
 * Resolves conditional jumps whose operands are both constant: an
 * always-taken jump becomes a plain {@code goto}, a never-taken one is
 * deleted. {@link CleanupBlocks} then removes what became unreachable.
 */
public final class BranchFolding implements Pass {

    @Override
    public boolean run(IrFunction function) {
        boolean changed = false;

        for (BasicBlock basicBlock : function.basicBlocks) {
            if (!(basicBlock.last() instanceof Instr.CondJump jump)) {
                continue;
            }
            Optional<Boolean> taken = Fold.decide(jump);
            if (taken.isPresent()) {
                continue;
            }

            basicBlock.instrs.remove(basicBlock.instrs.size() - 1);

            if (taken.get()) {
                basicBlock.instrs.add(new Instr.Jump(jump.target()));
            }
            changed = true;
        }
        return changed;
    }
}
