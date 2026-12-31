package com.keresman.functional;

/**
 * A supplier whose computation may throw a checked exception.
 *
 * @param <T> produced value type
 * @param <E> checked exception type
 */
@FunctionalInterface
public interface ThrowingSupplier<T, E extends Exception> {

    /**
     * Computes a value.
     *
     * @return supplied value
     * @throws E if the computation fails
     */
    T get() throws E;
}
