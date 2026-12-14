package com.keresman.inter.expr;

import com.keresman.diagnostics.SourcePosition;
import com.keresman.types.Tag;
import com.keresman.types.Type;
import com.keresman.types.Word;

/**
 * Reads a tagged value's payload after its type has been checked.
 */
public final class Unwrap extends Op {

    private final Expr value;
    private final Type unwrappedType;

    public Unwrap(Expr value, Type unwrappedType, SourcePosition sourcePosition) {
        super(new Word(Tag.TYPECASE, "unwrap"),
                unwrappedType, sourcePosition);
        this.value = value;
        this.unwrappedType = unwrappedType;
    }

    @Override
    public Expr generate() {
        return new Unwrap(value.reduce(), unwrappedType, getSourcePosition());
    }

    @Override
    public String toString() {
        return "unwrap(" + value + ", " + unwrappedType + ")";
    }
}
