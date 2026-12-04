package com.keresman.lexer;

import com.keresman.types.*;
import com.keresman.diagnostics.SourcePosition;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.Reader;
import java.util.HashMap;
import java.util.Map;

/**
 * The lexical analyzer: turns a stream of characters into tokens.
 *
 * It recognizes the reserved words (if, else, while, do, break, true, false
 * and the basic type names), identifiers, integer and real numbers, the
 * two-character operators &&, ||, ==, !=, <= and >=, and falls back to a
 * single-character token for anything else. Identifiers are interned in a
 * table, so every occurrence of the same name yields the same Word object.
 * That is what lets the symbol table use tokens as map keys.
 *
 * The lexer always holds one character of lookahead. The current source line
 * is kept in the static line field, which Node reads when a node is created.
 */
public class Lexer {

    private final Map<String, Word> words = new HashMap<>();
    private final Reader input;
    private int peek = ' ';
    private int line = 1;
    private int column = 1;

    /**
     * Creates a lexer that reads from standard input.
     */
    public Lexer() {
        this(new BufferedReader(new InputStreamReader(System.in)));
    }

    /**
     * Creates a lexer that reads from the given source and registers the
     * reserved words.
     *
     * @param input the character source to tokenize
     */
    public Lexer(Reader input) {
        this.input = input;

        reserve(new Word(Tag.IF, "if"));
        reserve(new Word(Tag.ELSE, "else"));
        reserve(new Word(Tag.WHILE, "while"));
        reserve(new Word(Tag.DO, "do"));
        reserve(new Word(Tag.BREAK, "break"));

        reserve(Word.TRUE);
        reserve(Word.FALSE);

        reserve(Type.INT);
        reserve(Type.FLOAT);
        reserve(Type.CHAR);
        reserve(Type.BOOL);
    }

    private void reserve(Word word) {
        words.put(word.getLexeme(), word);
    }

    private void readChar() throws IOException {
        peek = input.read();
        if (peek == '\n') {
            line++;
            column = 1;
        } else if (peek != Tag.EOF) {
            column++;
        }
    }

    public SourcePosition getPosition() {
        return new SourcePosition(line, column);
    }

    /**
     * Reads the next character and tests it against an expected one. If it
     * matches, it is consumed. If not, it stays in peek as lookahead.
     *
     * @param expected the character that completes a two-character operator
     * @return true if the next character was the expected one
     */
    private boolean readIfNext(char expected) throws IOException {
        readChar();

        if (peek != expected) {
            return false;
        }

        peek = ' ';
        return true;
    }

    /**
     * Returns the two-character operator if the next character completes it,
     * otherwise the single-character token for the first character.
     */
    private Token operator(char first, char second, Word twoCharToken) throws IOException {
        return readIfNext(second) ? twoCharToken : new Token(first);
    }

    /**
     * Reads and returns the next token. Whitespace is skipped and newlines
     * advance the line counter. At the end of input it keeps returning a
     * token whose tag is -1.
     *
     * @return the next token
     * @throws IOException if the input cannot be read
     */
    public Token scan() throws IOException {
        skipWhitespaceAndNewLine();

        switch (peek) {
            case '&': return operator('&', '&', Word.AND);
            case '|': return operator('|', '|', Word.OR);
            case '=': return operator('=', '=', Word.EQ);
            case '!': return operator('!', '=', Word.NE);
            case '<': return operator('<', '=', Word.LE);
            case '>': return operator('>', '=', Word.GE);
            case Tag.EOF: return new Token(Tag.EOF);
        }

        if (Character.isDigit(peek)) {
            return scanNumber();
        }

        if (Character.isLetter(peek)) {
            return scanWord();
        }

        Token token = new Token(peek);
        peek = ' ';

        return token;
    }

    private void skipWhitespaceAndNewLine() throws IOException {
        for (;; readChar()) {
            if (peek == ' ' || peek == '\t' || peek == '\r') {
                continue;
            } else if (peek == '\n') {
                continue;
            } else {
                break;
            }
        }
    }

    private Token scanNumber() throws IOException {
        int integerPart = 0;

        do {
            integerPart = 10 * integerPart + Character.digit(peek, 10);
            readChar();
        } while (Character.isDigit(peek));

        if (peek != '.') {
            return new Num(integerPart);
        }

        float value = integerPart;
        float divisor = 10;

        for (;;) {
            readChar();
            if (!Character.isDigit(peek)) {
                break;
            }

            value = value + Character.digit(peek, 10) / divisor;
            divisor = divisor * 10;
        }

        return new Real(value);
    }

    private Word scanWord() throws IOException {
        var builder = new StringBuilder();

        do {
            builder.append((char) peek);
            readChar();
        } while (Character.isLetterOrDigit(peek));

        String lexeme = builder.toString();
        Word word = words.get(lexeme);

        if (word == null) {
            word = new Word(Tag.ID, lexeme);
            words.put(lexeme, word);
        }

        return word;
    }
}