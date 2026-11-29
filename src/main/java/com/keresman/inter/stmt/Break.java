package com.keresman.inter.stmt;

public class Break extends Stmt{
    private final Stmt stmt;

    public Break() {
        if (Stmt.ENCLOSING == Stmt.NULL) {
            error("Unenclosed break");
        }

        this.stmt = Stmt.ENCLOSING;
    }

    @Override
    public void generate(int b, int a) {
        emit("goto L" + stmt.after);
    }
}
