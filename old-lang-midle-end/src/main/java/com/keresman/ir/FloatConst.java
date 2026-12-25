package com.keresman.ir;

public record FloatConst(String text) implements Operand {

    @Override
    public String toString() {
        return text;
    }
}
