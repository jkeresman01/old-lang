package com.keresman.inter.stmt;

import com.keresman.diagnostics.SourcePosition;
import com.keresman.inter.expr.Access;
import com.keresman.inter.expr.ArrayElementId;
import com.keresman.inter.expr.Expr;
import com.keresman.inter.expr.Id;
import com.keresman.types.TypeUtils;

import java.util.Objects;

/**
 * An assignment statement with an identifier on the left side and an
 * expression on the right side, for example x = a + b.
 *
 * The types of both sides must be compatible: either both numeric or both
 * boolean. The right side is reduced to a term that can appear in a single
 * three-address instruction, and one assignment instruction is emitted.
 */
public class Assign extends Stmt {

    private final Id target;
    private final Expr value;

    /**
     * Creates an assignment with the location of its assignment operator.
     *
     * @param target identifier receiving the value
     * @param value expression assigned to the identifier
     * @param sourcePosition location of the assignment operator
     */
    public Assign(Id target, Expr value, SourcePosition sourcePosition) {
        super(sourcePosition);
        this.target = target;
        this.value = value;

        if (!TypeUtils.isAssignable(target.getType(), value.getType())) {
            error("type error, target type: %s - value type: %s"
                    .formatted(target.getType(), value.getType()), sourcePosition);
        }
    }

    /** Returns the identifier receiving the assigned value. */
    public Id getTarget() {
        return target;
    }

    /** Returns the expression assigned to the target. */
    public Expr getValue() {
        return value;
    }

    protected boolean canEqual(Object other) {
        return other instanceof Assign;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof Assign assign) || !assign.canEqual(this)) {
            return false;
        }
        return Objects.equals(target, assign.target)
                && Objects.equals(value, assign.value);
    }

    @Override
    public int hashCode() {
        return Objects.hash(target, value);
    }

    @Override
    public String toString() {
        return "Assign(target=" + target + ", value=" + value + ")";
    }

    /**
     * Emits the assignment instruction, for example "x = t1". Any code needed
     * to compute the right side is emitted first by its generate method.
     *
     * @param beginLabel label marking the beginning of this statement (unused)
     * @param afterLabel label marking the first instruction after this statement (unused)
     */
    @Override
    public void generate(int beginLabel, int afterLabel) {
        if (target instanceof ArrayElementId element) {
            Access access = element.access();
            String index = access.getIndexExpr().reduce().toString();
            String result = value.reduce().toString();
            emit(access.getArrayId() + " [ " + index + " ] = " + result);
            return;
        }
        emit(target + " = " + value.generate());
    }

}
