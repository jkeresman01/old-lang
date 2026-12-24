package com.keresman;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * A basic block: straight-line code entered only at the top and left only
 * at the bottom. Jumps refer to the block's labels. Edges are derived data;
 * call {@link IrFunction#relink()} after changing blocks or instructions.
 */
public final class BasicBlock {

    /** Stable number used when printing; it is not renumbered after passes. */
    public final int id;
    public final Set<String> labels = new LinkedHashSet<>();
    public final List<Instr> instrs = new ArrayList<>();
    public final List<BasicBlock> successors = new ArrayList<>();
    public final List<BasicBlock> predecessors = new ArrayList<>();

    public BasicBlock(int id) {
        this.id = id;
    }

    public boolean isEmpty() {
        return instrs.isEmpty();
    }

    public Instr last() {
        return instrs.isEmpty() ? null : instrs.getLast();
    }

    @Override
    public String toString() {
        return "B" + id;
    }
}
