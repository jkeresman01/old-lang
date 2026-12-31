package com.keresman.inter.expr;

import com.keresman.inter.Node;
import com.keresman.diagnostics.SourcePosition;
import com.keresman.types.Token;
import com.keresman.types.Type;

/**
 * Base class for all expression nodes in the intermediate-representation tree.
 *
 * An expression has an operator token and a type. Subclasses override generate,
 * reduce and jumping to produce three-address code. The default behavior treats
 * the expression as already being a single address (a constant or identifier).
 */
public class Expr extends Node {

    Token op;

    Type type;

    /**
     * Creates an expression.
     *
     * @param token the operator or operand token this node represents
     * @param type the static type of the expression
     */
    Expr(Token token, Type type) {
        this.op = token;
        this.type = type;
    }

    /** Returns the operator or token represented by this expression. */
    public Token getOp() {
        return op;
    }

    /** Returns the static type of this expression. */
    public Type getType() {
        return type;
    }

    /** Creates an expression associated with a source location. */
    Expr(Token token, Type type, SourcePosition sourcePosition) {
        super(sourcePosition);
        this.op = token;
        this.type = type;
    }

    /**
     * Returns a term that can appear on the right side of a three-address
     * instruction. Subclasses that need a temporary override this to emit the
     * computation and return the temporary.
     *
     * @return the term representing this expression; by default, this node itself
     */
    public Expr generate() {
        return this;
    }

    /**
     * Reduces this expression to a single address (a constant, an identifier
     * or a temporary). Subclasses override this to emit code for composite
     * expressions.
     *
     * @return the reduced expression; by default, this node itself
     */
    public Expr reduce() {
        return this;
    }

    /**
     * Emits jumping code for this expression when it is used as a boolean
     * condition. The default implementation tests the expression's textual form.
     *
     * @param t label to jump to if the condition is true, or 0 to fall through
     * @param f label to jump to if the condition is false, or 0 to fall through
     */
    public void jumping(int t, int f) {
        emitJumps(toString(), t, f);
    }

    /**
     * Emits the conditional and unconditional jumps for a test.
     *
     * If both labels are given, emits a conditional jump to the true label
     * followed by an unconditional jump to the false label. If only one label
     * is given, emits a single conditional jump and lets the other outcome
     * fall through. If neither is given, emits nothing.
     *
     * @param test the textual form of the condition being tested
     * @param t label to jump to if the test is true, or 0 to fall through
     * @param f label to jump to if the test is false, or 0 to fall through
     */
    public void emitJumps(String test, int t, int f) {
        if ( t != 0 && f != 0 ) {
            emit("if " + test + " goto L" + t);
            emit("goto L" + f);
        } else if( t != 0 ) {
            emit("if " + test + " goto L" + t);
        } else if( f != 0 ) {
            emit("iffalse " + test + " goto L" + f);
        } else ; // Nothing since both t and f fallthrough
    }

    /**
     * Returns the textual form of this expression, which is the text of its
     * operator token. This is the string used in emitted instructions.
     *
     * @return the operator token as a string
     */
    @Override
    public String toString() {
        return op.toString();
    }
}