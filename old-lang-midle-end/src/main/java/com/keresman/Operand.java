package com.keresman;

import java.util.OptionalLong;

/**
 * Something an instruction can read: a variable or a constant.
 */
public sealed interface Operand {

    record Var(String name) implements Operand {
        @Override
        public String toString() {
            return name;
        }
    }

    record IntConst(long value) implements Operand {
        @Override
        public String toString() {
            return Long.toString(value);
        }
    }

    /** Kept as text so it prints exactly as it was read; floats are never folded. */
    record FloatConst(String text) implements Operand {
        @Override
        public String toString() {
            return text;
        }
    }

    record BoolConst(boolean value) implements Operand {
        @Override
        public String toString() {
            return Boolean.toString(value);
        }
    }

    /** The integer value of a constant (booleans are 0 and 1), or empty for variables and floats. */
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
