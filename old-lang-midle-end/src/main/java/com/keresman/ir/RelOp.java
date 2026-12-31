package com.keresman.ir;

import java.util.Arrays;
import java.util.Map;
import java.util.Optional;
import java.util.function.BiPredicate;
import java.util.function.Function;
import java.util.function.UnaryOperator;
import java.util.stream.Stream;

import static java.util.stream.Collectors.toMap;

/** Relational operators and their logical negations. */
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
            return LE;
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

    /** Returns the complementary comparison operator. */
    public RelOp negate() {
        return this.apply(this);
    }

    /**
     * Evaluates this comparison.
     *
     * @param first left value
     * @param second right value
     * @return comparison result
     */
    public boolean evaluate(double first, double second) {
        return operator.test(first, second);
    }

    /**
     * Returns whether the symbol represents a supported comparison.
     *
     * @param symbol candidate operator symbol
     * @return {@code true} when it is a relational operator
     */
    public static boolean isRelational(String symbol) {
        return fromSymbol(symbol).isPresent();
    }

    private static final Map<String, RelOp> stringToEnum =
            Stream.of(values()).collect(
                    toMap(Object::toString, Function.identity()));

    /**
     * Looks up a relation by its textual representation.
     *
     * @param symbol comparison symbol
     * @return matching relation, or empty when unsupported
     */
    public static Optional<RelOp> fromString(String symbol) {
        return Optional.ofNullable(stringToEnum.get(symbol));
    }

    /**
     * Looks up a relation by its operator symbol.
     *
     * @param symbol comparison symbol
     * @return matching relation, or empty when unsupported
     */
    public static Optional<RelOp> fromSymbol(String symbol) {
        return Arrays.stream(values())
                .filter(op -> op.symbol.equals(symbol))
                .findFirst();
    }

    /** Returns this relation's source-language symbol. */
    public String getSymbol() {
        return symbol;
    }

    @Override
    public String toString() {
        return symbol;
    }
}
