package com.keresman.lexer;

/** Token categories recognized by {@link IrLexer}. */
public enum TokenKind {
    IDENT("an identifier"),
    INT("an integer"),
    FLOAT("a number"),
    COLON("':'"),
    COMMA("','"),
    EQUALS("'='"),
    LBRACKET("'['"),
    RBRACKET("']'"),
    BANG("'!'"),
    OP("an operator"),
    NEWLINE("end of line"),
    ERROR("an unexpected character");

    private final String description;

    TokenKind(String description) {
        this.description = description;
    }

    /** Returns a human-readable name used in parse diagnostics. */
    public String getDescription() {
        return description;
    }
}
