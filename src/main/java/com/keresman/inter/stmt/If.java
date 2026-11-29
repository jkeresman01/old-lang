package com.keresman.inter.stmt;

import com.keresman.inter.expr.Expr;
import com.keresman.symbols.Type;

// The If class builds a node for a statement if(E) S
// Fields expr and stmt hold the nodes for E and S respectively
public class If extends Stmt {
    private final Expr expr;
    private final Stmt stmt;

    public If(Expr expr, Stmt stmt) {
        this.expr = expr;
        this.stmt = stmt;

        if (expr.getType() != Type.BOOL){
            error("Boolean expression is required in if, you dumb dumb");
        }
    }

    @Override
    public void generate(int b, int a) {
        int label = newLabel(); //label for the code for stmt
        expr.jumping(0, a); // specifies that control musth fallthrough the code for expr if expr evaluates to true and must flow to label a otherwise
        emitLabel(label);
        stmt.generate(label, a);
    }
}
