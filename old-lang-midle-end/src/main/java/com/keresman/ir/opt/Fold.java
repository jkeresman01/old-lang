package com.keresman.ir.opt;

import com.keresman.Instr;
import com.keresman.Instr.Binary;
import com.keresman.Instr.Copy;
import com.keresman.Instr.CondJump;
import com.keresman.Instr.Unary;
import com.keresman.Op;
import com.keresman.Operand;
import com.keresman.Operand.IntConst;
import com.keresman.UnOp;

import java.util.OptionalLong;

/**
 * Pure rewrites of a single instruction, shared by the passes that need them.
 *
 * <p>Only integer arithmetic is folded. Floats are left alone because their
 * width and rounding belong to the backend, and a division by zero is left
 * for the program to hit at run time.
 */
final class Fold {

    private Fold() {
    }

    static Instr simplify(Instr instr) {
        if (instr instanceof Unary u && u.op() == UnOp.NEG && u.src() instanceof IntConst c) {
            return new Copy(u.dest(), new IntConst(Op.wrap(-c.value())));
        }
        if (instr instanceof Binary b) {
            return simplifyBinary(b);
        }
        return instr;
    }

    private static Instr simplifyBinary(Binary b) {
        Operand left = b.left();
        Operand right = b.right();

        if (left instanceof IntConst x && right instanceof IntConst y) {
            OptionalLong value = b.op().evalInt(x.value(), y.value());
            return value.isPresent() ? new Copy(b.dest(), new IntConst(value.getAsLong())) : b;
        }

        // Identities that hold whatever the operand's type is.
        switch (b.op()) {
            case ADD -> {
                if (isInt(right, 0)) {
                    return new Copy(b.dest(), left);
                }
                if (isInt(left, 0)) {
                    return new Copy(b.dest(), right);
                }
            }
            case SUB -> {
                if (isInt(right, 0)) {
                    return new Copy(b.dest(), left);
                }
            }
            case MUL -> {
                if (isInt(right, 1)) {
                    return new Copy(b.dest(), left);
                }
                if (isInt(left, 1)) {
                    return new Copy(b.dest(), right);
                }
            }
            case DIV -> {
                if (isInt(right, 1)) {
                    return new Copy(b.dest(), left);
                }
            }
            default -> {
            }
        }
        return b;
    }

    private static boolean isInt(Operand operand, long value) {
        return operand instanceof IntConst c && c.value() == value;
    }

    /** Whether the jump is always taken (TRUE), never taken (FALSE), or unknown (null). */
    static Boolean decide(CondJump jump) {
        OptionalLong left = jump.left().asLong();
        OptionalLong right = jump.right().asLong();
        if (left.isPresent() && right.isPresent()) {
            return jump.op().evalRel(left.getAsLong(), right.getAsLong());
        }
        return null;
    }
}
