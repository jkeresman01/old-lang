package com.keresman.types;

public class Token {
    private final int tag;

    public Token(int tag) {
        this.tag = tag;
    }

    @Override
    public String toString() {
        return "" + (char)tag;
    }

    public int getTag() {
        return tag;
    }
}
