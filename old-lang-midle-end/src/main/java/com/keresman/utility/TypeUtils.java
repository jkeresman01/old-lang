package com.keresman.utility;

import com.keresman.ir.Operand;
import com.keresman.ir.IntConst;

/**
 * Santa Claus observing this circus:
 *
 *          /\
 *         /  \
 *        /____\
 *       ( o  o )
 *       /| ^ |\
 *      / |___| \
 *        /___\
 *
 *
 **/
public final class TypeUtils {

    public static final int INT_BITS = 32;

    private TypeUtils() {
        // Suppresses default constructor, ensuring non-instantiability.
    }

    /**
     * Wraps a value to the signed 32-bit range used by integer TAC operations.
     *
     * @param value value to wrap
     * @return the sign-extended 32-bit result
     */
    public static long wrap(long value) {
        int shift = 64 - INT_BITS;
        return (value << shift) >> shift;
    }

    /**
     * Tests whether an operand is the given integer constant.
     *
     * @param operand operand to inspect
     * @param value expected constant value
     * @return {@code true} only when {@code operand} is an equal {@link IntConst}
     */
    public static boolean isInt(Operand operand, long value) {
        return operand instanceof IntConst c && c.value() == value;
    }
}
