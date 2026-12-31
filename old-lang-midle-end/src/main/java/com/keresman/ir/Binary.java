package com.keresman.ir;

import java.util.Set;
import java.util.function.UnaryOperator;

/**
 * Computes a binary arithmetic operation and stores its result.
 *
 * @param dest destination variable
 * @param left left operand
 * @param op arithmetic operator
 * @param right right operand
 */
public record Binary(Var dest, Operand left, ArithOp op, Operand right) implements Instr {

    @Override
    public Var def() {
        return dest;
    }

    @Override
    public Set<Var> uses() {
        return Instr.varsOf(left, right);
    }

    @Override
    public boolean hasSideEffects() {
        return op == ArithOp.DIV && !(right instanceof IntConst c && c.value() != 0);
    }

    @Override
    public Instr mapOperands(UnaryOperator<Operand> f) {
        return new Binary(dest, f.apply(left), op, f.apply(right));
    }

    @Override
    public String toString() {
        return dest + " = " + left + " " + op.symbol() + " " + right;
    }
}
