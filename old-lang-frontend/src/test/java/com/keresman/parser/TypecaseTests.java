package com.keresman.parser;

import com.keresman.lexer.Lexer;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.io.StringReader;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TypecaseTests {

    @Test
    void evaluatesValueOnceAndUnwrapsIntoArmBindings() throws IOException {
        String output = compile("""
                func make(): int { return 7 }
                func main {
                    int total
                    typecase { { make } }
                        { { int n } { total total + n } }
                        { { default } { total 0 } }
                }
                """);

        assertEquals(1, count(output, "call make, 0"));
        assertTrue(output.contains("t"));
        assertTrue(output.contains("== int"));
        assertTrue(output.contains("unwrap("));
        assertTrue(output.contains("total = total + n"));
    }

    private static int count(String text, String value) {
        return (text.length() - text.replace(value, "").length()) / value.length();
    }

    private static String compile(String source) throws IOException {
        PrintStream originalOut = System.out;
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        try (PrintStream capturedOut = new PrintStream(output)) {
            System.setOut(capturedOut);
            new Parser(new Lexer(new StringReader(source))).parse();
        } finally {
            System.setOut(originalOut);
        }
        return output.toString(StandardCharsets.UTF_8);
    }
}
