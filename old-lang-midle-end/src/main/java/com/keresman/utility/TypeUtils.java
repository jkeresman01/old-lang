package com.keresman.utility;

import com.keresman.ir.Operand;
import com.keresman.ir.IntConst;

public final class TypeUtils {

    public static final int INT_BITS = 32;

    private TypeUtils() {
        // Suppresses default constructor, ensuring non-instantiability.
    }
    public static long wrap(long value) {
        int shift = 64 - INT_BITS;
        return (value << shift) >> shift;
    }

    public static boolean isInt(Operand operand, long value) {
        return operand instanceof IntConst c && c.value() == value;
    }
}
