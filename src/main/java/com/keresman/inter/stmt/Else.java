package com.keresman.inter.stmt;

import com.keresman.inter.expr.Expr;
import com.keresman.symbols.Type;

//Handles conditionals with else parts
public class Else extends Stmt {

    private final Expr expr;
    private final Stmt stmt1;
    private final Stmt stmt2;

    public Else(Expr expr, Stmt stmt1, Stmt stmt2) {
        this.expr = expr;
        this.stmt1 = stmt1;
        this.stmt2 = stmt2;

        if (expr.getType() != Type.BOOL){
            error("Boolean expression is required in if(bool) stmt1 else stmt2 construct, you dumb dumb");
        }
    }

    @Override
    public void generate(int b, int a) {
        int label1 = newLabel();    //Label for first statement
        int label2 = newLabel();    //Label for second statement

        expr.jumping(0, label2);    //Fallthrough to first statement on true

        emitLabel(label1);
        stmt1.generate(label1, a);
        emit("goto L " + a);

        emitLabel(label2);
        stmt2.generate(label2, a);
    }
}
