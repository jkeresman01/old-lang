package com.keresman.parser;

import com.keresman.lexer.Lexer;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.io.StringReader;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.TreeSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ValidProgramTests {

    @Test
    void program00CompilesCommentAndAssignments() throws IOException {
        // Given
        String given = """
                {
                    ## Variables and if nonsense
                    int a;
                    a = 20;
                    if(a <= 10) {
                        a = 10;
                    }
                    a = 30;
                }
                """;
        // When / Then
        assertGenerated(given, """
                L1:\ta = 20
                L3:\tiffalse a <= 10 goto L4
                L5:\ta = 10
                L4:\ta = 30
                L2:
                """);
    }

    @Test
    void program02CompilesArrayAccesses() throws IOException {
        // Given
        String given = """
                {
                    int [100] a;
                    a[1] = 1;
                    a[2] = 3;
                    a[3] = 4;
                    if(a[3] > 10) {
                        a[4] = 20;
                    }
                }
                """;
        // When / Then
        assertGenerated(given, """
                L1:\tt1 = 1 * 4
                \ta [ t1 ] = 1
                L3:\tt2 = 2 * 4
                \ta [ t2 ] = 3
                L4:\tt3 = 3 * 4
                \ta [ t3 ] = 4
                L5:\tt4 = 3 * 4
                \tt5 = a [ t4 ]
                \tiffalse t5 > 10 goto L2
                L6:\tt6 = 4 * 4
                \ta [ t6 ] = 20
                L2:
                """);
    }

    @Test
    void program04CompilesArithmeticExpressions() throws IOException {
        // Given
        String given = """
                {
                    int a;
                    int b;
                    int c;
                    int f;
                    b = 20;
                    c = 30;
                    a = a + 2;
                    a = a + 3;
                    a = a + 4;
                    a = b + 1;
                    c = 10 + b + a;
                    f = 20 + 10 + b + 1;
                }
                """;
        // When / Then
        assertGenerated(given, """
                L1:\tb = 20
                L3:\tc = 30
                L4:\ta = a + 2
                L5:\ta = a + 3
                L6:\ta = a + 4
                L7:\ta = b + 1
                L8:\tt1 = 10 + b
                \tc = t1 + a
                L9:\tt2 = 20 + 10
                \tt3 = t2 + b
                \tf = t3 + 1
                L2:
                """);
    }

    @Test
    void program09CompilesIfElse() throws IOException {
        // Given
        String given = """
                {
                    int a;
                    int b;
                    a = 10;
                    if(a == 10) {
                        b = 20;
                    } else {
                        b = 10;
                    }
                }
                """;
        // When / Then
        assertGenerated(given, """
                L1:\ta = 10
                L3:\tiffalse a == 10 goto L5
                L4:\tb = 20
                \tgoto L2
                L5:\tb = 10
                L2:
                """);
    }

    @Test
    void program14CompilesArrayForLoopAndUnderscoreName() throws IOException {
        // Given
        String given = """
                {
                    int i;
                    int sum;
                    int b;
                    int u_100;
                    int tada;
                    ## No can do currently
                    ## int a = 10;
                    float [200] floats;
                    i = 0;
                    sum = 0;
                    tada = 0;
                    tada = 12.34;
                    floats[0] = 20;
                    floats[1] = 21;
                    floats[2] = 22;
                    floats[3] = 23;
                    floats[-2] = 1000;
                    floats[-1] = 2000;
                    while(i < 10) {
                        if(i == 5) {
                            break;
                        }
                        sum = sum + i;
                        i = i + 1;
                    }
                }
                """;
        // When / Then
        assertGenerated(given, """
                L1:	i = 0
                L3:	sum = 0
                L4:	tada = 0
                L5:	tada = 12.34
                L6:	t1 = 0 * 8
                	floats [ t1 ] = 20
                L7:	t2 = 1 * 8
                	floats [ t2 ] = 21
                L8:	t3 = 2 * 8
                	floats [ t3 ] = 22
                L9:	t4 = 3 * 8
                	floats [ t4 ] = 23
                L10:	t5 = minus 2 * 8
                	floats [ t5 ] = 1000
                L11:	t6 = minus 1 * 8
                	floats [ t6 ] = 2000
                L12:	iffalse i < 10 goto L2
                L13:	iffalse i == 5 goto L14
                L15:	goto L2
                L14:	sum = sum + i
                L16:	i = i + 1
                	goto L12
                L2:""");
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

        Map<Integer, Integer> replacements = new java.util.HashMap<>();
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
