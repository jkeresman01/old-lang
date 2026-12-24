package com.keresman;

import com.keresman.ir.cfg.CfgBuilder;
import com.keresman.ir.text.IrFormatException;
import com.keresman.ir.text.IrPrinter;
import com.keresman.ir.text.IrReader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Middle end driver: three-address code in, basic blocks, optimized
 * three-address code out.
 *
 * java com.keresman.midleend.MiddleEnd [options] file.tac
 *
 *   --no-opt          only partition, do not optimize
 *   --blocks          print block headers and edges
 *   --trace           print the function to stderr after every pass that changed it
 */
public final class Main {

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
                usage();
            } else {
                file = arg;
            }
        }
        if (file == null) {
            usage();
        }

        try {
            IrReader.Program program = IrReader.read(Files.readAllLines(Path.of(file)));
            program.preamble().forEach(line -> System.out.println("\t" + line));

            Optimizer optimizer = Optimizer.optimize();
            for (LinearFunction linear : program.functions()) {
                IrFunction function = CfgBuilder.build(linear);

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
        } catch (IrFormatException | IllegalStateException e) {
            System.err.println("error: " + e.getMessage());
            System.exit(1);
        }
    }

    private static void usage() {
        System.err.println("usage: MiddleEnd [--no-opt] [--blocks] [--trace]  <file.tac>");
        System.exit(2);
    }
}
