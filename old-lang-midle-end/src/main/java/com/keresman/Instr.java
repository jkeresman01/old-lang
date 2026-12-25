package com.keresman;

import com.keresman.Operand.Var;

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
public sealed interface Instr {

    /**
     * The variable this instruction writes, or null.
     */
    default Var def() {
        return null;
    }

    /**
     * Every variable this instruction reads.
     */
    Set<Var> uses();

    /**
     * A copy with every replaceable operand passed through {@code f}. Names
     * that are not values (an array being indexed, a call target) are left alone.
     */
    default Instr mapOperands(UnaryOperator<Operand> f) {
        return this;
    }

    /**
     * The label this instruction may jump to, or null.
     */
    default String jumpTarget() {
        return null;
    }

    /**
     * Whether control can continue to the next instruction.
     */
    default boolean fallsThrough() {
        return true;
    }

    /**
     * True if the instruction must be kept even when the variable it writes is never read.
     */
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

    // dest = arg N
    record Arg(Var dest, int index) implements Instr {
        @Override
        public Var def() {
            return dest;
        }

        @Override
        public Set<Var> uses() {
            return Set.of();
        }

        @Override
        public String toString() {
            return dest + " = arg " + index;
        }
    }

    // dest = src
    record Copy(Var dest, Operand src) implements Instr {
        @Override
        public Var def() {
            return dest;
        }

        @Override
        public Set<Var> uses() {
            return Instr.varsOf(src);
        }

        @Override
        public Instr mapOperands(UnaryOperator<Operand> f) {
            return new Copy(dest, f.apply(src));
        }

        @Override
        public String toString() {
            return dest + " = " + src;
        }
    }

    // dest = minus src
    record Unary(Var dest, UnOp op, Operand src) implements Instr {
        @Override
        public Var def() {
            return dest;
        }

        @Override
        public Set<Var> uses() {
            return Instr.varsOf(src);
        }

        @Override
        public Instr mapOperands(UnaryOperator<Operand> f) {
            return new Unary(dest, op, f.apply(src));
        }

        @Override
        public String toString() {
            return dest + " = " + op.symbol() + " " + src;
        }
    }

    // dest = left op right
    record Binary(Var dest, Operand left, ArithOp op, Operand right) implements Instr {
        @Override
        public Var def() {
            return dest;
        }

        @Override
        public Set<Var> uses() {
            return Instr.varsOf(left, right);
        }

        /**
         * A division that might hit zero can trap, so it must not be deleted as a dead store.
         */
        @Override
        public boolean hasSideEffects() {
            return op == ArithOp.DIV && !(right instanceof Operand.IntConst c && c.value() != 0);
        }

        @Override
        public Instr mapOperands(UnaryOperator<Operand> f) {
            return new Binary(dest, f.apply(left), op, f.apply(right));
        }

        @Override
        public String toString() {
            return dest + " = " + left + " " + op.symbol() + " " + right;
        }
    }

    // dest = array [ index ]
    record Load(Var dest, Var array, Operand index) implements Instr {
        @Override
        public Var def() {
            return dest;
        }

        @Override
        public Set<Var> uses() {
            return Instr.varsOf(array, index);
        }

        @Override
        public Instr mapOperands(UnaryOperator<Operand> f) {
            return new Load(dest, array, f.apply(index));
        }

        @Override
        public String toString() {
            return dest + " = " + array + " [ " + index + " ]";
        }
    }

    // array [ index ] = value
    record Store(Var array, Operand index, Operand value) implements Instr {
        @Override
        public Set<Var> uses() {
            return Instr.varsOf(array, index, value);
        }

        @Override
        public boolean hasSideEffects() {
            return true;
        }

        @Override
        public Instr mapOperands(UnaryOperator<Operand> f) {
            return new Store(array, f.apply(index), f.apply(value));
        }

        @Override
        public String toString() {
            return array + " [ " + index + " ] = " + value;
        }
    }

    // param value
    record Param(Operand value) implements Instr {
        @Override
        public Set<Var> uses() {
            return Instr.varsOf(value);
        }

        @Override
        public boolean hasSideEffects() {
            return true;
        }

        @Override
        public Instr mapOperands(UnaryOperator<Operand> f) {
            return new Param(f.apply(value));
        }

