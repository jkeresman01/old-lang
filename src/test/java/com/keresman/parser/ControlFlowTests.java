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
    void program12CompilesForLoopClauseVariations() throws IOException {
        // Given
        String given = """
                {
                    int i;
                    int b;
                    b = 10;
                    for(i = 0; i <= 10; i = i + 1) {
                        b = b + i;
                    }
                    i = 0;
                    for(;i < 10; ) {
                        i = i + 10;
                    }
                    i = 1;
                    for(;; i = i + 1) {
                        if(i < 10) {
                            break;
                        }
                    }
                    b = 20;
                    for(;;){
                        b = b - 2;
                        if(b <= 1) {
                            break;
                        }
                    }
                }
                """;
        // When / Then
        assertGenerated(given, """
                L1:\tb = 10
                L3:\ti = 0
                L5:\tiffalse i <= 10 goto L4
                L6:\tb = b + i
                L7:\ti = i + 1
                \tgoto L5
                L4:\ti = 0
                L8:\tiffalse i < 10 goto L9
                L10:\ti = i + 10
                \tgoto L8
                L9:\ti = 1
                L11:L13:\tiffalse i < 10 goto L14
                L15:\tgoto L12
                L14:\ti = i + 1
                \tgoto L11
                L12:\tb = 20
                L16:L17:\tb = b - 2
                L18:\tiffalse b <= 1 goto L16
                L19:\tgoto L2
                \tgoto L16
                L2:
                """);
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
