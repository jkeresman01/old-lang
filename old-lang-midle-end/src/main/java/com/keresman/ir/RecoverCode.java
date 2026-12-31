package com.keresman.ir;

import java.util.Set;

/**
 * Copies the active recover code into a local variable.
 *
 * @param dest receiving variable
 */
public record RecoverCode(Var dest) implements Instr {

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
        return dest + " = recover_code";
    }
}
