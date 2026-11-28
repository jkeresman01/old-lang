package com.keresman.symbols;

import com.keresman.lexer.Tag;
import com.keresman.lexer.Word;
import java.util.Optional;

//Class Type is a subclass of Word since basic type names such as int are simply reserved words 
public class Type extends Word {
    public static final Type
        INT = new Type(Tag.BASIC, "int", 4),
        FLOAT = new Type(Tag.BASIC, "float", 8),
        CHAR = new Type(Tag.BASIC, "char", 1),
        BOOL = new Type(Tag.BASIC, "int", 1);

    public int width = 0; //width is important for storage allocation

    public Type(int tag, String lexeme, int width) {
        super(tag, lexeme);
        this.width = width;
    }


    // Checks if the provided type is number, we need this cause, conversions are
    //allowed between different numeric types
    public static boolean isNumeric(Type type) {
        return type == Type.CHAR || 
               type == Type.FLOAT || 
               type == Type.INT;
    }

    // When an arithemtic operator is applied to two numberic types, the result has the
    // "max" of two types
    public static Optional<Type> max(Type t1, Type t2) {
        if (!isNumeric(t1) || !isNumeric(t2)) {
            return Optional.empty();
        } else if (t1 == Type.FLOAT || t2 == Type.FLOAT) {
            return Optional.of(Type.FLOAT);
        } else if (t1 == Type.INT || t2 == Type.INT) {
            return Optional.of(Type.INT);
        } else return Optional.of(Type.CHAR);
    }
}
