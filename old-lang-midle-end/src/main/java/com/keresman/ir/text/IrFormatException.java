package com.keresman.ir.text;

public final class IrFormatException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public IrFormatException(int line, String message) {
        super("line %d: %s".formatted(line, message));
    }
}
