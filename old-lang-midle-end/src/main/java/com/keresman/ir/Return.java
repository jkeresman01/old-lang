package com.keresman.ir;

import java.util.Set;
import java.util.function.UnaryOperator;

/**
 * Returns from the current function.
 *
 * @param value return value, or {@code null} for a valueless return
 */
public record Return(Operand value) implements Instr {

    @Override
    public Set<Var> uses() {
        return Instr.varsOf(value);
    }

    @Override
    public boolean fallsThrough() {
        return false;
    }

    @Override
    public boolean hasSideEffects() {
        return true;
    }

    @Override
    public Instr mapOperands(UnaryOperator<Operand> f) {
        return new Return(value == null ? null : f.apply(value));
    }

    @Override
    public String toString() {
        return value == null ? "return" : "return " + value;
    }
}
