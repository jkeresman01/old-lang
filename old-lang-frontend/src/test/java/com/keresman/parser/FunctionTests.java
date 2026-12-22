package com.keresman.parser;

import com.keresman.diagnostics.SyntaxException;
import com.keresman.lexer.Lexer;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.io.StringReader;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FunctionTests {

    @Test
    void compilesNamedFunctionsAndPrefixCalls() throws IOException {
        String source = """
                    func add(int left, int right): int { return left + right }
                    func main {
                        int total
                        { total { add 20 22 } }
                    }
                """;

        String output = compile(source);
        assertTrue(output.contains("call main, 0"));
        assertTrue(output.contains("function add:"));
        assertTrue(output.contains("left = arg 0"));
        assertTrue(output.contains("right = arg 1"));
        assertTrue(output.contains("param 20"));
        assertTrue(output.contains("param 22"));
        assertTrue(output.contains("call add, 2"));
        assertTrue(output.contains("return t"));
    }

    @Test
    void rejectsCallsWithWrongArity() {
        String source = """
                func add(int left): int { return left }
                func main { int total { total { add } } }
                """;

        assertThrows(SyntaxException.class, () -> parse(source));
    }

    @Test
    void rejectsUnknownFunctions() {
        String source = """
                func main { int total { total { missing } } }
                """;

        assertThrows(SyntaxException.class, () -> parse(source));
    }

    @Test
    void rejectsReturnOutsideFunction() {
        assertThrows(SyntaxException.class, () -> parse("{ return }"));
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
