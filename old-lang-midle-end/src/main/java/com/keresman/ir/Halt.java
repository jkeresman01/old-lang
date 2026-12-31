package com.keresman.ir;

import java.util.Set;
import java.util.function.UnaryOperator;

/**
 * Halts execution with a fatal error code.
 *
 * @param kind fatal error kind
 * @param code error code operand
 */
public record Halt(String kind, Operand code) implements Instr {

    @Override
    public Set<Var> uses() {
        return Instr.varsOf(code);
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
        return new Halt(kind, f.apply(code));
    }

    @Override
    public String toString() {
        return "halt " + kind + " " + code;
    }
}
