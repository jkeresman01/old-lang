package com.keresman.diagnostics;

/**
 * Error raised when a name is used outside of a declaration scope.
 */
public final class UndeclaredSymbolException extends SyntaxException {

    /**
     * Creates an undeclared-symbol diagnostic.
     *
     * @param position location where the symbol was used
     * @param name undeclared identifier
     */
    public UndeclaredSymbolException(SourcePosition position, String name) {
        super(position, "%s is undeclared".formatted(name));
    }
}
