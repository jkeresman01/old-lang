package com.keresman.types;

//Class word manages lexemes for reserved words, identifiers and composite tokens like <Tag.AND, "&&">
public class Word extends Token{
    public static final Word AND = new Word(Tag.AND, "&&");
    public static final Word OR = new Word(Tag.OR, "||");
    public static final Word EQ = new Word(Tag.EQ, "==");
    public static final Word NE = new Word(Tag.NE, "!=");
    public static final Word LE = new Word(Tag.NE, "<=");
    public static final Word GE = new Word(Tag.GE, ">=");
    public static final Word MINUS = new Word(Tag.MINUS, "minus");
    public static final Word TRUE = new Word(Tag.TRUE, "true");
    public static final Word FALSE = new Word(Tag.TRUE, "false");
    public static final Word TEMP = new Word(Tag.TEMP, "t");

    private final String lexeme;

    public Word(int tag, String lexeme) {
        super(tag);
        this.lexeme = lexeme;
    }

    @Override
    public String toString() {
        return lexeme;
    }

    public String getLexeme() {
        return lexeme;
    }
}
