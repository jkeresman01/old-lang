package com.keresman.inter.stmt;

import com.keresman.inter.expr.Expr;
import com.keresman.inter.expr.Id;
import com.keresman.types.Type;

import java.util.Optional;

import lombok.EqualsAndHashCode;
import lombok.Getter;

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
public class Set extends Stmt {

    private final Id target;
    private final Expr value;

    /**
     * Creates an assignment and checks that the types are compatible.
     *
     * @param target the identifier being assigned to
     * @param value the expression whose result is stored in the target
     */
    public Set(Id target, Expr value) {
        this.target = target;
        this.value = value;

        if (check(target.getType(), value.getType()).isEmpty()) {
            error("type error, target type: %s - value type: %s"
                    .formatted(target.getType(), value.getType()));
        }
    }

    /**
     * Checks whether a value of one type can be assigned to a target of
     * another. Two numeric types are compatible, and so are two booleans.
     *
     * @param targetType the type of the identifier being assigned to
     * @param valueType the type of the expression being assigned
     * @return the value type if the assignment is allowed, otherwise an empty
     *         Optional
     */
    private static Optional<Type> check(Type targetType, Type valueType) {
        if (Type.isNumeric(targetType) && Type.isNumeric(valueType)) {
            return Optional.of(valueType);
        } else if (targetType == Type.BOOL && valueType == Type.BOOL) {
            return Optional.of(valueType);
        } else {
            return Optional.empty();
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
        emit(target + " = " + value.generate());
    }
}