package com.keresman.inter.stmt;

import com.keresman.diagnostics.SourcePosition;
import com.keresman.inter.expr.Expr;
import com.keresman.inter.expr.FieldAccess;
import com.keresman.types.Array;
import com.keresman.types.Type;

/**
 * Assigns an expression to a window instance field.
 *
 * Construction validates the value against the field type; generation emits
 * the right-hand expression before the symbolic field store.
 */
public final class AssignField extends Stmt {

    private final FieldAccess target;
    private final Expr value;

    /**
     * Creates and type-checks a field assignment.
     *
     * @param target field receiving the value
     * @param value expression assigned to the field
     * @param sourcePosition location of the assignment in source
     */
    public AssignField(FieldAccess target, Expr value, SourcePosition sourcePosition) {
        super(sourcePosition);
        this.target = target;
        this.value = value;
        if (!compatible(target.getType(), value.getType())) {
            error("type error, field type: %s - value type: %s"
                    .formatted(target.getType(), value.getType()), sourcePosition);
        }
    }

    /**
     * Emits the value computation and field store.
     */
    @Override
    public void generate(int beginLabel, int afterLabel) {
        emit(target + " = " + value.generate());
    }

    /** Checks whether the field can accept a value of the supplied type. */
    private boolean compatible(Type targetType, Type valueType) {
        if (targetType.equals(valueType)) {
            return true;
        }
        if (targetType instanceof Array || valueType instanceof Array) {
            return false;
        }
        return Type.max(targetType, valueType).filter(targetType::equals).isPresent();
    }
}
