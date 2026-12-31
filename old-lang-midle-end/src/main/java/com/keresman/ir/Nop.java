package com.keresman.ir;

import java.util.Set;

/** No-operation instruction, typically removed during cleanup. */
public record Nop() implements Instr {

    @Override
    public Set<Var> uses() {
        return Set.of();
    }

    @Override
    public String toString() {
        return "nop";
    }
}
