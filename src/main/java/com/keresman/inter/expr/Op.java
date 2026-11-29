package com.keresman.inter.expr;

import com.keresman.symbols.Type;
import com.keresman.types.Token;

public class Op extends Expr {

    public Op(Token token, Type type) {
        super(token, type);
    } 

    public Expr reduce() {
        Expr x = generate();
        var t = new Temp(type);
        emit(t.toString() + " = " + x.toString());
        return t;
    }
}
