package com.keresman.utility;

import com.keresman.functional.ThrowingSupplier;

public final class ExceptionUtils {

    private ExceptionUtils() {
        // Suppresses default constructor, ensuring non-instantiability.
    }

    /**
     * Runs a supplier and wraps any thrown exception in a runtime exception.
     *
     * @param supplier computation to run
     * @param message context for a failure
     * @param <T> supplied value type
     * @param <E> checked exception type
     * @return the supplied value
     * @throws RuntimeException if the supplier throws
     */
    public static <T, E extends Exception> T callUnchecked(
            ThrowingSupplier<T, E> supplier, String message) {
        try {
            return supplier.get();
        } catch (Exception e) {
            throw new RuntimeException(message, e);
        }
    }
}


