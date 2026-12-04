package com.keresman.inter.expr;

import com.keresman.diagnostics.SourcePosition;
import com.keresman.types.Word;
import com.keresman.types.Type;
import lombok.Getter;

/**
 * A declared variable (identifier) in the source program.
 *
 * An identifier is already a single address, so it uses the default generate
 * and reduce behavior inherited from Expr. Besides its name and type, it
 * records the relative address at which its storage is allocated.
 */
public class Id extends Expr {

    @Getter
    private final int relativeAddress;

    /**
     * Creates an identifier.
     *
     * @param name the word token holding the variable name
     * @param type the declared type of the variable
     * @param relativeAddress the relative address of the variable's storage
     * @throws IllegalArgumentException if relativeAddress is negative
     */
    public Id(Word name, Type type, int relativeAddress) {
        super(name, type);
        if (relativeAddress < 0) {
            throw new IllegalArgumentException("Negative address: " + relativeAddress);
        }
        this.relativeAddress = relativeAddress;
    }

    public Id(Word name, Type type, int relativeAddress, SourcePosition sourcePosition) {
        super(name, type, sourcePosition);
        if (relativeAddress < 0) {
            throw new IllegalArgumentException("Negative address: " + relativeAddress);
        }
        this.relativeAddress = relativeAddress;
    }
}