package com.keresman.inter;

import com.keresman.lexer.Lexer;

public class Node {

    private final int lexline = Lexer.line;
    private static int labels = 0;

    public void error(String error) {
        throw new RuntimeException("Error near line %d: %s".formatted(lexline, error));
    }

    public int newLabel() {
        return ++labels;
    }

    public void emitLabel(int i) {
        System.out.print("L" + i + ":");
    }

    public void emit(String s) {
        System.out.println("\t" + s);
    }
}
