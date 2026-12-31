package com.keresman.cfg;

import com.keresman.ir.Instr;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * A function as a control-flow graph. {@code blocks} is in layout order, and
 * layout matters: a block that does not end in a jump falls into the next
 * one. The first block is the entry.
 */
public final class ControlFlowGraph {

    public final String name;
    public final List<BasicBlock> basicBlocks;

    /**
     * Creates a graph from blocks in layout order.
     *
     * @param name function name
     * @param basicBlocks blocks; the first block is the entry
     */
    public ControlFlowGraph(String name, List<BasicBlock> basicBlocks) {
        this.name = name;
        this.basicBlocks = basicBlocks;
    }

    /** Returns the first block, which is the function entry point. */
    public BasicBlock entry() {
        return basicBlocks.getFirst();
    }

    /**
     * Builds a lookup from every block label to its owning block.
     *
     * @return label-to-block map
     */
    public Map<String, BasicBlock> labelMap() {
        Map<String, BasicBlock> byLabel = new HashMap<>();
        for (BasicBlock basicBlock : basicBlocks) {
            for (String label : basicBlock.labels) {
                byLabel.put(label, basicBlock);
            }
        }
        return byLabel;
    }

    /**
     * Rebuilds successor and predecessor lists from the instructions and the
     * layout. A {@code push_recover} gets an edge to its handler, so handlers
     * are reachable; edges from individual calls and raises to handlers are
     * not modelled (see {@code DeadStores} for how that is made safe).
     */
    public void rebuild() {
        Map<String, BasicBlock> byLabel = labelMap();
        for (BasicBlock basicBlock : basicBlocks) {
            basicBlock.successors.clear();
            basicBlock.predecessors.clear();
        }

        for (int i = 0; i < basicBlocks.size(); i++) {
            BasicBlock basicBlock = basicBlocks.get(i);
            Instr last = basicBlock.last();

            if (last != null && last.jumpTarget() != null) {
                BasicBlock target = byLabel.get(last.jumpTarget());
                if (target == null) {
                    throw new IllegalStateException(
                            "function %s: jump to unknown label %s".formatted(name, last.jumpTarget()));
                }
                link(basicBlock, target);
            }

            boolean fallsThrough = last == null || last.fallsThrough();
            if (fallsThrough && i + 1 < basicBlocks.size()) {
                link(basicBlock, basicBlocks.get(i + 1));
            }
        }
    }

    private static void link(BasicBlock from, BasicBlock to) {
        if (!from.successors.contains(to)) {
            from.successors.add(to);
            to.predecessors.add(from);
        }
    }
}
