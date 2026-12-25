package com.keresman.ir;

import java.util.Set;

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
