package com.keresman.types;

import java.util.Optional;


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

    private TypeUtils() {
        // Suppresses default constructor, ensuring non-instantiability.
    }

    /**
     * Tests whether a value of one type may be assigned to a target type.
     *
     * @param targetType type required by the destination
     * @param valueType type of the assigned expression
     * @return {@code true} when the assignment is valid
     */
    public static boolean isAssignable(Type targetType, Type valueType) {
        if (targetType.equals(valueType)) {
            return true;
        }

        if (targetType instanceof Array || valueType instanceof Array) {
            return false;
        }

        return max(targetType, valueType)
                .filter(targetType::equals)
                .isPresent();
    }


    /**
     * Tells whether values of a type take part in arithmetic. Conversions are
     * allowed between numeric types, so this is the gate for mixed-type
     * expressions. Everything except bool counts as numeric.
     *
     * @param type the type to test
     * @return {@code true} for {@code char}, {@code int}, and {@code float}
     */
    public static boolean isNumeric(Type type) {
        return type == Type.CHAR || type == Type.INT || type == Type.FLOAT;
    }


    /**
     * Returns whether the type supports integral operations.
     *
     * @param type type to test
     * @return {@code true} for {@code char} or {@code int}
     */
    public static boolean isIntegral(Type type) {
        return type == Type.INT || type == Type.CHAR;
    }

    /**
     * Computes the result type of an arithmetic operator applied to two
     * operands, following the widening order char, int, float.
     *
     * @param left the type of the left operand
     * @param right the type of the right operand
     * @return the wider of the two types, or an empty Optional if either
     *         operand is not numeric
     */
    public static Optional<Type> max(Type left, Type right) {
        if (!isNumeric(left) || !isNumeric(right)) return Optional.empty();
        else if (left == Type.FLOAT || right == Type.FLOAT) return Optional.of(Type.FLOAT);
        else if (left == Type.INT || right == Type.INT) return Optional.of(Type.INT);
        else return Optional.of(Type.CHAR);
    }
}
