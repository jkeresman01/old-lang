package com.keresman.inter.stmt;

import com.keresman.inter.expr.Expr;
import com.keresman.inter.expr.Logical;
import com.keresman.inter.expr.Temp;

/**
 * Evaluates a typecase value once, then executes its desugared arm chain.
 */
public final class Typecase extends Stmt {

    private final Expr value;
    private final Temp temp;
    private final Stmt arms;

    public Typecase(Expr value, Temp temp, Stmt arms) {
        this.value = value;
        this.temp = temp;
        this.arms = arms;
    }

    @Override
    public void generate(int beginLabel, int afterLabel) {
        Expr valueAddress = value instanceof Logical ? value.generate() : value.reduce();
        emit(temp + " = " + valueAddress);
        arms.generate(beginLabel, afterLabel);
    }
}
