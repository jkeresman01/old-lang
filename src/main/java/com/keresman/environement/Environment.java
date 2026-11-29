package com.keresman.environement;

import java.util.HashMap;
import java.util.Map;
import com.keresman.types.Token;
import com.keresman.inter.expr.Id;

/**
 * A symbol table for one lexical scope, chained to the table of the scope
 * that encloses it.
 *
 * Each block in the source program gets its own Environment whose parent is
 * the environment of the enclosing block. Lookups start in the innermost
 * scope and walk outward, so an inner declaration shadows an outer one with
 * the same name.
 */
public final class Environment {

    private final Map<Token, Id> table;
    private final Environment prev;

    /**
     * Creates a new scope nested inside another one.
     *
     * @param env the enclosing scope, or null for the outermost scope
     */
    public Environment(Environment env) {
        this.table = new HashMap<>();
        this.prev = env;
    }

    /**
     * Declares a name in this scope. An existing entry for the same token is
     * replaced; entries in enclosing scopes are not affected.
     *
     * @param token the token naming the identifier
     * @param id the identifier node to associate with the token
     */
    public void put(Token token, Id id) {
        table.put(token, id);
    }

    /**
     * Finds the identifier declared for a token, searching this scope first
     * and then each enclosing scope in turn.
     *
     * @param token the token to look up
     * @return the innermost matching identifier, or null if the name is not
     *         declared in any visible scope
     */
    public Id get(Token token) {
        for (Environment env = this; env != null; env = env.prev) {
            if (env.table.containsKey(token)) {
                return env.table.get(token);
            }
        }

        return null;
    }
}
