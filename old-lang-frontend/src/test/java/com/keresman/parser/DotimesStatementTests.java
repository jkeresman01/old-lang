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
import java.util.HashMap;
import java.util.Map;
import java.util.TreeSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.assertThrows;

class DotimesStatementTests {

    @Test
    void rejectsNonIntegerIterator() throws IOException {
        // Given
        String given = """
                {
                    dotimes { float i 3 } { }
                }
                """;

        // When / Then
        assertThrows(TypeException.class, () -> parse(given));
    }

    @Test
    void rejectsNonIntegerCount() throws IOException {
        // Given
        String given = """
                {
                    dotimes { int i 3.5 } { }
                }
                """;

        // When / Then
        assertThrows(TypeException.class, () -> parse(given));
    }

    @Test
    void iteratorIsScopedToTheLoopBody() throws IOException {
        // Given
        String given = """
                {
                    dotimes { int i 1 } { }
                    i = 0;
                }
                """;

        // When / Then
        assertThrows(UndeclaredSymbolException.class, () -> parse(given));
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
