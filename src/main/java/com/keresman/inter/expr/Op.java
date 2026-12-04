
package com.keresman.inter.expr;

import com.keresman.diagnostics.SourcePosition;
import com.keresman.types.Type;
import com.keresman.types.Token;

/**
 * Base class for operator expressions such as arithmetic operators and array
 * accesses.
 *
 * An operator expression is not a single address, so it must be reduced
 * before it can be used as an operand. Subclasses implement generate to build
 * a version of themselves whose operands are single addresses, and this class
 * supplies reduce, which stores that result in a new temporary.
 */
public class Op extends Expr {

    /**
     * Creates an operator expression.
     *
     * @param token the operator token
     * @param type the type of the expression's result
     */
    public Op(Token token, Type type) {
        super(token, type);
    }

    public Op(Token token, Type type, SourcePosition sourcePosition) {
        super(token, type, sourcePosition);
    }

    /**
     * Reduces this expression to a single address. Generates the simplified
     * expression, emits an instruction that assigns it to a new temporary
     * (for example t1 = a + b), and returns the temporary.
     *
     * @return the temporary holding the value of this expression
     */
    @Override
    public Expr reduce() {
        Expr simplified = generate();
        Temp temp = new Temp(type);
        emit(temp + " = " + simplified);
        return temp;
    }
}