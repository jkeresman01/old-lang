package com.keresman.ir;

import java.util.Set;

/** Removes the most recently installed recover handler. */
public record PopRecover() implements Instr {

    @Override
    public Set<Var> uses() {
        return Set.of();
    }

    @Override
    public boolean hasSideEffects() {
        return true;
    }

    @Override
    public String toString() {
        return "pop_recover";
    }
}
