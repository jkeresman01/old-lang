package com.keresman.optimizer;

import com.keresman.ir.Instr;
import com.keresman.ir.Binary;
import com.keresman.ir.CondJump;
import com.keresman.ir.Copy;
import com.keresman.ir.Operand;
import com.keresman.ir.Unary;
import com.keresman.ir.IntConst;
import com.keresman.utility.TypeUtils;
import com.keresman.ir.UnOp;

import java.util.Optional;
import java.util.OptionalLong;

/**
 * Pure instruction rewrites and constant-condition evaluation shared by optimizer passes.
 *
 * <p>Only integer arithmetic is folded. Floats are left alone because their
 * width and rounding belong to the backend, and a division by zero is left
 * for the program to hit at run time.
 */
final class InstructionRewriter {

    private InstructionRewriter() {
    }

    /**
     * Rewrites an instruction using constant folding and safe identities.
     *
     * @param instr instruction to rewrite
     * @return simplified instruction, or the original when no rewrite applies
     */
    static Instr rewrite(Instr instr) {
        if (instr instanceof Unary u && u.op() == UnOp.NEG && u.src() instanceof IntConst c) {
            return new Copy(u.dest(), new IntConst(TypeUtils.wrap(-c.value())));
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
            double value = b.op().evaluate(x.value(), y.value());
            return new Copy(b.dest(), new IntConst(TypeUtils.wrap((long)value)));
        }

        // Identities that hold whatever the operand's type is.
        switch (b.op()) {
            case ADD -> {
                if (TypeUtils.isInt(right, 0)) {
                    return new Copy(b.dest(), left);
                }
                if (TypeUtils.isInt(left, 0)) {
                    return new Copy(b.dest(), right);
                }
            }
            case SUB -> {
                if (TypeUtils.isInt(right, 0)) {
                    return new Copy(b.dest(), left);
                }
            }
            case MUL -> {
                if (TypeUtils.isInt(right, 1)) {
                    return new Copy(b.dest(), left);
                }
                if (TypeUtils.isInt(left, 1)) {
                    return new Copy(b.dest(), right);
                }
            }
            case DIV -> {
                if (TypeUtils.isInt(right, 1)) {
                    return new Copy(b.dest(), left);
                }
            }
            default -> {
            }
        }
        return b;
    }

    /**
     * Evaluates a conditional jump when both operands are integral constants.
     *
     * @param jump conditional branch to evaluate
     * @return branch outcome, or empty when either operand is unknown
     */
    static Optional<Boolean> evaluateCondition(CondJump jump) {
        OptionalLong left = jump.left().asLong();
        OptionalLong right = jump.right().asLong();

        if (left.isPresent() && right.isPresent()) {
            return Optional.of(jump.op().evaluate(left.getAsLong(), right.getAsLong()));
        }
        return Optional.empty();
    }
}
