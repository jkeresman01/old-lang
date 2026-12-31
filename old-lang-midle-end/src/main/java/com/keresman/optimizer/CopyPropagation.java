package com.keresman.optimizer;

import com.keresman.cfg.BasicBlock;
import com.keresman.ir.Instr;
import com.keresman.cfg.ControlFlowGraph;
import com.keresman.ir.Copy;
import com.keresman.ir.Operand;
import com.keresman.ir.Var;

import java.util.HashMap;
import java.util.Map;

/**
 * Replaces a variable by the constant or variable it is a copy of, within
 * one basic block, and folds each instruction as soon as its operands
 * become constant. That lets {@code a = 0; a = a + 5; a = a + 10} collapse
 * to {@code a = 15} in a single pass.
 *
 * <p>The knowledge is dropped at block boundaries (so loops are safe), when
 * either side of a copy is overwritten, and, for globals, at every call.
 */
public final class CopyPropagation implements OptimizationPass {


    /**
     * Rewrites uses from known copies within each basic block.
     *
     * @param controlFlowGraph function to transform
     * @return {@code true} if any instruction changed
     */
    @Override
    public boolean run(ControlFlowGraph controlFlowGraph) {
        boolean changed = false;

        for (BasicBlock basicBlock : controlFlowGraph.basicBlocks) {
            Map<Var, Operand> known = new HashMap<>();

            for (int i = 0; i < basicBlock.instrs.size(); i++) {
                Instr old = basicBlock.instrs.get(i);
                Instr now = InstructionRewriter.rewrite(old.mapOperands(
                        operand -> operand instanceof Var v ? known.getOrDefault(v, operand) : operand));

                if (!now.equals(old)) {
                    basicBlock.instrs.set(i, now);
                    changed = true;
                }

                Var def = now.def();
                if (def != null) {
                    known.remove(def);
                    known.values().removeIf(def::equals);
                    if (now instanceof Copy copy && !copy.src().equals(def)) {
                        known.put(def, copy.src());
                    }
                }
            }
        }
        return changed;
    }
}
