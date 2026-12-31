package com.keresman.cfg;

import com.keresman.ir.Instr;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * A basic block: straight-line code entered only at the top and left only
 * at the bottom. Jumps refer to the block's labels. Edges are derived data;
 * call {@link ControlFlowGraph#rebuild()} after changing blocks or instructions.
 */
public final class BasicBlock {

    public final int id;
    public final Set<String> labels = new LinkedHashSet<>();
    public final List<Instr> instrs = new ArrayList<>();
    public final List<BasicBlock> successors = new ArrayList<>();
    public final List<BasicBlock> predecessors = new ArrayList<>();

    /**
     * Creates an empty block.
     *
     * @param id block identifier
     */
    public BasicBlock(int id) {
        this.id = id;
    }

    /** 
     *
     * Returns whether the block contains no instructions. 
     *
     * */
    public boolean isEmpty() {
        return instrs.isEmpty();
    }

    /**
     * Returns the final instruction, or {@code null} for an empty block.
     *
     * @return final instruction or {@code null}
     */
    public Instr last() {
        return instrs.isEmpty() ? null : instrs.getLast();
    }

    @Override
    public String toString() {
        return "B" + id;
    }
}
