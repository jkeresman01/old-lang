package com.keresman.ir;

/**
 * Signed integer constant in the middle-end representation.
 *
 * @param value integer value
 */
public record IntConst(long value) implements Operand {

    @Override
    public String toString() {
        return Long.toString(value);
    }
}
