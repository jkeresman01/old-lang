package com.keresman.optimizer;

import com.keresman.cfg.BasicBlock;
import com.keresman.ir.Instr;
import com.keresman.ir.Jump;
import com.keresman.ir.Nop;
import com.keresman.cfg.ControlFlowGraph;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Tidies the graph after other passes have changed it:
 *
 * <ol>
 *   <li>removes blocks that cannot be reached from the entry,</li>
 *   <li>removes {@code nop}s and jumps to the very next block,</li>
 *   <li>removes empty blocks, handing their labels to the next block,</li>
 *   <li>merges a block into its predecessor when that is its only entry.</li>
 * </ol>
 */
public final class CleanupBlocks implements OptimizationPass {

    /**
     * Removes unreachable, redundant, and mergeable blocks in place.
     *
     * @param controlFlowGraph function to clean up
     * @return {@code true} if blocks or instructions were removed or merged
     */
    @Override
    public boolean run(ControlFlowGraph controlFlowGraph) {
        boolean changed = false;
        changed |= removeUnreachable(controlFlowGraph);
        changed |= removeNopsAndRedundantJumps(controlFlowGraph);
        changed |= removeEmptyBlocks(controlFlowGraph);
        changed |= mergeBlocks(controlFlowGraph);
        controlFlowGraph.rebuild();
        return changed;
    }

    private boolean removeUnreachable(ControlFlowGraph function) {
        function.rebuild();
        Set<BasicBlock> seen = new HashSet<>();
        Deque<BasicBlock> work = new ArrayDeque<>(List.of(function.entry()));
        while (!work.isEmpty()) {
            BasicBlock basicBlock = work.pop();
            if (seen.add(basicBlock)) {
                work.addAll(basicBlock.successors);
            }
        }

        boolean changed = function.basicBlocks.removeIf(block -> !seen.contains(block));
        if (changed) {
            function.rebuild();
        }
        return changed;
    }

    private boolean removeNopsAndRedundantJumps(ControlFlowGraph function) {
        boolean changed = false;
        List<BasicBlock> basicBlocks = function.basicBlocks;

        for (int i = 0; i < basicBlocks.size(); i++) {
            BasicBlock basicBlock = basicBlocks.get(i);
            changed |= basicBlock.instrs.removeIf(instr -> instr instanceof Nop);

            if (basicBlock.last() instanceof Jump jump
                    && i + 1 < basicBlocks.size()
                    && basicBlocks.get(i + 1).labels.contains(jump.target())) {
                basicBlock.instrs.remove(basicBlock.instrs.size() - 1);
                changed = true;
            }
        }
        return changed;
    }

    private boolean removeEmptyBlocks(ControlFlowGraph function) {
        boolean changed = false;
        List<BasicBlock> basicBlocks = function.basicBlocks;

        for (int i = 0; i < basicBlocks.size() && basicBlocks.size() > 1; ) {
            BasicBlock basicBlock = basicBlocks.get(i);
            if (basicBlock.isEmpty() && i + 1 < basicBlocks.size()) {
                basicBlocks.get(i + 1).labels.addAll(basicBlock.labels);
                basicBlocks.remove(i);
                changed = true;
            } else if (basicBlock.isEmpty() && basicBlock.labels.isEmpty()) {
                basicBlocks.remove(i);
                changed = true;
            } else {
                i++;
            }
        }
        return changed;
    }

    private boolean mergeBlocks(ControlFlowGraph function) {
        boolean changed = false;
        boolean merged;

        do {
            merged = false;
            function.rebuild();
            List<BasicBlock> basicBlocks = function.basicBlocks;

            for (int i = 0; i + 1 < basicBlocks.size(); i++) {
                BasicBlock a = basicBlocks.get(i);
                BasicBlock b = basicBlocks.get(i + 1);
                Instr last = a.last();

                boolean plainFallThrough = last == null || (last.fallsThrough() && last.jumpTarget() == null);
                if (plainFallThrough
                        && a.successors.size() == 1 && a.successors.getFirst() == b
                        && b.predecessors.size() == 1) {
                    a.instrs.addAll(b.instrs);
                    basicBlocks.remove(i + 1);
                    merged = true;
                    changed = true;
                    break;
                }
            }
        } while (merged);

        return changed;
    }
}
