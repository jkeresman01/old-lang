package com.keresman.ir;

import java.util.LinkedHashSet;
import java.util.Set;
import java.util.function.UnaryOperator;

/**
 * A three-address instruction. Passes work on these objects, never on text;
 * {@code toString()} renders the TAC form that {@code IrReader} accepts.
 *
 * <p>Conditional jumps are normalised to one shape: they jump when
 * {@code left op right} is true. {@code iffalse a < b} is read as
 * {@code if a >= b}, and a lone operand {@code c} as {@code c != 0}.
 */
public sealed interface Instr permits Arg, Copy, Unary, Binary, Load, Store, Param,
        Call, Jump, CondJump, Return, Raise, Halt, PushRecover, PopRecover, RecoverCode, Nop {

    default Var def() {
        return null;
    }

    Set<Var> uses();

    /**
     * A copy with every replaceable operand passed through {@code f}. Names
     * that are not values (an array being indexed, a call target) are left alone.
     */
    default Instr mapOperands(UnaryOperator<Operand> f) {
        return this;
    }

    default String jumpTarget() {
        return null;
    }

    default boolean fallsThrough() {
        return true;
    }

    default boolean hasSideEffects() {
        return false;
    }

    static Set<Var> varsOf(Operand... operands) {
        Set<Var> vars = new LinkedHashSet<>();
        for (Operand operand : operands) {
            if (operand instanceof Var v) {
                vars.add(v);
            }
        }
        return vars;
    }
}
