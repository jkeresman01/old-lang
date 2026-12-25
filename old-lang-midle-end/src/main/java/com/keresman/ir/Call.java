package com.keresman.ir;

import java.util.Set;

public record Call(Var dest, String function, int argCount) implements Instr {

    @Override
    public Var def() {
        return dest;
    }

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
        return (dest == null ? "" : dest + " = ") + "call " + function + ", " + argCount;
    }
}
