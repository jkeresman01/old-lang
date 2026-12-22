package com.keresman.diagnostics;

/**
 * Error raised when the lexer cannot recognize valid source text.
 */
public final class LexicalException extends CompileException {

    /**
     * Creates a lexical error at the supplied source position.
     *
     * @param position location where lexing failed
     * @param message description of the lexical error
     */
    public LexicalException(SourcePosition position, String message) {
        super(position, message);
    }

    /**
     * Creates a lexical error with an underlying cause.
     *
     * @param position location where lexing failed
     * @param message description of the lexical error
     * @param cause underlying exception
     */
    public LexicalException(SourcePosition position, String message, Throwable cause) {
        super(position, message, cause);
    }
}
