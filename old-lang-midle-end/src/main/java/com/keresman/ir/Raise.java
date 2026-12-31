package com.keresman.ir;

import java.util.Set;
import java.util.function.UnaryOperator;

/**
 * Raises a recoverable warning with a code operand.
 *
 * @param kind warning kind
 * @param code warning code
 */
public record Raise(String kind, Operand code) implements Instr {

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
        return new Raise(kind, f.apply(code));
    }

    @Override
    public String toString() {
        return "raise " + kind + " " + code;
    }
}
