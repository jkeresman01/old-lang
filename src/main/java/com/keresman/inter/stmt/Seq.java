package com.keresman.inter.stmt;

public class Seq extends Stmt {

    private final Stmt firstStatement;
    private final Stmt secondStatement;

    public Seq(Stmt firstStatement, Stmt secondStatement) {
        this.firstStatement = firstStatement;
        this.secondStatement = secondStatement;
    }

    @Override
    public void generate(int b, int a) {
        if (firstStatement == Stmt.NULL) secondStatement.generate(b, a);
        else if (secondStatement == Stmt.NULL) firstStatement.generate(b, a);
        else {
            int label = newLabel();
            firstStatement.generate(b, label);
            emitLabel(label);
            secondStatement.generate(label, a);
        }
    }
}
