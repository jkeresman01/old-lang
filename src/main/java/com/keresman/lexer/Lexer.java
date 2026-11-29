package com.keresman.lexer;

import com.keresman.symbols.Type;
import com.keresman.types.*;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

public class Lexer {

    public static int line = 1;

    private final Map<String, Word> words = new HashMap<>();
    private char peek = ' ';

    private void reserve(Word word) {
        words.put(word.getLexeme(), word);
    }

    public Lexer() {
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

    //read char is used to read next input character into variable peek
    private void readChar() throws IOException {
        peek = (char)System.in.read();
    }

    private boolean readChar(char c) throws IOException {
        readChar();

        if (peek != c) {
            return false;
        }

        peek = ' ';
        return true;
    }

    public Token scan() throws IOException {
        for(;; readChar()) {
            if(peek == ' ' || peek == '\t') {
                continue;
            } else if (peek == '\n') {
                line = line + 1;
            } else break;
        }

        switch (peek) {
            case '&':
                if (readChar('&')) {
                    return Word.AND;
                }

                return new Token('&');
            case '|':
                if (readChar('|')) {
                    return Word.OR;
                }

                return new Token('|');
            case '=':
                if (readChar('=')) {
                    return Word.EQ;
                }

                return new Token('=');
            case '!':
                if (readChar('=')) {
                    return Word.NE;
                }

                return new Token('!');
            case '<':
                if (readChar('=')) {
                    return Word.LE;
                }

                return new Token('<');
            case '>':
                if (readChar('=')) {
                    return Word.GE;
                }

                return new Token('>');
        }

        if (Character.isDigit(peek)) {
            int v = 0;

            do {
                v = 10*v + Character.digit(peek, 10);
                readChar();
            } while (Character.isDigit(peek));

            if(peek != '.') return new Num(v);

            float x = v;
            float d = 10;

            for (;;) {
                readChar();
                if(!Character.isDigit(peek)) {
                    break;
                }

                x = x + Character.digit(peek, 10) / d;
                d = d * 10;
            }

            return new Real(x);
        }

        if (Character.isLetter(peek)) {
            var sb = new StringBuilder();

            do {
                sb.append(peek);
                readChar();
            } while (Character.isLetterOrDigit(peek));

            String lexeme = sb.toString();
            Word word = words.get(lexeme);

            if( word != null )  {
                return word;
            }

            word = new Word(Tag.ID, lexeme);
            words.put(lexeme, word);

            return word;
        }

        Token token = new Token(peek);
        peek = ' ';

        return token;
    }

}
