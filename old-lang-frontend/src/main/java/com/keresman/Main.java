package com.keresman;

import com.keresman.lexer.Lexer;
import com.keresman.parser.Parser;
import com.keresman.diagnostics.CompileException;

import java.io.PrintStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public class Main {

    /**
     * Reads source from standard input and writes intermediate code to a file.
     *
     * @param args optional output file path; defaults to {@code output.jir}
     * @throws IOException if source input cannot be read
     */
    public static void main(String[] args) throws IOException {
        if (args.length > 1) {
            System.err.println("usage: com.keresman.Main [output.jir] < source.old");
            return;
        }

        Path outputFile = args.length == 0 ? Path.of("output.jir") : Path.of(args[0]);
        PrintStream originalOut = System.out;
        try (PrintStream tacOutput = new PrintStream(
                Files.newOutputStream(outputFile), true, StandardCharsets.UTF_8)) {
            System.setOut(tacOutput);
            try {
                Lexer lexer = new Lexer();
                Parser parser = new Parser(lexer);
                parser.parse();
                System.out.println();
            } catch (CompileException exception) {
                System.err.println(exception.getMessage());
            }
            tacOutput.flush();
            if (tacOutput.checkError()) {
                throw new IOException("failed to write to write IR in the form of TAC to %s".formatted(outputFile));
            }
        } finally {
            System.setOut(originalOut);
        }
    }
}
