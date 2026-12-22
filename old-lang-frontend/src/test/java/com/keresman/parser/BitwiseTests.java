package com.keresman.parser;

import com.keresman.diagnostics.TypeException;
import com.keresman.lexer.Lexer;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.io.StringReader;
import java.nio.charset.StandardCharsets;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BitwiseTests {

    @Test
    void compilesBitwiseAndAndOrWithAndPrecedence() throws IOException {
        String output = compile("""
                func main {
                    int a { a 0 }
                    int b { b 0 }
                    int c { c 0 }
                    { b a & 15 }
                    { b 16 | 8 }
                    { b a | b & c }
                }
                """);

        assertTrue(output.contains("b = a & 15"));
        assertTrue(output.contains("b = 16 | 8"));
        assertTrue(Pattern.compile("(?m)\\b(t\\d+) = b & c\\R\\s*b = a \\| \\1\\b")
                .matcher(output)
                .find());
    }

    @Test
    void rejectsFloatingPointOperands() {
        assertThrows(TypeException.class, () -> parse("""
                func main {
                    float value { value 1.0 }
                    int result
                    { result value & 15 }
                }
                """));
    }

    private static void parse(String source) throws IOException {
        new Parser(new Lexer(new StringReader(source))).parse();
    }

    private static synchronized String compile(String source) throws IOException {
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
}
