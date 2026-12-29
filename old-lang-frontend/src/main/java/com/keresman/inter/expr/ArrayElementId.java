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

    public static Builder builder() {
        return new Builder();
    }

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

        public ArrayElementId build() {
            return new ArrayElementId(name, type, relativeAddress, sourcePosition, arrayId, byteOffset);
        }
    }

    public Word getName() {
        return name;
    }

    public Id getArrayId() {
        return arrayId;
    }

    public Expr getByteOffset() {
        return byteOffset;
    }

    public Access access() {
        return new Access(arrayId, byteOffset, getType(), getSourcePosition());
    }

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
