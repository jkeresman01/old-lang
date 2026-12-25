package com.keresman.ir;

import java.util.Set;
import java.util.function.UnaryOperator;

public record Store(Var array, Operand index, Operand value) implements Instr {

    @Override
    public Set<Var> uses() {
        return Instr.varsOf(array, index, value);
    }

    @Override
    public boolean hasSideEffects() {
        return true;
    }

    @Override
    public Instr mapOperands(UnaryOperator<Operand> f) {
        return new Store(array, f.apply(index), f.apply(value));
    }

    @Override
    public String toString() {
        return array + " [ " + index + " ] = " + value;
    }
}
