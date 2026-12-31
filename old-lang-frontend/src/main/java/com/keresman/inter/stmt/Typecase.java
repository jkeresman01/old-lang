package com.keresman.inter.stmt;

import com.keresman.inter.expr.Expr;
import com.keresman.inter.expr.Logical;
import com.keresman.inter.expr.Temp;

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
    public Typecase(Expr value, Temp temp, Stmt arms) {
        this.value = value;
        this.temp = temp;
        this.arms = arms;
    }

    /** Creates a builder for a typecase statement. */
    public static Builder builder() {
        return new Builder();
    }

    /** Fluent builder for the inspected value, temporary, and arm chain. */
    public static final class Builder {
        private Expr value;
        private Temp temp;
        private Stmt arms;

        private Builder() {
        }

        public Builder value(Expr value) {
            this.value = value;
            return this;
        }

        public Builder temp(Temp temp) {
            this.temp = temp;
            return this;
        }

        public Builder arms(Stmt arms) {
            this.arms = arms;
            return this;
        }

        /** Creates the typecase from the configured fields. */
        public Typecase build() {
            return new Typecase(value, temp, arms);
        }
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
