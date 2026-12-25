package com.keresman.ir;

public record Var(String name) implements Operand {

    @Override
    public String toString() {
        return name;
    }
}
