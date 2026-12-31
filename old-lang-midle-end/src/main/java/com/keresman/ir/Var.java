package com.keresman.ir;

/**
 * Variable operand identified by its TAC name.
 *
 * @param name TAC variable name
 */
public record Var(String name) implements Operand {

    @Override
    public String toString() {
        return name;
    }
}
