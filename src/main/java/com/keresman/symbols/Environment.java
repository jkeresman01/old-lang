package com.keresman.symbols;

import java.util.HashMap;
import java.util.Map;
import com.keresman.types.Token;
import com.keresman.inter.expr.Id;

public class Environment{

    private final Map<Token, Id> table;
    private final Environment prev;

    public Environment(Environment env) {
        this.table = new HashMap<>();
        this.prev = env;
    }

    public void put(Token t, Id id) {
        table.put(t, id);
    }

    public Id get(Token t) {
        for(Environment env = this; env != null; env = env.prev) {
            if (env.table.containsKey(t)) {
                return env.table.get(t);
            }
        }

        return null;
    }
}
