package com.keresman.lexer;

import com.keresman.inter.expr.Expr;
import com.keresman.inter.stmt.Stmt;
import com.keresman.symbols.Type;

//Handles conditionals with else parts
public class Else extends Stmt {

    Expr expr;
    Stmt stmt1;
    Stmt stmt2;

    public Else(Expr expr, Stmt stmt1, Stmt stmt2) {
        this.expr = expr;
        this.stmt1 = stmt1;
        this.stmt2 = stmt2;

        if (expr.type != Type.BOOL){
            error("Boolean expression is required in if, you dumb dumb");
        }
    }

    @Override
    public void generate(int b, int a) {
        int label1 = newLabel();    //Label for statement 1
        int label2 = newLabel();    //Label for statement 2

        expr.jumping(0, label2);    //Fallthrough to statement 1 on true

        emitLabel(label1);
        stmt1.generate(label1, a);
        emit("goto L " + a);

        emitLabel(label2);
        stmt2.generate(label2, a);
    }
}
