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
                    int a;
                    int b;
                    a = 10;
                    b = 20;
                    c = 30;
                    a = 10 + 1;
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
                    int a;
                    int b;
                    bool isTrue;
                    a = 30;
                    ## Syntax error
                    ## if(a > 10 {
                    ##    b = 30;
                    ## }
                    ## Type error
                    ## if(b > isTrue) {
                    ##    b = 10;
                    ## }
                    ## Type error
                    ## if(b > 24) {
                    ##    b = true;
                    ## }
                    ## Undeclared variable
                    c = 20;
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
                    int a;
                    a = 10;
                    while(true) {
                        if(a == 10) {
                            break;
                        }
                    }
                    ## Syntax error
                    ## if(true {
                    ##   a = 20;
                    ## }
                    ## Unenclosed break, line 17
                    ## { break; }
                    ## Unenclosed break, line 20
                    ## if(true) { break; }
                    for(;;) {
                        break;
                    }
                    ## Unenclosed break, line 29
                    if(true) {
                        break;
                    }
                }
                """;
        // When / Then
        assertThrows(UnenclosedBreakException.class, () -> parse(given));
    }

    @Test
    void program15RejectsNegativeArrayDimension() throws IOException {
        // Given
        String given = """
                {
                    ## This shit
                    float[10000] tada;
                    tada = 200;
                    tada = 2001;
                    ## Syntax error
                    float[-2000] tada;
                }
                """;
        // When / Then
        assertThrows(SyntaxException.class, () -> parse(given));
    }

    private static void parse(String source) throws IOException {
        new Parser(new Lexer(new StringReader(source))).parse();
    }
}
