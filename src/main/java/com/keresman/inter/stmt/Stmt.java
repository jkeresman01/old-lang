package com.keresman.inter.stmt;

import com.keresman.inter.Node;

public class Stmt extends Node {

    public static Stmt NULL = new Stmt();
    public static Stmt ENCLOSING = Stmt.NULL;

    int after = 0;

    public void generate(int b, int a) {
    }

}
