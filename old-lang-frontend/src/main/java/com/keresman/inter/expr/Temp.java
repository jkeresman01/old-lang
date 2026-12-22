package com.keresman.inter.expr;

import com.keresman.types.Type;
import com.keresman.types.Word;

/**
 * A compiler-generated temporary variable in three-address code.
 *
 * Temporaries hold the intermediate results of composite expressions, for
 * example the t1 in "t1 = a + b". Each instance gets a unique number from a
 * global counter and prints as t followed by that number.
 */
public final class Temp extends Expr {

    private static int count = 0;

    private final int number;

    /**
     * Creates a new temporary with the next available number.
     *
     * @param type the type of the value the temporary will hold
     */
    public Temp(Type type) {
        super(Word.TEMP, type);
        this.number = ++count;
    }

    /**
     * Returns the name of this temporary as it appears in emitted code.
     *
     * @return "t" followed by this temporary's number, for example "t3"
     */
    @Override
    public String toString() {
        return "t" + number;
    }
}