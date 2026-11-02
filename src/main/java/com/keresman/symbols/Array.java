package com.keresman.symbols;

import com.keresman.lexer.Tag;

public class Array extends Type {
    public Type of;
    public int size = 1;


    public Array(int size, Type type) {
        super(Tag.INDEX, "[]", size * type.width);
        this.of = type;
        this.size = size;
    }

    @Override
    public String toString() {
        return "[" + size + "]" + of.toString();
    }


}
