package com.keresman.io;

import com.keresman.cfg.BasicBlock;
import com.keresman.ir.Instr;
import com.keresman.cfg.ControlFlowGraph;

import java.io.PrintStream;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Prints a function in the same format {@link IrReader} accepts, so output
 * can be fed back in. With {@code showBlocks}, each block gets a header and
 * its outgoing edges.
 */
public final class IrPrinter {

    private IrPrinter() {
    }

    /**
     * Prints a function in TAC form.
     *
     * @param controlFlowGrap graph to print; its edges are rebuilt first
     * @param showBlocks whether to include block identifiers and successor edges
     * @param out destination stream
     */
    public static void print(ControlFlowGraph controlFlowGrap, boolean showBlocks, PrintStream out) {
        controlFlowGrap.rebuild();
        out.println("        controlFlowGrap " + controlFlowGrap.name + ":");

        for (BasicBlock block : controlFlowGrap.basicBlocks) {
            String indent = "";
            if (showBlocks) {
                out.println("B" + block.id + ":");
                indent = "    ";
            }

            List<String> labels = new ArrayList<>(block.labels);
            String firstLine = null;
            for (int i = 0; i < labels.size(); i++) {
                boolean last = i == labels.size() - 1;
                if (last && !block.instrs.isEmpty()) {
                    firstLine = labels.get(i) + ":";
                } else {
                    out.println(indent + labels.get(i) + ":");
                }
            }

            for (int i = 0; i < block.instrs.size(); i++) {
                Instr instr = block.instrs.get(i);
                String prefix = i == 0 && firstLine != null ? firstLine : "";
                out.println(indent + column(prefix) + instr);
            }

            if (showBlocks) {
                String edges = block.successors.isEmpty()
                        ? "(exit)"
                        : block.successors.stream()
                        .map(BasicBlock::toString)
                        .collect(Collectors.joining(", "));
                out.println(indent + "-> " + edges);
            }
        }

        out.println("        end " + controlFlowGrap.name);
    }

    private static String column(String prefix) {
        return prefix.length() < 7 ? String.format("%-8s", prefix) : prefix + " ";
    }
}
