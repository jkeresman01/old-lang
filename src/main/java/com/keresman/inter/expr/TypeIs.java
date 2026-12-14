package com.keresman.inter.expr;

import com.keresman.diagnostics.SourcePosition;
import com.keresman.types.Tag;
import com.keresman.types.Type;
import com.keresman.types.Word;

/**
 * Tests whether a tagged value contains a payload of a particular type.
 */
public final class TypeIs extends Expr {

    private final Expr value;
    private final Type testedType;

    public TypeIs(Expr value, Type testedType, SourcePosition sourcePosition) {
        super(new Word(Tag.TYPECASE, "is"), Type.BOOL, sourcePosition);
        this.value = value;
        this.testedType = testedType;
    }

    @Override
    public void jumping(int trueLabel, int falseLabel) {
        emitJumps(value + ".tag == " + testedType, trueLabel, falseLabel);
    }
}
