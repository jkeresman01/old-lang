package com.keresman.inter.expr;

import com.keresman.types.Token;

//Not has enough in common to be a subclass of Logical, although NOT is in fact a unary operator
public class Not extends Logical{
    public Not(Token token, Expr expr) {
        super(token, expr, expr);
    }

    @Override
    public void jumping(int t, int f) {
        secondExpr.jumping(f, t);
    }

    @Override
    public String toString() {
        return op.toString() + " " + secondExpr.toString();
    }
}
