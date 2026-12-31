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

    /**
     * Returns the variable defined by this instruction, or {@code null}.
     *
     * @return destination variable, or {@code null} when the instruction
     *         defines none
     */
    default Var def() {
        return null;
    }

    /**
     * Returns the variables read by this instruction.
     *
     * @return distinct variables used by this instruction
     */
    Set<Var> uses();

    /**
     * A copy with every replaceable operand passed through {@code f}. Names
     * that are not values (an array being indexed, a call target) are left alone.
     *
     * @param f operand transformation
     * @return transformed instruction, or this instruction if it has no
     *         replaceable operands
     */
    default Instr mapOperands(UnaryOperator<Operand> f) {
        return this;
    }

    /**
     * Returns the direct branch target, or {@code null} when there is none.
     *
     * @return target label, or {@code null}
     */
    default String jumpTarget() {
        return null;
    }

    /**
     * Returns whether control may continue into the next block.
     *
     * @return {@code true} when the instruction does not terminate control flow
     */
    default boolean fallsThrough() {
        return true;
    }

    /**
     * Returns whether removing this instruction could change program behavior.
     *
     * @return {@code true} for instructions with observable effects
     */
    default boolean hasSideEffects() {
        return false;
    }

    /**
     * Collects distinct variable operands in encounter order.
     *
     * @param operands operands to inspect
     * @return variables among the supplied operands
     */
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
