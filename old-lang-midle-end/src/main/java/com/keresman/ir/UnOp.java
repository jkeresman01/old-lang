package com.keresman.ir;

import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Stream;

import static java.util.stream.Collectors.toMap;

/** Unary operations represented in TAC. */
public enum UnOp {
    NEG("minus"),
    NOT("!");

    private final String symbol;

    UnOp(String symbol) {
        this.symbol = symbol;
    }

    /** Returns the TAC symbol for this operator. */
    public String symbol() {
        return symbol;
    }

    private static final Map<String, UnOp> stringToEnum =
            Stream.of(values()).collect(
                    toMap(Object::toString, Function.identity()));

    /**
     * Looks up a unary operator by its TAC symbol.
     *
     * @param symbol operator spelling
     * @return matching operator, or empty when unsupported
     */
    public static Optional<UnOp> fromSymbol(String symbol) {
        return Optional.ofNullable(stringToEnum.get(symbol));
    }
}
