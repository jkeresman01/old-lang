package com.keresman.parser;

import java.io.Serial;

/** The input is not valid three-address code. */
public final class IrFormatException extends RuntimeException {

    private final int line;
    private final int column;
    private final String description;
    private final String context;

    /**
     * Creates an input error with a line number but no token column.
     *
     * @param line one-based input line
     * @param message explanation of the malformed TAC
     */
    public IrFormatException(int line, String message) {
        this(line, 0, null, message);
    }

    /**
     * Creates an input error with an optional source excerpt.
     *
     * @param line one-based input line
     * @param column one-based column of the offending token, or 0 if unknown
     * @param sourceLine original source line, or {@code null} when unavailable
     * @param message explanation of the malformed TAC
     */
    public IrFormatException(int line, int column, String sourceLine, String message) {
        super(where(line, column) + ": " + message + context(sourceLine, column));
        this.line = line;
        this.column = column;
        this.description = message;
        this.context = context(sourceLine, column);
    }

    /** Returns the one-based input line containing the error. */
    public int line() {
        return line;
    }

    /** Returns the one-based error column, or zero when it is unknown. */
    public int column() {
        return column;
    }

    /**
     * Formats this error with the supplied file name.
     *
     * @param file input file name to include in the diagnostic
     * @return a file, line, and column diagnostic with a source excerpt if available
     */
    public String format(String file) {
        String position = column > 0 ? file + ":" + line + ":" + column : file + ":" + line;
        return position + ": error: " + description + context;
    }

    private static String where(int line, int column) {
        return column > 0 ? "line " + line + ", column " + column : "line " + line;
    }

    private static String context(String sourceLine, int column) {
        if (sourceLine == null || column <= 0) {
            return "";
        }
        StringBuilder caret = new StringBuilder();
        for (int i = 0; i < column - 1; i++) {
            caret.append(i < sourceLine.length() && sourceLine.charAt(i) == '\t' ? '\t' : ' ');
        }
        return "\n    " + sourceLine.stripTrailing() + "\n    " + caret + "^";
    }
}
