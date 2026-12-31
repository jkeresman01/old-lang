package com.keresman.inter.expr;

import com.keresman.diagnostics.SourcePosition;
import com.keresman.types.Word;
import com.keresman.types.Type;

/**
 * A declared variable (identifier) in the source program.
 *
 * An identifier is already a single address, so it uses the default generate
 * and reduce behavior inherited from Expr. Besides its name and type, it
 * records the relative address at which its storage is allocated.
 */
public class Id extends Expr {

    private final int relativeAddress;

    /**
     * Creates an identifier expression at the location of this source use.
     *
     * @param name token naming the identifier
     * @param type declared type
     * @param relativeAddress relative storage address
     * @param sourcePosition location of this identifier occurrence
     */
    public Id(Word name, Type type, int relativeAddress, SourcePosition sourcePosition) {
        super(name, type, sourcePosition);
        if (relativeAddress < 0) {
            throw new IllegalArgumentException("Negative address: " + relativeAddress);
        }
        this.relativeAddress = relativeAddress;
    }

    /** Returns this identifier's relative storage address. */
    public int getRelativeAddress() {
        return relativeAddress;
    }
}