package com.keresman.types;

import java.util.Optional;
import lombok.EqualsAndHashCode;
import lombok.Getter;

/**
 * A data type of the source language, such as int or float.
 *
 * Type extends Word because basic type names are reserved words, so the lexer
 * can return them as ordinary word tokens. Besides its lexeme, a type carries
 * a width in bytes, which is used for storage allocation. Array types are
 * expected to subclass this and compute their width from the element type.
 */
@Getter
@EqualsAndHashCode(callSuper = true)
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

    /**
     * Tells whether values of a type take part in arithmetic. Conversions are
     * allowed between numeric types, so this is the gate for mixed-type
     * expressions. Everything except bool counts as numeric.
     *
     * @param type the type to test
     * @return true if the type is not bool
     */
    public static boolean isNumeric(Type type) {
        return type == Type.CHAR || type == Type.INT || type == Type.FLOAT;
    }

    /**
     * Computes the result type of an arithmetic operator applied to two
     * operands, following the widening order char, int, float.
     *
     * @param left the type of the left operand
     * @param right the type of the right operand
     * @return the wider of the two types, or an empty Optional if either
     *         operand is not numeric
     */
    public static Optional<Type> max(Type left, Type right) {
        if (!isNumeric(left) || !isNumeric(right)) return Optional.empty();
        else if (left == Type.FLOAT || right == Type.FLOAT) return Optional.of(Type.FLOAT);
        else if (left == Type.INT || right == Type.INT) return Optional.of(Type.INT);
        else return Optional.of(Type.CHAR);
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