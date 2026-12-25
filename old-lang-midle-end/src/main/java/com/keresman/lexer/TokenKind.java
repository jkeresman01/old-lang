package com.keresman.lexer;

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

    public String getDescription() {
        return description;
    }
}
