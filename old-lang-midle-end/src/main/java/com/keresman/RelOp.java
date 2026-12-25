package com.keresman;

import java.util.Arrays;
import java.util.Optional;
import java.util.function.BiPredicate;
import java.util.function.UnaryOperator;

public enum RelOp implements UnaryOperator<RelOp> {
    LT("<", (first, second) -> first < second) {
        @Override
        public RelOp apply(RelOp relOp) {
            return GT;
        }
    },
    LE("<=", (first, second) -> first <= second) {
        @Override
        public RelOp apply(RelOp relOp) {
            return GE;
        }
    },
    GT(">", (first, second) -> first > second) {
        @Override
        public RelOp apply(RelOp relOp) {
            return LT;
        }
    },
    GE(">=", (first, second) -> first >= second) {
        @Override
        public RelOp apply(RelOp relOp) {
            return null;
        }
    },
    EQ("==", (first, second) -> first == second) {
        @Override
        public RelOp apply(RelOp relOp) {
            return NE;
        }
    },
    NE("!=", (first, second) -> first != second) {
        @Override
        public RelOp apply(RelOp relOp) {
            return EQ;
        }
    };

    private final String symbol;
    private final BiPredicate<Double, Double> operator;

    RelOp(String symbol, BiPredicate<Double, Double> operator) {
        this.symbol = symbol;
        this.operator = operator;
    }

    public RelOp negate() {
        return this.apply(this);
    }

    public boolean evaluate(double first, double second) {
        return operator.test(first, second);
    }

    public static boolean isRelational(String symbol) {
        return fromSymbol(symbol).isPresent();
    }

    public static Optional<RelOp> fromSymbol(String symbol) {
        return Arrays.stream(values())
                .filter(op -> op.symbol.equals(symbol))
                .findFirst();
    }

    public String getSymbol() {
        return symbol;
    }

    @Override
    public String toString() {
        return symbol;
    }
}
