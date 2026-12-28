package com.keresman.inter.stmt;

import com.keresman.diagnostics.SourcePosition;
import com.keresman.inter.expr.Access;
import com.keresman.inter.expr.ArrayElementId;
import com.keresman.inter.expr.Expr;
import com.keresman.inter.expr.Id;
import com.keresman.types.TypeUtils;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.ToString;

/**
 * An assignment statement with an identifier on the left side and an
 * expression on the right side, for example x = a + b.
 *
 * The types of both sides must be compatible: either both numeric or both
 * boolean. The right side is reduced to a term that can appear in a single
 * three-address instruction, and one assignment instruction is emitted.
 */
@Getter
@EqualsAndHashCode(callSuper = false)
@ToString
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
