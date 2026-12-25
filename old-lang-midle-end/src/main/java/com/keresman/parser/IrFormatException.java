package com.keresman.parser;

import java.io.Serial;

/** The input is not valid three-address code. */
public final class IrFormatException extends RuntimeException {

    private final int line;
    private final int column;
    private final String description;
    private final String context;

    public IrFormatException(int line, String message) {
        this(line, 0, null, message);
    }

    /**
     * @param column 1-based column of the offending token, or 0 if unknown
     * @param sourceLine the lexeme of the line, or null
     */
    public IrFormatException(int line, int column, String sourceLine, String message) {
        super(where(line, column) + ": " + message + context(sourceLine, column));
        this.line = line;
        this.column = column;
        this.description = message;
        this.context = context(sourceLine, column);
    }

    public int line() {
        return line;
    }

    public int column() {
        return column;
    }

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
