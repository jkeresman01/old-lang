package com.keresman.ir;

import java.util.Map;
import java.util.Optional;
import java.util.function.DoubleBinaryOperator;
import java.util.function.Function;
import java.util.stream.Stream;

import static java.util.stream.Collectors.toMap;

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

    private static final Map<String, ArithOp> stringToEnum =
            Stream.of(values()).collect(
                    toMap(Object::toString, Function.identity()));

    public static Optional<ArithOp> fromSymbol(String symbol) {
        return Optional.ofNullable(stringToEnum.get(symbol));
    }

    public static boolean isArith(String symbol) {
        return fromSymbol(symbol).isPresent();
    }

    @Override
    public String toString() {
        return symbol;
    }

    public String symbol() {
        return symbol;
    }
}
