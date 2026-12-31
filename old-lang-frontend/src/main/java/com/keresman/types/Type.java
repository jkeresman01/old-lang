package com.keresman.types;

import java.util.Optional;

/**
 * A data type of the source language, such as int or float.
 *
 * Type extends Word because basic type names are reserved words, so the lexer
 * can return them as ordinary word tokens. Besides its lexeme, a type carries
 * a width in bytes, which is used for storage allocation. Array types are
 * expected to subclass this and compute their width from the element type.
 */
public class Type extends Word {
    public static final Type INT = new Type(Tag.BASIC, "int", 4);
    public static final Type FLOAT = new Type(Tag.BASIC, "float", 8);
    public static final Type CHAR = new Type(Tag.BASIC, "char", 1);
    public static final Type BOOL = new Type(Tag.BASIC, "bool", 1);

    private final int width;

    /**
     * Creates a type.
     *
     * @param tag the token tag, Tag.BASIC for built-in types
     * @param lexeme the type name as written in source, for example "int"
     * @param width the storage size in bytes
     */
    public Type(int tag, String lexeme, int width) {
        super(tag, lexeme);
        this.width = width;
    }

    /** Returns the storage width of this type in bytes. */
    public int getWidth() {
        return width;
    }

    @Override
    protected boolean canEqual(Object other) {
        return other instanceof Type;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof Type type) || !type.canEqual(this)) {
            return false;
        }
        return super.equals(other) && width == type.width;
    }

    @Override
    public int hashCode() {
        return 31 * super.hashCode() + Integer.hashCode(width);
    }

    /**
     * Returns the type name as written in source.
     *
     * @return the lexeme, for example "int"
     */
    @Override
    public String toString() {
        return getLexeme();
    }
}