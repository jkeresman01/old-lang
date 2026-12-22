package com.keresman.diagnostics;

/**
 * Error raised when expressions or assignments have incompatible types.
 */
public final class TypeException extends CompileException {

    /**
     * Creates a type error at the supplied source position.
     *
     * @param position location where type checking failed
     * @param message description of the type error
     */
    public TypeException(SourcePosition position, String message) {
        super(position, message);
    }
}
