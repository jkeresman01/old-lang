package com.keresman.parser;

import com.keresman.types.Array;
import com.keresman.types.Type;

/**
 * Type compatibility checks shared by calls and return statements.
 */
final class TypeUtils {

    private TypeUtils() {
    }

    /** Whether a value of type {@code value} may be stored in a {@code target}. */
    static boolean isAssignable(Type target, Type value) {
        if (target.equals(value)) {
            return true;
        }
        if (target instanceof Array || value instanceof Array) {
            return false;
        }
        return Type.max(target, value).filter(target::equals).isPresent();
    }
}