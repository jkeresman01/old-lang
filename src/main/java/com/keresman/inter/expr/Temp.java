package com.keresman.inter.expr;

import com.keresman.types.Word;
import com.keresman.symbols.Type;

public class Temp extends Expr {

    private static int count = 0;

    private final int number;

    public Temp(Type type) {
        super(Word.TEMP, type);
        this.number = ++count;
    }

    @Override
    public String toString() {
        return "t" + number;
    }
}
