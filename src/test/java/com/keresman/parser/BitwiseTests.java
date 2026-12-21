package com.keresman.parser;

import com.keresman.lexer.Lexer;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.io.StringReader;
import java.nio.charset.StandardCharsets;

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
        assertTrue(output.contains("t1 = b & c"));
        assertTrue(output.contains("b = a | t1"));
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
