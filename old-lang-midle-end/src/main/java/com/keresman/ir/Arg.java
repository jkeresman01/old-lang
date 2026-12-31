package com.keresman.ir;

import java.util.Set;

/**
 * Copies a function argument into a local variable.
 *
 * @param dest receiving variable
 * @param index zero-based argument index
 */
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
