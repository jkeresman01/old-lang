package com.keresman.diagnostics;

/**
 * Error raised when source does not conform to the language grammar.
 */
public sealed class SyntaxException extends CompileException
        permits UndeclaredSymbolException, UnenclosedBreakException {

    /**
     * Creates a syntax error at the supplied source position.
     *
     * @param position location where parsing failed
     * @param message description of the syntax error
     */
    public SyntaxException(SourcePosition position, String message) {
        super(position, message);
    }
}
