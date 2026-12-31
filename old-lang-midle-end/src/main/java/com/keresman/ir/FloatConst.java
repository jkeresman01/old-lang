package com.keresman.ir;

/**
 * Floating-point constant retaining its original TAC spelling.
 *
 * @param text original numeric text
 */
public record FloatConst(String text) implements Operand {

    @Override
    public String toString() {
        return text;
    }
}
