package com.keresman.inter.stmt;

import com.keresman.diagnostics.SourcePosition;
import com.keresman.diagnostics.UnenclosedBreakException;

import java.util.List;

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
    private final List<WindowClose> cleanups;

    /**
     * Creates a break bound to its enclosing loop.
     *
     * @param enclosingLoop innermost loop targeted by this break
     * @param sourcePosition source location of the {@code break} keyword
     * @throws UnenclosedBreakException if no enclosing loop was supplied
     */
    public Break(Stmt enclosingLoop, SourcePosition sourcePosition) {
        this(enclosingLoop, sourcePosition, List.of());
    }

    public Break(Stmt enclosingLoop, SourcePosition sourcePosition, List<WindowClose> cleanups) {
        super(sourcePosition);
        if (enclosingLoop == null || enclosingLoop == Stmt.NULL) {
            throw new UnenclosedBreakException(sourcePosition);
        }
        this.enclosingLoop = enclosingLoop;
        this.cleanups = List.copyOf(cleanups);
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
        cleanups.forEach(WindowClose::generate);
        emit("goto L" + enclosingLoop.after);
    }
}