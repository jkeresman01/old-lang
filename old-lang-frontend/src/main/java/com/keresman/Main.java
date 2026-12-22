package com.keresman;

import com.keresman.lexer.Lexer;
import com.keresman.parser.Parser;
import com.keresman.diagnostics.CompileException;

import java.io.IOException;

/**
 * Command-line entry point for the compiler.
 */
public class Main {
    /**
     * Reads source from standard input, parses it, and emits intermediate code.
     *
     * @param args command-line arguments; this compiler does not currently use them
     * @throws IOException if source input cannot be read
     */
    public static void main(String[] args) throws IOException {
        try {
            Lexer lexer = new Lexer();
            Parser parser = new Parser(lexer);
            parser.parse();
            System.out.println();
        } catch (CompileException exception) {
            System.err.println(exception.getMessage());
        }
      }
}
