package com.keresman.inter.expr;

import com.keresman.diagnostics.SourcePosition;
import com.keresman.types.Type;
import com.keresman.types.Word;

/**
 * The foreach binding for the current array element.
 *
 **/
public final class ArrayElementId extends Id {

    private final Word name;
    private final Id arrayId;
    private final Expr byteOffset;

    public ArrayElementId(Word name, Type type, int relativeAddress, SourcePosition sourcePosition,
                          Id arrayId, Expr byteOffset) {
        super(name, type, relativeAddress, sourcePosition);
        this.name = name;
        this.arrayId = arrayId;
        this.byteOffset = byteOffset;
    }

    /** Creates a builder for a write-through array-element binding. */
    public static Builder builder() {
        return new Builder();
    }

    /** Fluent builder for the aliased array element and its source location. */
    public static final class Builder {
        private Word name;
        private Type type;
        private int relativeAddress;
        private SourcePosition sourcePosition;
        private Id arrayId;
        private Expr byteOffset;

        private Builder() {
        }

        public Builder name(Word name) {
            this.name = name;
            return this;
        }

        public Builder type(Type type) {
            this.type = type;
            return this;
        }

        public Builder relativeAddress(int relativeAddress) {
            this.relativeAddress = relativeAddress;
            return this;
        }

        public Builder sourcePosition(SourcePosition sourcePosition) {
            this.sourcePosition = sourcePosition;
            return this;
        }

        public Builder arrayId(Id arrayId) {
            this.arrayId = arrayId;
            return this;
        }

        public Builder byteOffset(Expr byteOffset) {
            this.byteOffset = byteOffset;
            return this;
        }

        /** Creates the alias identifier from the configured fields. */
        public ArrayElementId build() {
            return new ArrayElementId(name, type, relativeAddress, sourcePosition, arrayId, byteOffset);
        }
    }

    /** Returns the token used as this binding's local name. */
    public Word getName() {
        return name;
    }

    /** Returns the backing array identifier. */
    public Id getArrayId() {
        return arrayId;
    }

    /** Returns the byte offset of this element within the backing array. */
    public Expr getByteOffset() {
        return byteOffset;
    }

    /** Creates an array access to the currently bound element. */
    public Access access() {
        return new Access(arrayId, byteOffset, getType(), getSourcePosition());
    }

    /** Recreates this alias at a different source location. */
    public ArrayElementId atPosition(SourcePosition position) {
        return ArrayElementId.builder()
                .name(name)
                .type(getType())
                .relativeAddress(getRelativeAddress())
                .sourcePosition(position)
                .arrayId(arrayId)
                .byteOffset(byteOffset)
                .build();
    }

    @Override
    public Expr generate() {
        return access().generate();
    }

    @Override
    public Expr reduce() {
        return access().reduce();
    }

    @Override
    public void jumping(int trueLabel, int falseLabel) {
        access().jumping(trueLabel, falseLabel);
    }

    @Override
    public String toString() {
        return access().toString();
    }
}
