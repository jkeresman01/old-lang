package com.keresman;

import com.keresman.cfg.ControlFlowGraph;
import com.keresman.cfg.ControlFlowGraphBuilder;
import com.keresman.io.IrPrinter;
import com.keresman.io.IrReader;
import com.keresman.optimizer.Optimizer;
import com.keresman.parser.IrFormatException;
import com.keresman.parser.LinearFunction;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Middle end driver: three-address code in, basic blocks, optimized
 * three-address code out.
 *
 * java com.keresman.Main [options] file.tac
 *
 *   --no-opt          only partition, do not optimize
 *   --blocks          print block headers and edges
 *   --trace           print the function to stderr after every pass that changed it
 */
public class Main {

    /**
     * Reads TAC, optionally optimizes each function, and writes TAC to stdout.
     *
     * @param args flags followed by the input file path
     * @throws IOException if the input file cannot be read
     */
    public static void main(String[] args) throws IOException {
        boolean optimize = true;
        boolean showBlocks = false;
        boolean trace = false;
        String file = null;

        for (String arg : args) {
            if (arg.equals("--no-opt")) {
                optimize = false;
            } else if (arg.equals("--blocks")) {
                showBlocks = true;
            } else if (arg.equals("--trace")) {
                trace = true;
            } else if (arg.startsWith("--") || file != null) {
                showUsage();
            } else {
                file = arg;
            }
        }
        if (file == null) {
            showUsage();
        }

        try {
            IrReader.Program program = IrReader.read(Files.readAllLines(Path.of(file)));
            program.preamble().forEach(line -> System.out.println("\t" + line));

            Optimizer optimizer = Optimizer.optimize();
            for (LinearFunction linear : program.functions()) {
                ControlFlowGraph function = ControlFlowGraphBuilder.build(linear);

                if (optimize) {
                    Optimizer.Listener listener = trace
                            ? (pass, f) -> {
                        System.err.println("; after " + pass + " in " + f.name);
                        IrPrinter.print(f, false, System.err);
                    }
                            : null;
                    optimizer.run(function, listener);
                }
                IrPrinter.print(function, showBlocks, System.out);
            }
        } catch (IrFormatException e) {
            System.err.println(e.format(file));
            System.exit(1);
        } catch (IllegalStateException e) {
            System.err.println(file + ": error: " + e.getMessage());
            System.exit(1);
        }
    }

    private static void showUsage() {
        System.err.println("usage: MiddleEnd [--no-opt] [--blocks] [--trace] [--globals=a,b] <file.tac>");
        System.exit(2);
    }
}
