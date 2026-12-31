package com.keresman.ir;

import java.util.Set;
import java.util.function.UnaryOperator;

/**
 * Assigns an operand to a variable.
 *
 * @param dest receiving variable
 * @param src copied operand
 */
public record Copy(Var dest, Operand src) implements Instr {

    @Override
    public Var def() {
        return dest;
    }

    @Override
    public Set<Var> uses() {
        return Instr.varsOf(src);
    }

    @Override
    public Instr mapOperands(UnaryOperator<Operand> f) {
        return new Copy(dest, f.apply(src));
    }

    @Override
    public String toString() {
        return dest + " = " + src;
    }
}
