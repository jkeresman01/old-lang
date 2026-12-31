package com.keresman.ir;

import java.util.OptionalLong;

/**
 * Something an instruction can read: a variable or a constant.
 */
public sealed interface Operand permits Var, IntConst, FloatConst, BoolConst {

    /**
     * Returns an integral representation when this operand is an integer or
     * boolean constant.
     *
     * @return constant value, with booleans represented as zero or one;
     *         otherwise an empty result
     */
    default OptionalLong asLong() {
        if (this instanceof IntConst c) {
            return OptionalLong.of(c.value());
        }
        if (this instanceof BoolConst c) {
            return OptionalLong.of(c.value() ? 1 : 0);
        }
        return OptionalLong.empty();
    }
}
