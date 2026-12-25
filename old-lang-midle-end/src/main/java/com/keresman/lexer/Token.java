package com.keresman.lexer;

public record Token(TokenKind kind, String lexeme, int column) {
}
