package com.keresman.inter.stmt;

/**
 * A sequence of two statements executed one after the other.
 *
 * Longer sequences are built as nested Seq nodes. Empty statements
 * (Stmt.NULL) are skipped, so they add no labels or code.
 */
public class Seq extends Stmt {

    private final Stmt first;
    private final Stmt second;

    /**
     * Creates a sequence.
     *
     * @param first the statement executed first
     * @param second the statement executed after the first one
     */
    public Seq(Stmt first, Stmt second) {
        this.first = first;
        this.second = second;
    }

    /**
     * Emits code for the sequence. If one part is empty, the other part gets
     * the labels unchanged. Otherwise a new label is allocated for the
     * boundary between the two: the first statement's after label is that
     * label, and the second statement begins there.
     *
     * @param beginLabel label marking the beginning of the sequence
     * @param afterLabel label marking the first instruction after the sequence
     */
    @Override
    public void generate(int beginLabel, int afterLabel) {
        if (first == Stmt.NULL) {
            second.generate(beginLabel, afterLabel);
        } else if (second == Stmt.NULL) {
            first.generate(beginLabel, afterLabel);
        } else {
            int middleLabel = generateNewLabel();
            first.generate(beginLabel, middleLabel);
            emitLabel(middleLabel);
            second.generate(middleLabel, afterLabel);
        }
    }
}