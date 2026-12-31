package com.keresman.types;

/**
 * The base class of all lexical tokens.
 *
 * A token is identified by its tag. For single-character tokens such as '+'
 * or '{', the tag is the character code itself. Subclasses add a payload:
 * Num and Real carry a numeric value, and Word carries a lexeme.
 */
public class Token {

    private final int tag;

    public Token(int tag) {
        this.tag = tag;
    }

    /** Returns this token's kind tag. */
    public int getTag() {
        return tag;
    }

    protected boolean canEqual(Object other) {
        return other instanceof Token;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof Token token) || !token.canEqual(this)) {
            return false;
        }
        return tag == token.tag;
    }

    @Override
    public int hashCode() {
        return Integer.hashCode(tag);
    }

    /**
     * Returns the token as it appears in source and in emitted code. The base
     * implementation is only meaningful for single-character tokens.
     *
     * @return the character whose code is the tag, or the tag number for tags
     *         above the character range, such as EOF
     */
    @Override
    public String toString() {
        return tag >= 0 && tag < Character.MAX_VALUE
                ? String.valueOf((char) tag)
                : String.valueOf(tag);
    }
}