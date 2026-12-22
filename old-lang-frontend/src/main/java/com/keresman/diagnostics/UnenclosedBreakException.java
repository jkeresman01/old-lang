package com.keresman.diagnostics;

/**
 * Error raised when {@code break} appears outside a loop.
 */
public final class UnenclosedBreakException extends SyntaxException {

    /**
     * Creates an unenclosed-break diagnostic.
     *
     * @param position location of the {@code break} statement
     */
    public UnenclosedBreakException(SourcePosition position) {
        super(position, "Unenclosed break");
    }
}
