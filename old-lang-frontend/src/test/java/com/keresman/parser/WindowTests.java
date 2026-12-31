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

class WindowTests {

    @Test
    void initializesFieldsAndClosesInstancesAtScopeExit() throws IOException {
        String output = compile("""
                window Counter {
                    int value
                    open() { value 0 }
                    close() { value value + 1 }
                }
                func main {
                    Counter counter {
                        { counter.value 10 }
                    }
                }
                """);

        assertTrue(output.contains("call Counter.open, 1"));
        assertTrue(output.contains("call Counter.close, 1"));
        assertTrue(output.contains("counter.value = 10"));
        assertTrue(output.contains("self.value = t"));
    }

    @Test
    void closesNestedWindowsInReverseOrder() throws IOException {
        String output = compile("""
                window Counter {
                    int value
                    open() { value 0 }
                    close() { value 1 }
                }
                func main {
                    Counter outer {
                        Counter inner { }
                    }
                }
                """);

        int innerClose = output.indexOf("call Counter.close, 1", output.indexOf("inner"));
        int outerClose = output.lastIndexOf("call Counter.close, 1");
        assertTrue(innerClose >= 0);
        assertTrue(outerClose > innerClose);
    }

    @Test
    void closesWindowBeforeBreakAndReturn() throws IOException {
        String breakOutput = compile("""
                window Counter {
                    int value
                    open() { value 0 }
                    close() { value 1 }
                }
                func main {
                    dowhile { true } {
                        Counter counter { break }
                    }
                }
                """);
        int closeBeforeBreak = breakOutput.indexOf("call Counter.close, 1");
        int breakJump = breakOutput.indexOf("goto L", closeBeforeBreak);
        assertTrue(closeBeforeBreak >= 0);
        assertTrue(breakJump > closeBeforeBreak);

        String returnOutput = compile("""
                window Counter {
                    int value
                    open() { value 0 }
                    close() { value 1 }
                }
                func run(): int {
                    Counter counter { return 7 }
                }
                func main { }
                """);
        int closeBeforeReturn = returnOutput.indexOf("call Counter.close, 1");
        int returnInstruction = returnOutput.indexOf("return 7", closeBeforeReturn);
        assertTrue(closeBeforeReturn >= 0);
        assertTrue(returnInstruction > closeBeforeReturn);
    }

    @Test
    void rejectsUnknownWindowFields() {
        String source = """
                window Counter {
                    int value
                    open() { value 0 }
                    close() { value 0 }
                }
                func main {
                    Counter counter { counter.missing 1 }
                }
                """;

        assertThrows(SyntaxException.class, () -> parse(source));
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
