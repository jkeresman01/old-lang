package com.keresman.ir;

import java.util.Set;

/**
 * Calls a function with arguments previously emitted as {@link Param}
 * instructions.
 *
 * @param dest result variable, or {@code null} for a valueless call
 * @param function callee name
 * @param argCount number of arguments
 */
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
