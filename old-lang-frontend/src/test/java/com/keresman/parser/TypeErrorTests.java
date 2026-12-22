package com.keresman.parser;

import com.keresman.diagnostics.TypeException;
import com.keresman.lexer.Lexer;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.StringReader;

import static org.junit.jupiter.api.Assertions.assertThrows;

class TypeErrorTests {

    @Test
    void program06RejectsIntegerAssignedToBoolean() {
        // Given
        String given = """
                func main {
                    bool isRandom { isRandom false }
                    isRandom true
                    isRandom 5
                }
                """;
        // When / Then
        assertThrows(TypeException.class, () -> parse(given));
    }

    @Test
    void program10RejectsIntegerAssignedToBoolean() {
        // Given
        String given = """
                func main {
                    bool isTrue { isTrue 10 }
                }
                """;
        // When / Then
        assertThrows(TypeException.class, () -> parse(given));
    }

    private static void parse(String source) throws IOException {
        new Parser(new Lexer(new StringReader(source))).parse();
    }
}
