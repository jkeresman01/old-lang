package com.keresman.parser;

import com.keresman.lexer.Lexer;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.io.StringReader;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import java.util.TreeSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ControlFlowTests {

    @Test
    void program01CompilesWhileLoop() throws IOException {
        // Given
        String given = """
                {
                    int x;
                    x = 0;
                    while (x < 10) x = x + 1;
                }
                """;
        // When / Then
        assertGenerated(given, """
                L1:\tx = 0
                L3:\tiffalse x < 10 goto L2
                L4:\tx = x + 1
                \tgoto L3
                L2:
                """);
    }

    @Test
    void program05CompilesBreakInsideWhile() throws IOException {
        // Given
        String given = """
                {
                    int a;
                    while(true) {
                        a = a + 1;
                        if(a >= 10) {
                            break
                        }
                    }
                }
                """;
        // When / Then
        assertGenerated(given, """
                L1:L3:\ta = a + 1
                L4:\tiffalse a >= 10 goto L1
                L5:\tgoto L2
                \tgoto L1
                L2:
                """);
    }

   private static void parse(String source) throws IOException {
        new Parser(new Lexer(new StringReader(source))).parse();
    }

    private static synchronized void assertGenerated(String source, String expected) throws IOException {
        PrintStream originalOut = System.out;
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        try (PrintStream capturedOut = new PrintStream(output)) {
            System.setOut(capturedOut);
            new Parser(new Lexer(new StringReader(source))).parse();
        } finally {
            System.setOut(originalOut);
        }
        assertEquals(expected.stripTrailing(), canonicalize(output.toString(StandardCharsets.UTF_8)).stripTrailing());
    }

    private static String canonicalize(String output) {
        return canonicalize(canonicalize(output, "L"), "t");
    }

    private static String canonicalize(String output, String prefix) {
        Pattern pattern = Pattern.compile("\\b" + prefix + "(\\d+)\\b");
        Matcher matcher = pattern.matcher(output);
        TreeSet<Integer> numbers = new TreeSet<>();
        while (matcher.find()) {
            numbers.add(Integer.parseInt(matcher.group(1)));
        }

        Map<Integer, Integer> replacements = new HashMap<>();
        int next = 1;
        for (int number : numbers) {
            replacements.put(number, next++);
        }

        matcher.reset();
        StringBuffer result = new StringBuffer();
        while (matcher.find()) {
            String replacement = prefix + replacements.get(Integer.parseInt(matcher.group(1)));
            matcher.appendReplacement(result, Matcher.quoteReplacement(replacement));
        }
        matcher.appendTail(result);
        return result.toString();
    }
}
