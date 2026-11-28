package com.keresman.inter.stmt;

import com.keresman.inter.expr.Expr;
import com.keresman.symbols.Type;

public class Do extends Stmt {
    //Implicitly initialized to null
    Expr expr;
    Stmt stmt;

    public void init(Expr expr, Stmt stmt) {
        this.expr = expr;
        this.stmt = stmt;

        if (expr.type != Type.BOOL){
            error("Boolean expression is required in do, you dumb dumb");
        }
    }

    @Override
    public void generate(int b, int a) {
        after = a;      // save label a
        expr.jumping(0, a);

        int label = newLabel(); // label for expr
        stmt.generate(label, b);
        emitLabel(label);
        expr.jumping(b, 0);
    }
}
