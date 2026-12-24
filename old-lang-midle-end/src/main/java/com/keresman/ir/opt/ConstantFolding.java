package com.keresman.ir.opt;

import com.keresman.BasicBlock;
import com.keresman.Instr;
import com.keresman.IrFunction;

/**
 * Evaluates integer operations on constants, applies a few algebraic
 * identities ({@code x + 0}, {@code x * 1}, ...) and drops {@code x = x}.
 */
public final class ConstantFolding implements Pass {

    @Override
    public boolean run(IrFunction function) {
        boolean changed = false;

        for (BasicBlock basicBlock : function.basicBlocks) {
            for (int i = 0; i < basicBlock.instrs.size(); i++) {
                Instr old = basicBlock.instrs.get(i);
                Instr now = Fold.simplify(old);

                if (now instanceof Instr.Copy copy && copy.dest().equals(copy.src())) {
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
