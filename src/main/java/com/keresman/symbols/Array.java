package com.keresman.symbols;

import com.keresman.types.Tag;

public class Array extends Type {
    private final Type of;
    private final int size;

    public Array(int size, Type type) {
        super(Tag.INDEX, "[]", size * type.width);
        this.of = type;
        this.size = size;
    }

    @Override
    public String toString() {
        return "[" + size + "]" + of.toString();
    }

    public Type getType() {
        return of;
    }
}
