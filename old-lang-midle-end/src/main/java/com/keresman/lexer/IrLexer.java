package com.keresman.lexer;

import java.util.ArrayList;
import java.util.List;

/** Tokenizes one line of the textual TAC format. */
public final class IrLexer {

    private IrLexer() {
    }

    /**
     * Converts a line into tokens, including a trailing end-of-line token.
     *
     * @param line source line
     * @return tokens with one-based source columns
     */
    public static List<Token> lex(String line) {
        List<Token> tokens = new ArrayList<>();
        int n = line.length();
        int i = 0;

        while (i < n) {
            char c = line.charAt(i);

            if (c == ' ' || c == '\t' || c == '\r') {
                i++;
            } else if (c == '/' && i + 1 < n && line.charAt(i + 1) == '/') {
                break;
            } else if (isIdentifier(c)) {
                int end = i + 1;
                while (end < n && isIdentPart(line.charAt(end))) {
                    end++;
                }
                tokens.add(new Token(TokenKind.IDENT, line.substring(i, end), i + 1));
                i = end;
            } else if (isDigit(c)) {
                i = number(line, i, tokens);
            } else {
                i = punctuation(line, i, tokens);
            }
        }

        tokens.add(new Token(TokenKind.NEWLINE, "", n + 1));
        return tokens;
    }

    /** INT, or FLOAT when there is a fraction (with an optional exponent). */
    private static int number(String line, int start, List<Token> tokens) {
        int n = line.length();
        int i = skipDigits(line, start);
        boolean isFloat = false;

        if (i + 1 < n && line.charAt(i) == '.' && isDigit(line.charAt(i + 1))) {
            isFloat = true;
            i = skipDigits(line, i + 1);

            if (i < n && (line.charAt(i) == 'e' || line.charAt(i) == 'E')) {
                int j = i + 1;
                if (j < n && (line.charAt(j) == '+' || line.charAt(j) == '-')) {
                    j++;
                }
                if (j < n && isDigit(line.charAt(j))) {
                    i = skipDigits(line, j);
                }
            }
        }

        if (i < n && isIdentPart(line.charAt(i))) {
            int end = i;
            while (end < n && isIdentPart(line.charAt(end))) {
                end++;
            }
            tokens.add(new Token(TokenKind.ERROR, line.substring(start, end), start + 1));
            return end;
        }

        tokens.add(new Token(isFloat ? TokenKind.FLOAT : TokenKind.INT, line.substring(start, i), start + 1));
        return i;
    }

    private static int punctuation(String line, int i, List<Token> tokens) {
        char c = line.charAt(i);
        boolean followedByEquals = i + 1 < line.length() && line.charAt(i + 1) == '=';
        int column = i + 1;

        switch (c) {
            case ':' -> tokens.add(new Token(TokenKind.COLON, ":", column));
            case ',' -> tokens.add(new Token(TokenKind.COMMA, ",", column));
            case '[' -> tokens.add(new Token(TokenKind.LBRACKET, "[", column));
            case ']' -> tokens.add(new Token(TokenKind.RBRACKET, "]", column));
            case '+', '-', '*', '/' -> tokens.add(new Token(TokenKind.OP, String.valueOf(c), column));
            case '=', '!', '<', '>' -> {
                if (followedByEquals) {
                    tokens.add(new Token(TokenKind.OP, c + "=", column));
                    return i + 2;
                }
                TokenKind kind = c == '=' ? TokenKind.EQUALS : c == '!' ? TokenKind.BANG : TokenKind.OP;
                tokens.add(new Token(kind, String.valueOf(c), column));
            }
            default -> tokens.add(new Token(TokenKind.ERROR, String.valueOf(c), column));
        }
        return i + 1;
    }

    private static int skipDigits(String line, int i) {
        while (i < line.length() && isDigit(line.charAt(i))) {
            i++;
        }
        return i;
    }

    private static boolean isDigit(char c) {
        return c >= '0' && c <= '9';
    }

    private static boolean isIdentifier(char c) {
        return (c >= 'a' && c <= 'z') || (c >= 'A' && c <= 'Z') || c == '_';
    }

    private static boolean isIdentPart(char c) {
        return isIdentifier(c) || isDigit(c);
    }
}
