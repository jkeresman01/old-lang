package com.keresman;

import java.util.Arrays;
import java.util.Optional;
import java.util.OptionalLong;

/**
 * Binary operators. Integer arithmetic is folded with 32-bit wrap-around and
 * truncating division, so change {@link #INT_BITS} if the language's int is
 * wider.
 */
public enum Op {
    ADD("+"),
    SUB("-"),
    MUL("*"),
    DIV("/"),
    LT("<"),
    LE("<="),
    GT(">"),
    GE(">="),
    EQ("=="),
    NE("!=");

    public static final int INT_BITS = 32;

    private final String symbol;

    Op(String symbol) {
        this.symbol = symbol;
    }

    public String symbol() {
        return symbol;
    }

    public boolean isRelational() {
        return compareTo(LT) >= 0;
    }

    public Op negate() {
        return switch (this) {
            case LT -> GE;
            case LE -> GT;
            case GT -> LE;
            case GE -> LT;
            case EQ -> NE;
            case NE -> EQ;
            default -> throw new IllegalStateException(symbol + " is not a comparison");
        };
    }

    public static Optional<Op> fromSymbol(String symbol) {
        return Arrays.stream(values()).filter(op -> op.symbol.equals(symbol)).findFirst();
    }

    /** Folds an arithmetic operator; empty if it cannot be folded (comparison, or division by zero). */
    public OptionalLong evalInt(long a, long b) {
        long result;
        switch (this) {
            case ADD -> result = a + b;
            case SUB -> result = a - b;
            case MUL -> result = a * b;
            case DIV -> {
                if (b == 0) {
                    return OptionalLong.empty();
                }
                result = a / b;
            }
            default -> {
                return OptionalLong.empty();
            }
        }
        return OptionalLong.of(wrap(result));
    }

    public boolean evalRel(long a, long b) {
        return switch (this) {
            case LT -> a < b;
            case LE -> a <= b;
            case GT -> a > b;
            case GE -> a >= b;
            case EQ -> a == b;
            case NE -> a != b;
            default -> throw new IllegalStateException(symbol + " is not a comparison");
        };
    }

    public static long wrap(long value) {
        int shift = 64 - INT_BITS;
        return (value << shift) >> shift;
    }
}
