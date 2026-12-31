package com.keresman.cfg;

import com.keresman.ir.Instr;
import com.keresman.parser.LinearFunction;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Partitions a linear instruction list into basic blocks with the leader
 * algorithm:
 *
 * <ul>
 *   <li>the first instruction is a leader,</li>
 *   <li>the target of any jump (or push_recover handler) is a leader,</li>
 *   <li>the instruction after a jump, push_recover or terminator is a leader.</li>
 * </ul>
 *
 * Labels that are not on a leader are never jumped to and are dropped.
 */
public final class ControlFlowGraphBuilder {

    private ControlFlowGraphBuilder() {
    }

    /**
     * Partitions a linear function into basic blocks and builds its edges.
     *
     * @param linear function with labels attached to instructions
     * @return graph whose edges have been rebuilt
     * @throws IllegalStateException if an instruction targets an unknown label
     */
    public static ControlFlowGraph build(LinearFunction linear) {
        List<LinearFunction.Line> code = linear.code();
        int n = code.size();

        if (n == 0) {
            List<BasicBlock> basicBlocks = new ArrayList<>(List.of(new BasicBlock(1)));
            return new ControlFlowGraph(linear.name(), basicBlocks);
        }

        Map<String, Integer> labelIndex = new HashMap<>();
        for (int i = 0; i < n; i++) {
            for (String label : code.get(i).labels()) {
                labelIndex.put(label, i);
            }
        }

        boolean[] leader = new boolean[n];
        leader[0] = true;
        for (int i = 0; i < n; i++) {
            Instr instr = code.get(i).instr();
            String target = instr.jumpTarget();

            if (target != null) {
                Integer index = labelIndex.get(target);
                if (index == null) {
                    throw new IllegalStateException("function %s: jump to unknown label %s in '%s'"
                            .formatted(linear.name(), target, instr));
                }
                leader[index] = true;
            }
            if ((target != null || !instr.fallsThrough()) && i + 1 < n) {
                leader[i + 1] = true;
            }
        }

        List<BasicBlock> basicBlocks = new ArrayList<>();
        BasicBlock current = null;
        for (int i = 0; i < n; i++) {
            if (leader[i]) {
                current = new BasicBlock(basicBlocks.size() + 1);
                current.labels.addAll(code.get(i).labels());
                basicBlocks.add(current);
            }
            current.instrs.add(code.get(i).instr());
        }

        ControlFlowGraph function = new ControlFlowGraph(linear.name(), basicBlocks);
        function.rebuild();
        return function;
    }
}
