package com.keresman.diagnostics;

/**
 * Base type for errors found while lexing, parsing, or type-checking source.
 */
public abstract sealed class CompileException extends RuntimeException
        permits LexicalException, SyntaxException, TypeException {

    private final SourcePosition position;

    /**
     * Creates a diagnostic at a source position.
     *
     * @param position location where the error occurred
     * @param message description of the error
     */
    protected CompileException(SourcePosition position, String message) {
        super(format(position, message));
        this.position = position;
    }

    /**
     * Creates a diagnostic with an underlying cause.
     *
     * @param position location where the error occurred
     * @param message description of the error
     * @param cause underlying exception
     */
    protected CompileException(SourcePosition position, String message, Throwable cause) {
        super(format(position, message), cause);
        this.position = position;
    }

    /**
     * Returns the source location associated with this diagnostic.
     *
     * @return source position
     */
    public SourcePosition getPosition() {
        return position;
    }

    private static String format(SourcePosition position, String message) {
        return "line %d, column %d: %s"
                .formatted(position.line(), position.column(), message);
    }
}
