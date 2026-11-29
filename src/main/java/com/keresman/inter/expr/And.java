package com.keresman.inter.expr;

import com.keresman.types.Token;

public class And extends Logical{

    public And(Token token, Expr expr1, Expr expr2) {
        super(token, expr1, expr2);
    }

    @Override
    public void jumping(int t, int f) {
        int label = f != 0 ? f : newLabel();

        firstExpr.jumping(0, label);
        secondExpr.jumping(t, f);

        if (t == 0) {
            emitLabel(label);
        }
    }
}
