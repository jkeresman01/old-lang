package com.keresman.lexer;

import com.keresman.diagnostics.SourcePosition;
import com.keresman.types.Num;
import com.keresman.types.Real;
import com.keresman.types.Tag;
import com.keresman.types.Token;
import com.keresman.types.Type;
import com.keresman.types.Word;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.Reader;
import java.util.HashMap;
import java.util.Map;

/**
 * The lexical analyzer: turns a stream of characters into tokens.
 *
 * It recognizes the language's declaration, control-flow, window-hook, and
 * literal keywords; identifiers; integer and real numbers; and the
 * two-character operators {@code &&}, {@code ||}, {@code ==}, {@code !=},
 * {@code <=}, and {@code >=}. Single {@code &} and {@code |} are returned as
 * single-character tokens for bitwise operations. Other characters are also
 * returned as single-character tokens. Text from {@code ##} to the end of its
 * line is ignored. Identifiers are interned in a table, so every occurrence
 * of the same name yields the same {@link Word} object. That lets the symbol
 * table use tokens as map keys.
 *
 * The lexer always holds one character of lookahead and records the position
 * where each returned token begins.
 */
public class Lexer {

    private final Map<String, Word> words = new HashMap<>();
    private final Reader input;
    private int peek = ' ';
    private int line = 1;
    private int column = 0;

    private SourcePosition lastTokenPosition = new SourcePosition(1, 1);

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
        reserve(new Word(Tag.UNTIL, "until"));
        reserve(new Word(Tag.FOR, "for"));
        reserve(new Word(Tag.DO, "do"));
        reserve(new Word(Tag.BREAK, "break"));
        reserve(new Word(Tag.SWITCH, "switch"));
        reserve(new Word(Tag.COND, "cond"));
        reserve(new Word(Tag.CASE, "case"));
        reserve(new Word(Tag.DEFAULT, "default"));
        reserve(new Word(Tag.DOTIMES, "dotimes"));
        reserve(new Word(Tag.FOREACH, "foreach"));
        reserve(new Word(Tag.UNLESS, "unless"));
        reserve(new Word(Tag.FUNC, "func"));
        reserve(new Word(Tag.TYPECASE, "typecase"));
        reserve(new Word(Tag.TRY, "try"));
        reserve(new Word(Tag.RECOVER, "recover"));
        reserve(new Word(Tag.WARN, "warn"));
        reserve(new Word(Tag.ERROR, "error"));
        reserve(new Word(Tag.RETURN, "return"));
        reserve(new Word(Tag.WINDOW, "window"));
        reserve(new Word(Tag.OPEN, "open"));
        reserve(new Word(Tag.CLOSE, "close"));

        reserve(Word.TRUE);
        reserve(Word.FALSE);

        reserve(Type.INT);
        reserve(Type.FLOAT);
        reserve(Type.CHAR);
        reserve(Type.BOOL);
    }

    /** Returns the source location where the most recently scanned token began. */
    public SourcePosition getLastTokenPosition() {
        return lastTokenPosition;
    }

    /** Adds a reserved word to the identifier table. */
    private void reserve(Word word) {
        words.put(word.getLexeme(), word);
    }

    /** Reads one character and updates the one-based line and column counters. */
    private void readChar() throws IOException {
        peek = input.read();
        if (peek == '\n') {
            line++;
            column = 0;
        } else if (peek != Tag.EOF) {
            column++;
        }
    }

    /**
     * Returns the position of the current lookahead character.
     *
     * @return current one-based source position
     */
    public SourcePosition getPosition() {
        return new SourcePosition(line, Math.max(column, 1));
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
        SourcePosition tokenPosition;
        while (true) {
            skipWhitespaceAndNewLine();
            tokenPosition = getPosition();

            if (peek != '#') {
                break;
            }

            readChar();
            if (peek != '#') {
                lastTokenPosition = tokenPosition;
                return new Token('#');
            }

            while (peek != '\n' && peek != Tag.EOF) {
                readChar();
            }
        }

        Token token;
        switch (peek) {
            case '&': token = operator('&', '&', Word.AND); break;
            case '|': token = operator('|', '|', Word.OR); break;
            case '=': token = operator('=', '=', Word.EQ); break;
            case '!': token = operator('!', '=', Word.NE); break;
            case '<': token = operator('<', '=', Word.LE); break;
            case '>': token = operator('>', '=', Word.GE); break;
            case Tag.EOF: token = new Token(Tag.EOF); break;
            default:
                if (Character.isDigit(peek)) {
                    token = scanNumber();
                } else if (Character.isLetter(peek)) {
                    token = scanWord();
                } else {
                    token = new Token(peek);
                    peek = ' ';
                }
        }

        lastTokenPosition = tokenPosition;
        return token;
    }

    /** Advances past spaces, tabs, carriage returns, and line breaks. */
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

    /** Scans an integer or decimal literal beginning at the lookahead character. */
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

    /** Scans an identifier or returns its reserved-word token. */
    private Word scanWord() throws IOException {
        var builder = new StringBuilder();

        do {
            builder.append((char) peek);
            readChar();
        } while (Character.isLetterOrDigit(peek) || peek == '_');

        String lexeme = builder.toString();
        Word word = words.get(lexeme);

        if (word == null) {
            word = new Word(Tag.ID, lexeme);
            words.put(lexeme, word);
        }

        return word;
    }
}
