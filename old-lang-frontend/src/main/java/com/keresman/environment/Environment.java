package com.keresman.environment;

import java.util.HashMap;
import java.util.Map;
import com.keresman.types.Token;
import com.keresman.inter.expr.Id;

/**
 * Symbol table for a lexical scope.
 *
 * Each instance is linked to its enclosing scope. Lookups search the current
 * scope first and continue outward until a declaration is found.
 */
public final class Environment {

    private final Map<Token, Id> table = new HashMap<>();
    private final Environment previous;

    /**
     * Creates a scope nested inside {@code previous}.
     *
     * @param previous the enclosing scope, or {@code null} for the global scope
     */
    public Environment(Environment previous) {
        this.previous = previous;
    }

    /**
     * Adds or replaces a declaration in this scope.
     *
     * @param token source token for the declared name
     * @param id    identifier node associated with the declaration
     */
    public void put(Token token, Id id) {
        table.put(token, id);
    }

    /**
     * Finds the innermost declaration visible from this scope.
     *
     * @param token source token for the name to resolve
     * @return matching identifier, or {@code null} if the name is undeclared
     */
    public Id get(Token token) {
        for (Environment environment = this; environment != null; environment = environment.previous) {
            Id id = environment.table.get(token);
            if (id != null) {
                return id;
            }
        }
        return null;
    }
}
