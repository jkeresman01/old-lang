package com.keresman.symbols;

import com.keresman.lexer.Tag;
import com.keresman.lexer.Word;

public class Type extends Word {
    public static final Type
        INT = new Type(Tag.BASIC, "int", 4),
        FLOAT = new Type(Tag.BASIC, "float", 8),
        CHAR = new Type(Tag.BASIC, "char", 1),
        BOOL = new Type(Tag.BASIC, "int", 1);

    public int width = 0;

    public Type(int tag, String lexeme, int width) {
        super(tag, lexeme);
        this.width = width;
    }
}
