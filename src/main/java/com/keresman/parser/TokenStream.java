package com.keresman.parser;

import com.keresman.diagnostics.SourcePosition;
import com.keresman.diagnostics.SyntaxException;
import com.keresman.lexer.Lexer;
import com.keresman.types.Tag;
import com.keresman.types.Token;
import com.keresman.types.Word;

import java.io.IOException;

/**
 * The parser's view of the lexer: one token of lookahead plus the helpers
 * every sub-parser needs to consume tokens and report errors.
 */
final class TokenStream {

    private final Lexer lexer;
    private Token lookahead;
    private SourcePosition lookaheadPosition;

    /**
     * Creates a stream and reads the first token.
     *
     * @param lexer the token source
     * @throws IOException if the first token cannot be read
     */
    TokenStream(Lexer lexer) throws IOException {
        this.lexer = lexer;
        move();
    }

    /** Returns the current token without consuming it. */
    Token lookahead() {
        return lookahead;
    }

    /** Returns the tag of the current token. */
    int tag() {
        return lookahead.getTag();
    }

    /** Tests whether the current token has {@code tag}. */
    boolean is(int tag) {
        return lookahead.getTag() == tag;
    }

    /** Returns the source position of the current token. */
    SourcePosition position() {
        return lookaheadPosition;
    }

    /** Consumes the current token by scanning its successor. */
    void move() throws IOException {
        lookahead = lexer.scan();
        lookaheadPosition = lexer.getLastTokenPosition();
    }

    /**
     * Consumes the lookahead token if it has the expected tag, otherwise
     * reports a syntax error.
     */
    void match(int tag) throws IOException {
        if (is(tag)) {
            move();
        } else {
            error("syntax error, expected tag %s but found %s"
                    .formatted(String.valueOf((char) tag), lookahead));
        }
    }

    /** Consumes an identifier and returns it. */
    Word matchId() throws IOException {
        Token token = lookahead;
        match(Tag.ID);
        return (Word) token;
    }

    /** Consumes a semicolon if one is present. */
    void acceptSemicolon() throws IOException {
        if (is(';')) {
            move();
        }
    }

    /** Builds an exception at the current position, for use as {@code throw syntaxError(...)}. */
    SyntaxException syntaxError(String message) {
        return new SyntaxException(lookaheadPosition, message);
    }

    /**
     * Aborts parsing with a message that includes the current line.
     *
     * @throws SyntaxException always
     */
    void error(String message) {
        throw syntaxError(message);
    }

    /** Returns the lexeme of a word token. */
    static String lexeme(Token token) {
        return ((Word) token).getLexeme();
    }
}