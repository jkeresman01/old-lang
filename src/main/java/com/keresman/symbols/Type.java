package com.keresman.symbols;

import com.keresman.types.Tag;
import com.keresman.types.Word;

import java.util.Objects;

//Class Type is a subclass of Word since basic type names such as int are simply reserved words 
public class Type extends Word {
    public static final Type
        INT = new Type(Tag.BASIC, "int", 4),
        FLOAT = new Type(Tag.BASIC, "float", 8),
        CHAR = new Type(Tag.BASIC, "char", 1),
        BOOL = new Type(Tag.BASIC, "bool", 1);

    public int width; //width is important for storage allocation

    public Type(int tag, String lexeme, int width) {
        super(tag, lexeme);
        this.width = width;
    }

    // Checks if the provided type is number, we need this cause, conversions are
    //allowed between different numeric types
    public static boolean isNumeric(Type type) {
        return type != Type.BOOL;
   }

    // When an arithmetic operator is applied to two numeric types, the result has the
    // "max" of two types, fucking "max" dogs barking all around
    public static Type max(Type t1, Type t2) {
        if (!isNumeric(t1) || !isNumeric(t2)) return null;
        else if (t1 == Type.FLOAT || t2 == Type.FLOAT) return Type.FLOAT;
        else if (t1 == Type.INT || t2 == Type.INT) return Type.INT;
        else return Type.CHAR;
    }

    @Override
    public String toString() {
        return getLexeme();
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        Type type = (Type) o;
        return width == type.width;
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(width);
    }
}
