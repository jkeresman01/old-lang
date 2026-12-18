package com.keresman.parser;

import com.keresman.diagnostics.SyntaxException;
import com.keresman.diagnostics.UndeclaredSymbolException;
import com.keresman.diagnostics.UnenclosedBreakException;
import com.keresman.lexer.Lexer;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.StringReader;

import static org.junit.jupiter.api.Assertions.assertThrows;

class SyntaxErrorTests {

    @Test
    void program07RejectsUndeclaredIdentifier() throws IOException {
        // Given
        String given = """
                {
                    int a { a 10 }
                    int b { b 20 }
                    int c { c c + d }
                }
                """;
        // When / Then
        assertThrows(UndeclaredSymbolException.class, () -> parse(given));
    }


    @Test
    void program08RejectsMissingSemicolon() throws IOException {
        // Given
        String given = """
                {
                    int a;
                    int b;
                    a = 10;
                    b = 20;
                    b = 30
                    a = 10 + 1;
                }
                """;
        // When / Then
        assertThrows(SyntaxException.class, () -> parse(given));
    }

    @Test
    void program11RejectsUndeclaredIdentifierAfterComments() throws IOException {
        // Given
        String given = """
                {
                    int a { a 10 }
                    int b { b 20 + c }
                }
                """;
        // When / Then
        assertThrows(UndeclaredSymbolException.class, () -> parse(given));
    }

    @Test
    void program13RejectsBreakOutsideLoop() throws IOException {
        // Given
        String given = """
                {
                    int a { a 10 }
                    while{ true } {
                        if{ a == 10 } { break }
                    }
                    if { true } { break }
                }
                """;
        // When / Then
        assertThrows(UnenclosedBreakException.class, () -> parse(given));
    }
    private static void parse(String source) throws IOException {
        new Parser(new Lexer(new StringReader(source))).parse();
    }
}
