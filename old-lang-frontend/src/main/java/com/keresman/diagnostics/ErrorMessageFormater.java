package com.keresman.diagnostics;

/**
 * Formats compiler diagnostics with their source line and column.
 */
public final class ErrorMessageFormater {

    private ErrorMessageFormater() {
        // Suppresses default constructor, ensuring non-instantiability.
    }

    /**
     * Adds the source location to a diagnostic message.
     *
     * @param position location associated with the diagnostic
     * @param message diagnostic text
     * @return formatted text in {@code line N, column N: message} form
     */
    public static String format(SourcePosition position, String message) {
        return "line %d, column %d: %s"
                .formatted(position.line(), position.column(), message);
    }

}
