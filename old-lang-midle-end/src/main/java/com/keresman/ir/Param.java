package com.keresman.ir;

import java.util.Set;
import java.util.function.UnaryOperator;

/**
 * Supplies one argument value to the following call.
 *
 * @param value argument operand
 */
public record Param(Operand value) implements Instr {

    @Override
    public Set<Var> uses() {
        return Instr.varsOf(value);
    }

    @Override
    public boolean hasSideEffects() {
        return true;
    }

    @Override
    public Instr mapOperands(UnaryOperator<Operand> f) {
        return new Param(f.apply(value));
    }

    @Override
    public String toString() {
        return "param " + value;
    }
}
