package com.keresman.parser;

import com.keresman.ir.Instr;

import java.util.List;

/**
 * A function as read from TAC: a flat instruction list with labels still
 * attached to instructions. {@link com.keresman.cfg.ControlFlowGraphBuilder}
 * turns it into basic blocks.
 *
 * @param name function name
 * @param code instructions in source order, with their leading labels
 */
public record LinearFunction(String name, List<Line> code) {

    /**
     * One instruction and the labels attached to its source line.
     *
     * @param labels labels that precede the instruction
     * @param instr instruction represented by this line
     */
    public record Line(List<String> labels, Instr instr) {
    }
}
