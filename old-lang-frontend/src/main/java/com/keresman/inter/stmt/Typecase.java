package com.keresman.inter.stmt;

import com.keresman.inter.expr.Expr;
import com.keresman.inter.expr.Logical;
import com.keresman.inter.expr.Temp;
import lombok.Builder;

/**
 * Evaluates a typecase value once into a temporary, then executes its
 * desugared conditional arm chain.
 */
public final class Typecase extends Stmt {

    private final Expr value;
    private final Temp temp;
    private final Stmt arms;

    /**
     * Creates a typecase around its source value and parsed arm chain.
     *
     * @param value expression being inspected
     * @param temp temporary holding the value for all arm tests and unwraps
     * @param arms nested conditional chain, including the default arm
     */
    @Builder
    public Typecase(Expr value, Temp temp, Stmt arms) {
        this.value = value;
        this.temp = temp;
        this.arms = arms;
    }

    /**
     * Stores the value once before generating the arm chain.
     */
    @Override
    public void generate(int beginLabel, int afterLabel) {
        Expr valueAddress = value instanceof Logical ? value.generate() : value.reduce();
        emit(temp + " = " + valueAddress);
        arms.generate(beginLabel, afterLabel);
    }
}
