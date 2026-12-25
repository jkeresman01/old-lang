package com.keresman.parser;

import com.keresman.ir.Instr;

import java.util.List;

/**
 * A function as read from TAC: a flat instruction list with labels still
 * attached to instructions. {@code CfgBuilder} turns it into basic blocks.
 */
public record LinearFunction(String name, List<Line> code) {

    public record Line(List<String> labels, Instr instr) {
    }
}
