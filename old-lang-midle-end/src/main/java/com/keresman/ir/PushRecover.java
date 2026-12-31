package com.keresman.ir;

import java.util.Set;

/**
 * Installs a recover handler at the given label.
 *
 * @param handler destination label used when a recoverable warning is raised
 */
public record PushRecover(String handler) implements Instr {

    @Override
    public Set<Var> uses() {
        return Set.of();
    }

    @Override
    public String jumpTarget() {
        return handler;
    }

    @Override
    public boolean hasSideEffects() {
        return true;
    }

    @Override
    public String toString() {
        return "push_recover " + handler;
    }
}
