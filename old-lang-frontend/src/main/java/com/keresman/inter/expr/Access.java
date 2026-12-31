package com.keresman.inter.expr;

import com.keresman.diagnostics.SourcePosition;
import com.keresman.types.Tag;
import com.keresman.types.Word;
import com.keresman.types.Type;

/**
 * An array element access such as a[i].
 *
 * The node holds the array identifier and the index expression, and its type
 * is the type of a single element. Used both as an operand (reading a[i]) and
 * as the target of an assignment (writing a[i]).
 */
public class Access extends Op {

    private static final Word INDEX_OPERATOR = new Word(Tag.INDEX, "[]");

    private final Id arrayId;
    private final Expr indexExpr;

    /**
     * Creates an array access at a specific source location.
     *
     * @param arrayId array variable being accessed
     * @param indexExpr expression computing the element offset
     * @param elementType type of the selected element
     * @param sourcePosition location of this access in source
     */
    public Access(Id arrayId, Expr indexExpr, Type elementType, SourcePosition sourcePosition) {
        super(INDEX_OPERATOR, elementType, sourcePosition);
        this.arrayId = arrayId;
        this.indexExpr = indexExpr;
    }

    /** Returns the array identifier being accessed. */
    public Id getArrayId() {
        return arrayId;
    }

    /** Returns the expression that computes the accessed element's offset. */
    public Expr getIndexExpr() {
        return indexExpr;
    }

    /**
     * Returns an access whose index has been reduced to a single address, so
     * the result can appear directly in a three-address instruction.
     *
     * @return a new access node with a reduced index
     */
    @Override
    public Expr generate() {
        return new Access(arrayId, indexExpr.reduce(), type, getSourcePosition());
    }

    /**
     * Emits jumping code for this access when it is used as a boolean
     * condition, for example a boolean array element in an if.
     *
     * @param trueLabel label to jump to if the element is true, or FALLTHROUGH
     * @param falseLabel label to jump to if the element is false, or FALLTHROUGH
     */
    @Override
    public void jumping(int trueLabel, int falseLabel) {
        emitJumps(reduce().toString(), trueLabel, falseLabel);
    }

    /**
     * Returns the access in source-like form, for example "a [ i ]".
     *
     * @return the array name followed by the index in brackets
     */
    @Override
    public String toString() {
        return arrayId + " [ " + indexExpr + " ]";
    }
}