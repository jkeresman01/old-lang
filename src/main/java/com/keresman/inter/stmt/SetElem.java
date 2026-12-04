package com.keresman.inter.stmt;

import com.keresman.diagnostics.SourcePosition;
import com.keresman.inter.expr.Access;
import com.keresman.inter.expr.Expr;
import com.keresman.inter.expr.Id;
import com.keresman.types.Array;
import com.keresman.types.Type;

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
     * Creates an element assignment and checks that the types are compatible.
     *
     * @param target the array access on the left side, such as a[i]
     * @param value the expression whose result is stored in the element
     */
    public SetElem(Access target, Expr value) {
        this(target, value, target.getSourcePosition());
    }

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

        if (check(target.getType(), value.getType()).isEmpty()) {
            error("type error, element type: %s - value type: %s"
                    .formatted(target.getType(), value.getType()), sourcePosition);
        }
    }

    /**
     * Checks whether a value of one type can be stored in an array element of
     * another. Arrays are never allowed, two numeric types are compatible,
     * and so are two identical types such as two booleans.
     *
     * @param elementType the type of the array element being assigned to
     * @param valueType the type of the expression being assigned
     * @return the value type if the assignment is allowed, otherwise an empty
     *         Optional
     */
    private Optional<Type> check(Type elementType, Type valueType) {
        if (elementType instanceof Array || valueType instanceof Array) {
            return Optional.empty();
        } else if (elementType == valueType) {
            return Optional.of(valueType);
        } else if (Type.isNumeric(elementType) && Type.isNumeric(valueType)) {
            return Optional.of(valueType);
        } else {
            return Optional.empty();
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