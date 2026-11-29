package com.keresman.inter.expr;

import com.keresman.types.Token;

public class Or extends Logical{

    public Or(Token token, Expr expr1, Expr expr2) {
        super(token, expr1, expr2);
    }

    /***
     * Generates jumping code for a boolean expression B = B1 || B2.  Since B is true if B1 is true,
     * the true exit of B1 must be t and the false exit corresponds to the
     * first instruction of B2
     *
     * @param t
     * @param f
     */
    @Override
    public void jumping(int t, int f) {
        int label = t != 0 ? t : newLabel();

        firstExpr.jumping(label, 0);
        secondExpr.jumping(t, f);

        if (t == 0) {
            emitLabel(label);
        }
    }
}
