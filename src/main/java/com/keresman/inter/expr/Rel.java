package com.keresman.inter.expr;

import com.keresman.diagnostics.SourcePosition;
import com.keresman.types.Token;
import com.keresman.types.Array;
import com.keresman.types.Type;

import java.util.Optional;

/**
 * A relational expression using one of the operators <, <=, ==, !=, >= or >.
 *
 * Both operands must have the same non-array type, and the result is bool.
 * Rel extends Logical to reuse its conversion of jumping code into a value,
 * but replaces the operand check, since the operands are not required to be
 * boolean.
 */
public class Rel extends Logical {

    /**
     * Creates a relational expression and checks its operand types.
     *
     * @param token the relational operator token
     * @param left the left operand
     * @param right the right operand
     */
    public Rel(Token token, Expr left, Expr right) {
        super(token, left, right);
    }

    public Rel(Token token, Expr left, Expr right, SourcePosition sourcePosition) {
        super(token, left, right, sourcePosition);
    }

    /**
     * Checks the operand types of a comparison. Arrays cannot be compared, and
     * the two operand types must be the same.
     *
     * @param leftType the type of the left operand
     * @param rightType the type of the right operand
     * @return bool if the operands are comparable, otherwise an empty Optional
     */
    @Override
    public Optional<Type> check(Type leftType, Type rightType) {
        if (leftType instanceof Array || rightType instanceof Array) {
            return Optional.empty();
        } else if (leftType == rightType) {
            return Optional.of(Type.BOOL);
        } else {
            return Optional.empty();
        }
    }

    /**
     * Emits jumping code for this comparison. Both operands are first reduced
     * to single addresses, then a conditional jump on the comparison is
     * emitted, for example "if t1 < t2 goto L3".
     *
     * @param trueLabel label to jump to if the comparison is true, or FALLTHROUGH
     * @param falseLabel label to jump to if the comparison is false, or FALLTHROUGH
     */
    @Override
    public void jumping(int trueLabel, int falseLabel) {
        Expr leftAddress = left.reduce();
        Expr rightAddress = right.reduce();

        String test = leftAddress + " " + op + " " + rightAddress;

        emitJumps(test, trueLabel, falseLabel);
    }
}
