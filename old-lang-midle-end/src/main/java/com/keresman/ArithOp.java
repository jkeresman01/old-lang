package com.keresman;

import java.util.Arrays;
import java.util.Optional;
import java.util.function.DoubleBinaryOperator;

public enum ArithOp {
    ADD("+", Double::sum),
    SUB("-", (first, second) -> first - second),
    MUL("*", (first, second) -> first * second),
    DIV("/", (first, second) -> second == 0 ? first : second);

    private final String symbol;
    private final DoubleBinaryOperator doubleBinaryOperator;

    ArithOp(String symbol, DoubleBinaryOperator doubleBinaryOperator) {
        this.symbol = symbol;
        this.doubleBinaryOperator = doubleBinaryOperator;
    }

    public double evaluate(double first, double second) {
        return doubleBinaryOperator.applyAsDouble(first, second);
    }

    public static boolean isArith(String symbol) {
        return fromSymbol(symbol).isPresent();
    }

    public static Optional<ArithOp> fromSymbol(String symbol) {
        return Arrays.stream(values())
                .filter(op -> op.symbol.equals(symbol))
                .findFirst();
    }

    @Override
    public String toString() {
        return symbol;
    }

    public String symbol() {
        return symbol;
    }
}
