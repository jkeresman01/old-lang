package com.keresman.ir;

/** Boolean operand constant.
 *
 * @param value constant value
 */
public record BoolConst(boolean value) implements Operand {

    @Override
    public String toString() {
        return Boolean.toString(value);
    }
}
