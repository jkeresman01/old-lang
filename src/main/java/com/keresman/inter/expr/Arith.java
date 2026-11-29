package com.keresman.inter.expr;

import com.keresman.types.Token;
import com.keresman.symbols.Type;

// Implements binary operators like '+' or '*'
public class Arith extends Op {

    private final Expr firstExpr;
    private final Expr secondExpr;

    public Arith(Token token, Expr expr1, Expr secondExpr) {
        super(token, null);

        this.firstExpr = expr1;
        this.secondExpr = secondExpr;

        // if types can be coerced to a common numeric type cool, otherwise report a type error
        this.type = Type.max(expr1.type, secondExpr.type);

        if (type == null) {
            error("type error, type1: %s - type2: %s".formatted(expr1.type, secondExpr.type));
        }
    }

    @Override
    public Expr generate() {
       return new Arith(op, firstExpr.reduce(), secondExpr.reduce());
    }

    @Override
    public String toString() {
        return firstExpr.toString() + " " + op.toString() + " " + secondExpr.toString();
    }
}
