package com.keresman.inter.expr;

import com.keresman.lexer.Word;
import com.keresman.symbols.Type;

public class Id extends Expr {

    public int offset; //relative address

    public Id(Word id, Type p, int offset) {
        super(id, p);
        this.offset = offset;
    }
                           
}
