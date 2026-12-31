package com.keresman.io;

import com.keresman.ir.Instr;
import com.keresman.ir.Nop;
import com.keresman.lexer.IrLexer;
import com.keresman.parser.IrParser;
import com.keresman.parser.LinearFunction;
import com.keresman.parser.IrFormatException;

import java.util.ArrayList;
import java.util.List;

/**
 * Reads the compiler's textual three-address code into {@link Instr}
 * objects. The work is done by {@link IrLexer} (characters to tokens) and
 * {@link IrParser} (tokens to instructions); this class only decides which
 * lines belong to which function.
 *
 * <p>{@code function NAME:} opens a function and {@code end NAME} closes it;
 * either may follow labels on the same line, and labels may stand on their
 * own line. Lines outside functions, such as the initial {@code call main, 0},
 * are returned untouched as the preamble. {@code //} starts a comment.
 */
public final class IrReader {

    /**
     * Parsed TAC preamble and functions.
     *
     * @param preamble lines before the first function
     * @param functions parsed function bodies
     */
    public record Program(List<String> preamble, List<LinearFunction> functions) {
    }

    private IrReader() {
    }

    /**
     * Parses TAC lines into an optional preamble and named functions.
     *
     * @param lines input lines, in source order
     * @return the parsed program
     * @throws IrFormatException if a function, label, or instruction is malformed
     */
    public static Program read(List<String> lines) {
        List<String> preamble = new ArrayList<>();
        List<LinearFunction> functions = new ArrayList<>();

        String name = null;
        List<LinearFunction.Line> code = null;
        List<String> pending = new ArrayList<>();

        for (int i = 0; i < lines.size(); i++) {
            String text = lines.get(i);
            IrParser parser = new IrParser(text, i + 1);

            if (parser.atEnd()) {
                continue;
            }

            if (parser.atFunctionHeader()) {
                if (code != null) {
                    throw parser.errorAtStart("function " + name + " has no 'end'");
                }
                name = parser.functionHeader();
                code = new ArrayList<>();
                pending.clear();
                continue;
            }

            if (code == null) {
                preamble.add(text.strip());
                continue;
            }

            pending.addAll(parser.labels());
            if (parser.atEnd()) {
                continue; // labels on their own line belong to the next instruction
            }

            if (parser.atEndMarker()) {
                parser.endMarker(name);
                if (!pending.isEmpty()) {
                    code.add(new LinearFunction.Line(List.copyOf(pending), new Nop()));
                    pending.clear();
                }
                functions.add(new LinearFunction(name, code));
                code = null;
                continue;
            }

            code.add(new LinearFunction.Line(List.copyOf(pending), parser.instr()));
            pending.clear();
        }

        if (code != null) {
            throw new IrFormatException(lines.size(), "function " + name + " has no 'end'");
        }
        return new Program(preamble, functions);
    }
}
