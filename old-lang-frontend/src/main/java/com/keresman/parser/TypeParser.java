package com.keresman.parser;

import com.keresman.types.Array;
import com.keresman.types.Num;
import com.keresman.types.Tag;
import com.keresman.types.Token;
import com.keresman.types.Type;

import java.io.IOException;

/**
 * Parses types: {@code (basic | windowName) dims?}.
 */
final class TypeParser {

    private final TokenStream in;
    private final ParseContext ctx;

    /** Creates a type parser using the current module's window type table. */
    TypeParser(TokenStream in, ParseContext ctx) {
        this.in = in;
        this.ctx = ctx;
    }

    /** Returns whether the lookahead can begin a built-in or window type. */
    boolean startsType() {
        return in.is(Tag.BASIC) || ctx.isWindowTypeName(in.getLookahead());
    }

    /** Parses a built-in or declared window type, including array dimensions. */
    Type type() throws IOException {
        Type base;
        if (in.is(Tag.BASIC)) {
            base = (Type) in.getLookahead();
        } else if (ctx.isWindowTypeName(in.getLookahead())) {
            base = ctx.windowTypes.get(TokenStream.toLexeme(in.getLookahead()));
        } else {
            throw in.syntaxError("expected a type but found " + in.getLookahead());
        }
        in.move();

        return in.is('[') ? dimensions(base) : base;
    }

    /**
     * Builds an array type from one or more dimensions. For int[2][3] the
     * result is an array of 2 arrays of 3 ints.
     */
    private Type dimensions(Type elementType) throws IOException {
        in.match('[');
        Token size = in.getLookahead();
        in.match(Tag.NUM);
        in.match(']');

        Type inner = in.is('[') ? dimensions(elementType) : elementType;
        return new Array(((Num) size).getValue(), inner);
    }
}