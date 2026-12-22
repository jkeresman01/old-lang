package com.keresman.diagnostics;

/**
 * One-based line and column location in compiler input.
 *
 * @param line source line, starting at 1
 * @param column source column, starting at 1
 */
public record SourcePosition(int line, int column) {

    public SourcePosition {
        if (line < 1) {
            throw new IllegalArgumentException("line must be at least 1");
        }
        if (column < 1) {
            throw new IllegalArgumentException("column must be at least 1");
        }
    }
}
