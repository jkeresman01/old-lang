package com.keresman.inter.expr;

import com.keresman.diagnostics.SourcePosition;
import com.keresman.types.Tag;
import com.keresman.types.Type;
import com.keresman.types.Word;

/**
 * Reads a tagged value's payload after its type has been checked. The
 * expression's static type is the selected payload type.
 */
public final class Unwrap extends Op {

    private final Expr value;
    private final Type unwrappedType;

    /**
     * Creates a payload read from a tagged value.
     *
     * @param value tagged value to read
     * @param unwrappedType payload type selected by the matching typecase arm
     * @param sourcePosition location of the typecase arm
     */
    public Unwrap(Expr value, Type unwrappedType, SourcePosition sourcePosition) {
        super(new Word(Tag.TYPECASE, "unwrap"),
                unwrappedType, sourcePosition);
        this.value = value;
        this.unwrappedType = unwrappedType;
    }

    /**
     * Reduces the tagged value before constructing the payload-read operand.
     *
     * @return an unwrap expression over a single-address value
     */
    @Override
    public Expr generate() {
        return new Unwrap(value.reduce(), unwrappedType, getSourcePosition());
    }

    /** Returns the three-address-code form of this payload read. */
    @Override
    public String toString() {
        return "unwrap(" + value + ", " + unwrappedType + ")";
    }
}
