package com.keresman.ir;

public record BoolConst(boolean value) implements Operand {

    @Override
    public String toString() {
        return Boolean.toString(value);
    }
}
