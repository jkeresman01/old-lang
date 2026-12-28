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
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ForeachTests {

    @Test
    void iteratesOverArrayElementsAndWritesBackChanges() throws IOException {
        String output = compile("""
                func main {
                    int[3] arr {
                        dotimes { 3 } { arr[it] it + 1 }
                        foreach { arr } { it it + 1 }
                    }
                }
                """);

        assertTrue(Pattern.compile("(?m)if t\\d+ < 12 goto L\\d+").matcher(output).find());
        assertTrue(Pattern.compile("(?m)\\b(t\\d+) = arr \\[ (t\\d+) \\]\\R\\s*(t\\d+) = \\1 \\+ 1\\R\\s*arr \\[ \\2 \\] = \\3\\b")
                .matcher(output)
                .find());
        assertTrue(Pattern.compile("(?m)t\\d+ = t\\d+ \\+ 4").matcher(output).find());
    }

    @Test
    void rejectsNonArraySources() {
        assertThrows(TypeException.class, () -> parse("""
                func main {
                    int value
                    foreach { value } { }
                }
                """));
    }

    @Test
    void scopesTheElementBindingToTheLoopBody() {
        assertThrows(UndeclaredSymbolException.class, () -> parse("""
                func main {
                    int[2] arr
                    foreach { arr } { it 1 }
                    it 1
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
