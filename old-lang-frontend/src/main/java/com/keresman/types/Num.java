package com.keresman.types;

/**
 * A token for an integer literal, such as 42.
 *
 * The lexer returns a Num when it reads a sequence of digits that is not
 * followed by a decimal point. The parser wraps it in a Constant of type int.
 */
public class Num extends Token {

    private final int value;

    /**
     * Creates an integer token.
     *
     * @param value the numeric value of the literal
     */
    public Num(int value) {
        super(Tag.NUM);
        this.value = value;
    }

    /** Returns the integer value of this token. */
    public int getValue() {
        return value;
    }

    /**
     * Returns the literal as it appears in emitted code.
     *
     * @return the decimal text of the value, for example "42"
     */
    @Override
    public String toString() {
        return Integer.toString(value);
    }
}