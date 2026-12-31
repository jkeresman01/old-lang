package com.keresman.ir;

import java.util.Set;

/**
 * Unconditional branch to a label.
 *
 * @param target destination label
 */
public record Jump(String target) implements Instr {

    @Override
    public Set<Var> uses() {
        return Set.of();
    }

    @Override
    public String jumpTarget() {
        return target;
    }

    @Override
    public boolean fallsThrough() {
        return false;
    }

    @Override
    public String toString() {
        return "goto " + target;
    }
}
