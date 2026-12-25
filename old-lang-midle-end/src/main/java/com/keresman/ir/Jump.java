package com.keresman.ir;

import java.util.Set;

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