        @Override
        public String toString() {
            return "param " + value;
        }
    }

    // [dest =] call function, argCount
    record Call(Var dest, String function, int argCount) implements Instr {
        @Override
        public Var def() {
            return dest;
        }

        @Override
        public Set<Var> uses() {
            return Set.of();
        }

        @Override
        public boolean hasSideEffects() {
            return true;
        }

        @Override
        public String toString() {
            return (dest == null ? "" : dest + " = ") + "call " + function + ", " + argCount;
        }
    }

    // goto target
    record Jump(String target) implements Instr {
        @Override
        public Set<Var> uses() {
            return Set.of();
        }

        @Override
        public String jumpTarget() {
            return target;
        }

        @Override
        public boolean fallsThrough() {
            return false;
        }

        @Override
        public String toString() {
            return "goto " + target;
        }
    }

    // if left op right goto target
    record CondJump(Operand left, RelOp op, Operand right, String target) implements Instr {
        @Override
        public Set<Var> uses() {
            return Instr.varsOf(left, right);
        }

        @Override
        public String jumpTarget() {
            return target;
        }

        @Override
        public Instr mapOperands(UnaryOperator<Operand> f) {
            return new CondJump(f.apply(left), op, f.apply(right), target);
        }

        @Override
        public String toString() {
            return "if " + left + " " + op.getSymbol() + " " + right + " goto " + target;
        }
    }

    // return [value]
    record Return(Operand value) implements Instr {
        @Override
        public Set<Var> uses() {
            return Instr.varsOf(value);
        }

        @Override
        public boolean fallsThrough() {
            return false;
        }

        @Override
        public boolean hasSideEffects() {
            return true;
        }

        @Override
        public Instr mapOperands(UnaryOperator<Operand> f) {
            return new Return(value == null ? null : f.apply(value));
        }

        @Override
        public String toString() {
            return value == null ? "return" : "return " + value;
        }
    }

    // raise kind code  (a recoverable failure that unwinds to a handler)
    record Raise(String kind, Operand code) implements Instr {
        @Override
        public Set<Var> uses() {
            return Instr.varsOf(code);
        }

        @Override
        public boolean fallsThrough() {
            return false;
        }

        @Override
        public boolean hasSideEffects() {
            return true;
        }

        @Override
        public Instr mapOperands(UnaryOperator<Operand> f) {
            return new Raise(kind, f.apply(code));
        }

        @Override
        public String toString() {
            return "raise " + kind + " " + code;
        }
    }

    // halt kind code  (a fatal stop)
    record Halt(String kind, Operand code) implements Instr {
        @Override
        public Set<Var> uses() {
            return Instr.varsOf(code);
        }

        @Override
        public boolean fallsThrough() {
            return false;
        }

        @Override
        public boolean hasSideEffects() {
            return true;
        }

        @Override
        public Instr mapOperands(UnaryOperator<Operand> f) {
            return new Halt(kind, f.apply(code));
        }

        @Override
        public String toString() {
            return "halt " + kind + " " + code;
        }
    }

    // push_recover handler: control continues, but a later raise may land at handler
    record PushRecover(String handler) implements Instr {
        @Override
        public Set<Var> uses() {
            return Set.of();
        }

        @Override
        public String jumpTarget() {
            return handler;
        }

        @Override
        public boolean hasSideEffects() {
            return true;
        }

        @Override
        public String toString() {
            return "push_recover " + handler;
        }
    }

    record PopRecover() implements Instr {
        @Override
        public Set<Var> uses() {
            return Set.of();
        }

        @Override
        public boolean hasSideEffects() {
            return true;
        }

        @Override
        public String toString() {
            return "pop_recover";
        }
    }

    // dest = recover_code
    record RecoverCode(Var dest) implements Instr {
        @Override
        public Var def() {
            return dest;
        }

        @Override
        public Set<Var> uses() {
            return Set.of();
        }

        @Override
        public String toString() {
            return dest + " = recover_code";
        }
    }

    record Nop() implements Instr {
        @Override
        public Set<Var> uses() {
            return Set.of();
        }

        @Override
        public String toString() {
            return "nop";
        }
    }
}
