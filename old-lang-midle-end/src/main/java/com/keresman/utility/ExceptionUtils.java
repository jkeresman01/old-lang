package com.keresman.utility;

import com.keresman.functional.ThrowingSupplier;

public final class ExceptionUtils {

    private ExceptionUtils() {
        // Suppresses default constructor, ensuring non-instantiability.
    }

    public static <T, E extends Exception> T callUnchecked(
            ThrowingSupplier<T, E> supplier, String message) {
        try {
            return supplier.get();
        } catch (Exception e) {
            throw new RuntimeException(message, e);
        }
    }
}


