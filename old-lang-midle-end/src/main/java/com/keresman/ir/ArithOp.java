package com.keresman.ir;

import java.util.Map;
import java.util.Optional;
import java.util.function.DoubleBinaryOperator;
import java.util.function.Function;
import java.util.stream.Stream;

import static java.util.stream.Collectors.toMap;

/** Arithmetic operations supported by TAC binary expressions. */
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

    /**
     * Evaluates the operation using double precision.
     *
     * @param first left operand
     * @param second right operand
     * @return operation result
     */
    public double evaluate(double first, double second) {
        return doubleBinaryOperator.applyAsDouble(first, second);
    }

    private static final Map<String, ArithOp> stringToEnum =
            Stream.of(values()).collect(
                    toMap(Object::toString, Function.identity()));

    /**
     * Looks up an arithmetic operation by its printed symbol.
     *
     * @param symbol operator symbol
     * @return matching operation, or empty when unsupported
     */
    public static Optional<ArithOp> fromSymbol(String symbol) {
        return Optional.ofNullable(stringToEnum.get(symbol));
    }

    /**
     * Returns whether the supplied symbol names an arithmetic operation.
     *
     * @param symbol operator symbol to check
     * @return {@code true} when the symbol is supported
     */
    public static boolean isArith(String symbol) {
        return fromSymbol(symbol).isPresent();
    }

    @Override
    public String toString() {
        return symbol;
    }

    /** Returns the TAC symbol for this operation. */
    public String symbol() {
        return symbol;
    }
}
