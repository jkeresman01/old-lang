package com.keresman.ir;

import java.util.Set;
import java.util.function.UnaryOperator;

public record CondJump(Operand left, RelOp op, Operand right, String target) implements Instr {

    @Override
    public Set<Var> uses() {
        return Instr.varsOf(left, right);
    }

    @Override
    public String jumpTarget() {
        return target;
    }

    @Override
    public Instr mapOperands(UnaryOperator<Operand> f) {
        return new CondJump(f.apply(left), op, f.apply(right), target);
    }

    @Override
    public String toString() {
        return "if " + left + " " + op.getSymbol() + " " + right + " goto " + target;
    }
}
