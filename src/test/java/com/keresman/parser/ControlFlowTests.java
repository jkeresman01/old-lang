package com.keresman.parser;

import com.keresman.lexer.Lexer;
import com.keresman.diagnostics.SyntaxException;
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
import static org.junit.jupiter.api.Assertions.assertThrows;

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
    void bracedSyntaxCompilesGuardedSwitch() throws IOException {
        String given = """
                {
                    int a
                    { a 10 }
                    {
                        switch
                        { { a >= 10 } { a 21 } }
                        { { a >= 20 } { a 11 } }
                        { { a >= 30 } { a 21 } }
                        { { a >= 40 } { a 31 } }
                        { { default } { a 31 } }
                    }
                }
                """;

        assertGenerated(given, """
                L1:\ta = 10
                L3:\tiffalse a >= 10 goto L5
                L4:\ta = 21
                \tgoto L2
                L5:\tiffalse a >= 20 goto L7
                L6:\ta = 11
                \tgoto L2
                L7:\tiffalse a >= 30 goto L9
                L8:\ta = 21
                \tgoto L2
                L9:\tiffalse a >= 40 goto L11
                L10:\ta = 31
                \tgoto L2
                L11:\ta = 31
                L2:
                """);
    }

    @Test
    void program03CompilesNestedLoopsAndArrayAccesses() throws IOException {
        // Given
        String given = """
                {
                    int i; int j; float v; float x; float[100] a;
                    while(true) {
                        do i = i + 1; while( a[i] < v);
                        do j = j - 1; while( a[j] > v);
                        if( i >= j ) break;
                        x = a[i];
                        a[i] = a[j];
                        a[j] = x;
                    }
                }
                """;
        // When / Then
        assertGenerated(given, """
                L1:L3:\ti = i + 1
                L5:\tt1 = i * 8
                \tt2 = a [ t1 ]
                \tif t2 < v goto L3
                L4:\tj = j - 1
                L7:\tt3 = j * 8
                \tt4 = a [ t3 ]
                \tif t4 > v goto L4
                L6:\tiffalse i >= j goto L8
                L9:\tgoto L2
                L8:\tt5 = i * 8
                \tx = a [ t5 ]
                L10:\tt6 = i * 8
                \tt7 = j * 8
                \tt8 = a [ t7 ]
                \ta [ t6 ] = t8
                L11:\tt9 = j * 8
                \ta [ t9 ] = x
                \tgoto L1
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
                            break;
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

    @Test
    void forStatementsAreRejected() throws IOException {
        assertThrows(SyntaxException.class,
                () -> parse("{ int i; for(i = 0; i < 10; i = i + 1) { } }"));
    }

    @Test
    void parenthesizedLispBlocksAreRejected() throws IOException {
        assertThrows(SyntaxException.class, () -> parse("(block (int a))"));
    }

    @Test
    void bracedConditionsAndDotimesCompile() throws IOException {
        String given = """
                {
                    int a
                    { a 0 }
                    if { a == 0 } { a 1 } else { a 2 }
                    while { a < 2 } { a a + 1 }
                    do { a a - 1 } while { a > 1 }
                    dotimes { int i 2 } { a a + i }
                }
                """;

        assertGenerated(given, """
                L1:\ta = 0
                L3:\tiffalse a == 0 goto L5
                L4:\ta = 1
                \tgoto L6
                L5:\ta = 2
                L6:L7:\tiffalse a < 2 goto L8
                L9:\ta = a + 1
                \tgoto L7
                L8:L10:\ta = a - 1
                L11:\tif a > 1 goto L10
                L12:\tt1 = 0
                L14:\tiffalse t1 < 2 goto L13
                L15:\ta = a + t1
                \tt1 = t1 + 1
                \tgoto L14
                L13:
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
