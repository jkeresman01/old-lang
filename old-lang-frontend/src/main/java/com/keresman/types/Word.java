package com.keresman.types;

import java.util.Objects;

/**
 * A token that carries a lexeme: reserved words, identifiers, and the
 * composite operators such as && or <=.
 *
 * The shared constants cover the fixed operators and literals. Reserved words
 * such as if and while are created by the lexer, and identifiers are interned
 * by it, so each name maps to a single Word object. Basic type names are
 * Words too, through the Type subclass.
 *
 * MINUS and TEMP are never read from source. They tag syntax tree nodes for
 * unary minus and compiler temporaries, and their lexemes are only what
 * those nodes print.
 *
 * Equality on tag and lexeme is what lets a Word be used as a symbol table
 * key.
 */
public class Word extends Token {

    public static final Word AND = new Word(Tag.AND, "&&");
    public static final Word OR = new Word(Tag.OR, "||");
    public static final Word EQ = new Word(Tag.EQ, "==");
    public static final Word NE = new Word(Tag.NE, "!=");
    public static final Word LE = new Word(Tag.LE, "<=");
    public static final Word GE = new Word(Tag.GE, ">=");
    public static final Word MINUS = new Word(Tag.MINUS, "minus");
    public static final Word TRUE = new Word(Tag.TRUE, "true");
    public static final Word FALSE = new Word(Tag.FALSE, "false");
    public static final Word TEMP = new Word(Tag.TEMP, "t");

    private final String lexeme;

    /**
     * Creates a word token.
     *
     * @param tag the kind of token, one of the constants in Tag
     * @param lexeme the text of the token as written in source
     */
    public Word(int tag, String lexeme) {
        super(tag);
        this.lexeme = lexeme;
    }

    /** Returns the exact text carried by this word token. */
    public String getLexeme() {
        return lexeme;
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        if (!super.equals(o)) return false;
        Word word = (Word) o;
        return Objects.equals(lexeme, word.lexeme);
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), lexeme);
    }

    /**
     * Returns the token as it appears in source and in emitted code.
     *
     * @return the lexeme, for example "&&" or "while"
     */
    @Override
    public String toString() {
        return lexeme;
    }
}