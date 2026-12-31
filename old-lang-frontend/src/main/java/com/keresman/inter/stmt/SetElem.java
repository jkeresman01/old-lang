package com.keresman.inter.stmt;

import com.keresman.diagnostics.SourcePosition;
import com.keresman.inter.expr.Access;
import com.keresman.inter.expr.Expr;
import com.keresman.inter.expr.Id;
import com.keresman.types.Array;
import com.keresman.types.Type;
import com.keresman.types.TypeUtils;

import java.util.Optional;

/**
 * An assignment to an array element, for example a[i] = x.
 *
 * The array identifier and the index expression are taken from the access
 * node on the left side. The element type and the value type must be
 * compatible: either both numeric or both boolean, and neither may be an
 * array. Both the index and the value are reduced to single addresses, and
 * one three-address instruction is emitted, for example "a [ t1 ] = t2".
 */
public class SetElem extends Stmt {

    private final Id arrayId;
    private final Expr indexExpr;
    private final Expr value;

    /**
     * Creates an array-element assignment with its operator location.
     *
     * @param target array element receiving the value
     * @param value expression assigned to the element
     * @param sourcePosition location of the assignment operator
     */
    public SetElem(Access target, Expr value, SourcePosition sourcePosition) {
        super(sourcePosition);
        this.arrayId = target.getArrayId();
        this.indexExpr = target.getIndexExpr();
        this.value = value;

        if (!TypeUtils.isAssignable(target.getType(), value.getType())) {
            error("type error, element type: %s - value type: %s"
                    .formatted(target.getType(), value.getType()), sourcePosition);
        }
    }

    /** Creates a builder for an array-element assignment. */
    public static Builder builder() {
        return new Builder();
    }

    /** Fluent builder for the target access, assigned value, and source location. */
    public static final class Builder {
        private Access target;
        private Expr value;
        private SourcePosition sourcePosition;

        private Builder() {
        }

        public Builder target(Access target) {
            this.target = target;
            return this;
        }

        public Builder value(Expr value) {
            this.value = value;
            return this;
        }

        public Builder sourcePosition(SourcePosition sourcePosition) {
            this.sourcePosition = sourcePosition;
            return this;
        }

        /** Creates the assignment and performs its normal type validation. */
        public SetElem build() {
            return new SetElem(target, value, sourcePosition);
        }
    }

    /**
     * Emits the element assignment. The index and the value are reduced first,
     * which emits any code needed to compute them, and then the assignment
     * instruction is emitted.
     *
     * @param beginLabel label marking the beginning of this statement (unused)
     * @param afterLabel label marking the first instruction after this statement (unused)
     */
    @Override
    public void generate(int beginLabel, int afterLabel) {
        String indexAddress = indexExpr.reduce().toString();
        String valueAddress = value.reduce().toString();
        emit(arrayId + " [ " + indexAddress + " ] = " + valueAddress);
    }
}