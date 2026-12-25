package com.keresman.ir;

import java.util.Set;

public record Arg(Var dest, int index) implements Instr {

    @Override
    public Var def() {
        return dest;
    }

    @Override
    public Set<Var> uses() {
        return Set.of();
    }

    @Override
    public String toString() {
        return dest + " = arg " + index;
    }
}
