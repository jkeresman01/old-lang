package com.keresman.inter.expr;

import com.keresman.types.Tag;
import com.keresman.types.Word;
import com.keresman.symbols.Type;

public class Access extends Op{

    private final Id array;
    private final Expr index;

    public Access(Id array, Expr index, Type type) {
        super(new Word(Tag.INDEX, "[]"), type);
        this.array = array;
        this.index = index;
    }

    @Override
    public Expr generate() {
        return new Access(array, index.reduce(), type);
    }

    @Override
    public void jumping(int t, int f) {
        emitJumps(reduce().toString(), t, f);
    }

    @Override
    public String toString() {
        return array.toString() + " [ " + index.toString() + " ]";
    }

    public Id getArray() {
        return array;
    }

    public Expr getIndex() {
        return index;
    }
}
