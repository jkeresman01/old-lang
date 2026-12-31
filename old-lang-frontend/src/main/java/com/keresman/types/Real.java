
package com.keresman.types;

/**
 * A token for a floating-point literal, such as 3.14.
 *
 * The lexer returns a Real when it reads digits followed by a decimal point
 * and more digits. The parser wraps it in a Constant of type float. It is the
 * floating-point counterpart of Num.
 */
public class Real extends Token {

    private final float value;

    /**
     * Creates a floating-point token.
     *
     * @param value the numeric value of the literal
     */
    public Real(float value) {
        super(Tag.REAL);
        this.value = value;
    }

    /** Returns the floating-point value of this token. */
    public float getValue() {
        return value;
    }

    /**
     * Returns the literal as it appears in emitted code.
     *
     * @return the decimal text of the value, for example "3.14"
     */
    @Override
    public String toString() {
        return Float.toString(value);
    }
}