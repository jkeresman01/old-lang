package com.keresman.inter;

import com.keresman.diagnostics.SourcePosition;
import com.keresman.diagnostics.TypeException;

/**
 * Base class for all nodes of the intermediate-representation tree
 * (expressions, statements, etc.).
 *
 * Provides three services to subclasses: error reporting tagged with the
 * source line the node was created on, generation of unique jump labels,
 * and emission of three-address code to standard output.
 */
public class Node {

    protected static final int FALLTHROUGH = 0;

    private final SourcePosition sourcePosition;
    private static int labels = 0;

    protected Node() {
        this(new SourcePosition(1, 1));
    }

    protected Node(SourcePosition sourcePosition) {
        this.sourcePosition = sourcePosition;
    }

    public SourcePosition getSourcePosition() {
        return sourcePosition;
    }

    /**
     * Aborts compilation with a message that includes the source line.
     *
     * @param error human-readable description of the problem
     * @throws TypeException always
     */
    public void error(String error) {
        error(error, sourcePosition);
    }

    public void error(String error, SourcePosition position) {
        throw new TypeException(position, error);
    }

    /**
     * Allocates a fresh label number.
     *
     * @return a unique positive integer (1, 2, 3, ...)
     */
    public int generateNewLabel() {
        return ++labels;
    }

    /**
     * Prints a label definition such as L3:. No newline is written,
     * so the next call to emit lands on the same line.
     *
     * @param label label number obtained from newLabel
     */
    public void emitLabel(int label) {
        System.out.print("L" + label + ":");
    }

    /**
     * Prints one instruction, indented with a tab and terminated by a newline.
     *
     * @param instructions the instruction text, for example "t1 = a + b"
     */
    public void emit(String instructions) {
        System.out.println("\t" + instructions);
    }
}