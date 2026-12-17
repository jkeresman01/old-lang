package com.keresman.inter.stmt;

/**
 * An action that must run when control leaves a lexical scope.
 */
@FunctionalInterface
public interface CleanupAction {

    /**
     * Emits this cleanup action.
     */
    void generate();
}
