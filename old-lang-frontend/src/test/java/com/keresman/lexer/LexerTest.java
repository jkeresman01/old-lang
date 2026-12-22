package com.keresman.lexer;

import com.keresman.diagnostics.SourcePosition;
import com.keresman.types.Tag;
import com.keresman.types.Token;
import com.keresman.types.Word;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.StringReader;

import static org.junit.jupiter.api.Assertions.assertEquals;

class LexerTest {

    @Test
    void scansIdentifiersContainingUnderscoresAndDigits() throws IOException {
        Lexer lexer = new Lexer(new StringReader("aaaaaa_1000"));

        Token token = lexer.scan();

        assertEquals(Tag.ID, token.getTag());
        assertEquals("aaaaaa_1000", ((Word) token).getLexeme());
        assertEquals(new SourcePosition(1, 1), lexer.getLastTokenPosition());
    }

    @Test
    void skipsLineCommentsAndKeepsFollowingTokenPosition() throws IOException {
        Lexer lexer = new Lexer(new StringReader("## comment\n  value"));

        Token token = lexer.scan();

        assertEquals(Tag.ID, token.getTag());
        assertEquals("value", ((Word) token).getLexeme());
        assertEquals(new SourcePosition(2, 3), lexer.getLastTokenPosition());
    }

    @Test
    void distinguishesBitwiseAndFromLogicalAnd() throws IOException {
        Lexer lexer = new Lexer(new StringReader("& && | ||"));

        assertEquals('&', lexer.scan().getTag());
        assertEquals(Tag.AND, lexer.scan().getTag());
        assertEquals('|', lexer.scan().getTag());
        assertEquals(Tag.OR, lexer.scan().getTag());
    }
}
