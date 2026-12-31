package com.keresman.lexer;

/**
 * A TAC token and its one-based source column.
 *
 * @param kind token category
 * @param lexeme exact source text for the token
 * @param column one-based starting column
 */
public record Token(TokenKind kind, String lexeme, int column) {
}
