package com.keresman.parser;

import com.keresman.diagnostics.TypeException;
import com.keresman.diagnostics.UndeclaredSymbolException;
import com.keresman.lexer.Lexer;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.io.StringReader;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RecoverTests {

    @Test
    void emitsRecoverableHandlerAndFatalErrorInstructions() throws IOException {
        String output = compile("""
                func parse(int x): int {
                    unless { x >= 0 } { warn 1 }
                    return x * 2
                }
                func main {
                    int total
                    try {
                        total total + { parse -1 }
                    } recover {
                        unless { it == 1 } { error it }
                        total 0
                    }
                }
                """);

        assertEquals(1, count(output, "push_recover L"));
        assertEquals(1, count(output, "raise recoverable 1"));
        assertTrue(output.contains("it = recover_code"));
        assertTrue(output.contains("halt error it"));
        assertTrue(output.contains("pop_recover"));
    }

    @Test
    void recoveryBindingIsScopedToRecoverBlock() {
        assertThrows(UndeclaredSymbolException.class, () -> parse("""
                func main {
                    try { } recover { }
                    int value { value it }
                }
                """));
    }

    @Test
    void warningAndErrorCodesMustBeIntegers() {
        assertThrows(TypeException.class, () -> parse("func main { warn 1.5 }"));
        assertThrows(TypeException.class, () -> parse("func main { error 1.5 }"));
    }

    @Test
    void breakPopsHandlerScopesItExits() throws IOException {
        String output = compile("""
                func main {
                    while { true } {
                        try { break } recover { }
                    }
                }
                """);

        assertEquals(2, count(output, "pop_recover"));
    }

    private static void parse(String source) throws IOException {
        new Parser(new Lexer(new StringReader(source))).parse();
    }

    private static String compile(String source) throws IOException {
        PrintStream originalOut = System.out;
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        try (PrintStream capturedOut = new PrintStream(output)) {
            System.setOut(capturedOut);
            parse(source);
        } finally {
            System.setOut(originalOut);
        }
        return output.toString(StandardCharsets.UTF_8);
    }

    private static int count(String text, String value) {
        return (text.length() - text.replace(value, "").length()) / value.length();
    }
}
