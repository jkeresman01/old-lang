package com.keresman.ir;

import java.util.Set;
import java.util.function.UnaryOperator;

/**
 * Loads one array element into a variable.
 *
 * @param dest destination variable
 * @param array array variable
 * @param index element index operand
 */
public record Load(Var dest, Var array, Operand index) implements Instr {

    @Override
    public Var def() {
        return dest;
    }

    @Override
    public Set<Var> uses() {
        return Instr.varsOf(array, index);
    }

    @Override
    public Instr mapOperands(UnaryOperator<Operand> f) {
        return new Load(dest, array, f.apply(index));
    }

    @Override
    public String toString() {
        return dest + " = " + array + " [ " + index + " ]";
    }
}
