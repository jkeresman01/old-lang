package com.keresman.inter.stmt;

public class Seq extends Stmt {

    Stmt stmt1;
    Stmt stmt2;

    public Seq(Stmt stmt1, Stmt stmt2) {
        this.stmt1 = stmt1;
        this.stmt2 = stmt2;
    }

    @Override
    public void generate(int b, int a) {
        if (stmt1 == Stmt.NULL) stmt2.generate(b, a);
        else if (stmt2 == Stmt.NULL) stmt1.generate(b, a);
        else {
            int label = newLabel();
            stmt1.generate(b, label);
            emitLabel(label);
            stmt2.generate(label, a);
        }
    }
}
