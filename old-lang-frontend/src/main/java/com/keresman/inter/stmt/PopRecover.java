package com.keresman.inter.stmt;

import com.keresman.inter.Node;

/**
 * Removes the current recover handler from the runtime handler stack.
 */
public final class PopRecover extends Node implements CleanupAction {

    /** Emits the instruction that removes the current handler. */
    @Override
    public void generate() {
        emit("pop_recover");
    }
}
