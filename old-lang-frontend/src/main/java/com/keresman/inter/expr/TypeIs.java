package com.keresman.inter.expr;

import com.keresman.diagnostics.SourcePosition;
import com.keresman.types.Tag;
import com.keresman.types.Type;
import com.keresman.types.Word;

/**
 * Tests whether a tagged value contains a payload of a particular type.
 * The generated conditional compares the value's runtime tag with the
 * requested type name.
 */
public final class TypeIs extends Expr {

    private final Expr value;
    private final Type testedType;

    /**
     * Creates a runtime tag test.
     *
     * @param value tagged value to inspect
     * @param testedType payload type to test for
     * @param sourcePosition location of the type in the source arm
     */
    public TypeIs(Expr value, Type testedType, SourcePosition sourcePosition) {
        super(new Word(Tag.TYPECASE, "is"), Type.BOOL, sourcePosition);
        this.value = value;
        this.testedType = testedType;
    }

    /**
     * Emits a conditional jump based on the value's runtime tag.
     */
    @Override
    public void jumping(int trueLabel, int falseLabel) {
        emitJumps(value + ".tag == " + testedType, trueLabel, falseLabel);
    }

    @Override
    public String toString() {
        return "typeis(" + value + ", " + testedType + ")";
    }
}
