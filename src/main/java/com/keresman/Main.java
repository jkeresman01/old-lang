package com.keresman;

import com.keresman.lexer.Lexer;
import com.keresman.parser.Parser;

import java.io.IOException;

public class Main {
    public static void main(String[] args) throws IOException {
        Lexer lexer = new Lexer();
        Parser parser = new Parser(lexer);
        parser.parse();
        System.out.println();
    }
}
