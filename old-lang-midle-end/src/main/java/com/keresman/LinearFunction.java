package com.keresman;

import java.util.List;

/**
 * A function as read from text: a flat instruction list with labels still
 * attached to instructions. {@code CfgBuilder} turns it into basic blocks.
 */
public record LinearFunction(String name, List<Line> code) {

    public record Line(List<String> labels, Instr instr) {
    }
}
