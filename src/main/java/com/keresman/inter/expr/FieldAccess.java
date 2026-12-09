package com.keresman.inter.expr;

import com.keresman.diagnostics.SourcePosition;
import com.keresman.types.Token;
import com.keresman.types.WindowType;

/**
 * A typed access to one field of a window instance.
 *
 * The instance and field metadata are retained for type checking and for
 * emitting the symbolic {@code instance.field} operand.
 */
public final class FieldAccess extends Op {

    private final Id instance;
    private final WindowType.Field field;

    /**
     * Creates an access to one field on an instance.
     *
     * @param instance window instance expression
     * @param field field metadata resolved from the instance type
     * @param sourcePosition source location of the field name
     */
    public FieldAccess(Id instance, WindowType.Field field, SourcePosition sourcePosition) {
        super(new Token('.'), field.type(), sourcePosition);
        this.instance = instance;
        this.field = field;
    }

    /** @return the window instance owning the field */
    public Id getInstance() {
        return instance;
    }

    /** @return the resolved field metadata */
    public WindowType.Field getField() {
        return field;
    }

    @Override
    public String toString() {
        return instance + "." + field.name();
    }
}
