package com.keresman.inter.stmt;

import com.keresman.inter.expr.Expr;
import com.keresman.symbols.Type;

public class While extends Stmt {
    //Implicitly initalized to null;
    Expr expr;
    Stmt stmt;

    public void init(Expr expr, Stmt stmt) {
        this.expr = expr;
        this.stmt = stmt;

        if (expr.type != Type.BOOL){
            error("Boolean expression is required in while, you dumb dumb");
        }
    }

    @Override
    public void generate(int b, int a) {
        after = a;      // save label a
        expr.jumping(0, a);

        int label = newLabel(); // label for statement
        emitLabel(label);
        stmt.generate(label, b);
        emit("goto L" + b);
    }
}
