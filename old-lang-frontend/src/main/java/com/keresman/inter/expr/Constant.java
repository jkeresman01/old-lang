package com.keresman.inter.expr;

import com.keresman.diagnostics.SourcePosition;
import com.keresman.types.Num;
import com.keresman.types.Token;
import com.keresman.types.Word;
import com.keresman.types.Type;

/**
 * A literal value in the source program: an integer, a float, or one of the
 * boolean literals true and false.
 *
 * A constant is already a single address, so it uses the default generate and
 * reduce behavior inherited from Expr. When used as a condition it emits an
 * unconditional jump or nothing at all.
 *
 */
public class Constant extends Expr {

    public static final Constant TRUE = new Constant(Word.TRUE, Type.BOOL);
    public static final Constant FALSE = new Constant(Word.FALSE, Type.BOOL);

    /**
     * Creates a constant from a token.
     *
     * @param token the token holding the literal value
     * @param type the type of the literal
     */
    public Constant(Token token, Type type) {
        super(token, type);
    }

    /**
     * Creates a literal expression with its source location.
     *
     * @param token token containing the literal
     * @param type static type of the literal
     * @param sourcePosition location of the literal in source
     */
    public Constant(Token token, Type type, SourcePosition sourcePosition) {
        super(token, type, sourcePosition);
    }

    /**
     * Creates an integer constant with an associated source location.
     *
     * @param value integer value
     * @param sourcePosition location associated with the constant
     */
    public Constant(int value, SourcePosition sourcePosition) {
        super(new Num(value), Type.INT, sourcePosition);
    }

    /**
     * Emits jumping code for this constant used as a condition.
     *
     * The shared TRUE constant jumps unconditionally to trueLabel, and the
     * shared FALSE constant jumps unconditionally to falseLabel. If the
     * relevant label is FALLTHROUGH, or the constant is not a boolean
     * literal, nothing is emitted.
     *
     * @param trueLabel label to jump to if the condition is true, or FALLTHROUGH(0)
     * @param falseLabel label to jump to if the condition is false, or FALLTHROUGH(0)
     */
    @Override
    public void jumping(int trueLabel, int falseLabel) {
        if (this == TRUE && trueLabel != 0) {
            emit("goto L" + trueLabel);
        } else if (this == FALSE && falseLabel != 0) {
            emit("goto L" + falseLabel);
        }
    }
}