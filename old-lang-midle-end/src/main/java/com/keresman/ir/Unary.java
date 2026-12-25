package com.keresman.ir;

import java.util.Set;
import java.util.function.UnaryOperator;

public record Unary(Var dest, UnOp op, Operand src) implements Instr {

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
        return new Unary(dest, op, f.apply(src));
    }

    @Override
    public String toString() {
        return dest + " = " + op.symbol() + " " + src;
    }
}
