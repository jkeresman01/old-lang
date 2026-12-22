package com.keresman.types;

import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * The base class of all lexical tokens.
 *
 * A token is identified by its tag. For single-character tokens such as '+'
 * or '{', the tag is the character code itself. Subclasses add a payload:
 * Num and Real carry a numeric value, and Word carries a lexeme.
 */
@EqualsAndHashCode
@RequiredArgsConstructor
public class Token {

    @Getter
    private final int tag;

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