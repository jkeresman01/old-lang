package com.keresman.ir.text;

import com.keresman.BasicBlock;
import com.keresman.Instr;
import com.keresman.IrFunction;

import java.io.PrintStream;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public final class IrPrinter {

    private IrPrinter() {
    }

    public static void print(IrFunction function, boolean showBlocks, PrintStream out) {
        function.relink();
        out.println("        function " + function.name + ":");

        for (BasicBlock basicBlock : function.basicBlocks) {
            String indent = "";
            if (showBlocks) {
                out.println("B" + basicBlock.id + ":");
                indent = "    ";
            }

            List<String> labels = new ArrayList<>(basicBlock.labels);
            String firstLine = null;
            for (int i = 0; i < labels.size(); i++) {
                boolean last = i == labels.size() - 1;
                if (last && !basicBlock.instrs.isEmpty()) {
                    firstLine = labels.get(i) + ":";
                } else {
                    out.println(indent + labels.get(i) + ":");
                }
            }

            for (int i = 0; i < basicBlock.instrs.size(); i++) {
                Instr instr = basicBlock.instrs.get(i);
                String prefix = i == 0 && firstLine != null ? firstLine : "";
                out.println(indent + column(prefix) + instr);
            }

            if (showBlocks) {
                String edges = basicBlock.successors.isEmpty()
                        ? "(exit)"
                        : basicBlock.successors.stream().map(BasicBlock::toString).collect(Collectors.joining(", "));
                out.println(indent + "-> " + edges);
            }
        }

        out.println("        end " + function.name);
    }

    private static String column(String prefix) {
        return prefix.length() < 7 ? String.format("%-8s", prefix) : prefix + " ";
    }
}
