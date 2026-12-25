package com.keresman.ir;

public record IntConst(long value) implements Operand {

    @Override
    public String toString() {
        return Long.toString(value);
    }
}
