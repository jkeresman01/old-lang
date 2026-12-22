package com.keresman.inter.stmt;

import com.keresman.diagnostics.SourcePosition;
import com.keresman.inter.Node;

/**
 * Base class for all statement nodes in the intermediate-representation tree.
 *
 * A statement generates three-address code for its own body and is given the
 * labels at which it begins and ends. The default implementation emits
 * nothing, so subclasses only override generate when they have code to emit.
 */
public abstract class Stmt extends Node {

    /** Creates a statement with the default source location. */
    protected Stmt() {
        super();
    }

    /**
     * Creates a statement associated with a source location.
     *
     * @param sourcePosition position used for diagnostics from this statement
     */
    protected Stmt(SourcePosition sourcePosition) {
        super(sourcePosition);
    }

    /**
     * Shared empty statement, used wherever the grammar allows a missing
     * statement (for example an if without an else, or an empty block).
     */
    public static final Stmt NULL = new EmptyStmt();

    /**
     * The innermost enclosing loop or switch statement while parsing, so that
     * a break statement knows where to jump. Set back to NULL when no
     * enclosing statement exists.
     */
    public static Stmt ENCLOSING = Stmt.NULL;

    int after = 0;

    /**
     * Generates code for this statement.
     *
     * @param b label marking the beginning of this statement's code
     * @param a label marking the first instruction after this statement
     */
    public abstract void generate(int b, int a);

    private static final class EmptyStmt extends Stmt {
        @Override
        public void generate(int b, int a) {

        }
    }
}