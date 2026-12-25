package com.keresman.ir;

import java.util.OptionalLong;

/**
 * Something an instruction can read: a variable or a constant.
 */
public sealed interface Operand permits Var, IntConst, FloatConst, BoolConst {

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
