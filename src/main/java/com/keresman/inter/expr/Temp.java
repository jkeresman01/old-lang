package com.keresman.inter.expr;

import com.keresman.lexer.Word;
import com.keresman.symbols.Type;

public class Temp extends Expr {

    static int count = 0;
    int number = 0;

    public Temp(Type type) {
        super(Word.TEMP, type);
        number = ++count;
    }

    @Override
    public String toString() {
        return "t" + number;
    }
}
