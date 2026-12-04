package com.keresman.inter.stmt;

import com.keresman.diagnostics.SourcePosition;
import com.keresman.diagnostics.UnenclosedBreakException;

/**
 * A break statement, which jumps out of the innermost enclosing loop.
 *
 * The target loop is captured when the node is constructed, from the
 * parser-maintained Stmt.ENCLOSING. A break outside any loop is a compile
 * error. At code generation time the break emits an unconditional jump to the
 * label placed after the enclosing statement.
 */
public class Break extends Stmt {

    private final Stmt enclosingLoop;

    /**
     * Creates a break statement bound to the innermost enclosing loop.
     *
     * The error is reported as soon as the break is parsed, not at code
     * generation time.
     */
    public Break() {
        if (Stmt.ENCLOSING == Stmt.NULL) {
            throw new UnenclosedBreakException(new SourcePosition(1, 1));
        }

        this.enclosingLoop = Stmt.ENCLOSING;
    }

    /**
     * Emits a jump to the first instruction after the enclosing loop.
     *
     * The after label is stored in the loop when the loop's own generate runs,
     * which happens before the body (and therefore this break) is generated.
     *
     * @param begin label marking the beginning of this statement (unused)
     * @param after label marking the first instruction after this statement (unused)
     */
    @Override
    public void generate(int begin, int after) {
        emit("goto L" + enclosingLoop.after);
    }
}