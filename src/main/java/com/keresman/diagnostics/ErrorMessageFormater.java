package com.keresman.diagnostics;

public final class ErrorMessageFormater {

    private ErrorMessageFormater() {
        // Suppresses default constructor, ensuring non-instantiability.
    }

    public static String format(SourcePosition position, String message) {
        return "line %d, column %d: %s"
                .formatted(position.line(), position.column(), message);
    }

}
