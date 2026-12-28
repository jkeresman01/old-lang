package com.keresman.inter.expr;

import com.keresman.diagnostics.SourcePosition;
import com.keresman.types.Type;
import com.keresman.types.Word;
import lombok.Builder;
import lombok.Getter;

/**
 * The foreach binding for the current array element.
 *
 **/
@Getter
public final class ArrayElementId extends Id {

    private final Word name;
    private final Id arrayId;
    private final Expr byteOffset;

    @Builder
    public ArrayElementId(Word name, Type type, int relativeAddress, SourcePosition sourcePosition,
                          Id arrayId, Expr byteOffset) {
        super(name, type, relativeAddress, sourcePosition);
        this.name = name;
        this.arrayId = arrayId;
        this.byteOffset = byteOffset;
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
