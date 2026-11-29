package com.keresman.inter.expr;

import com.keresman.lexer.Token;
import com.keresman.symbols.Type;

//One operand counterpart to Arith
public class Unary extends Expr {

    public Expr expr;

    public Unary(Token token, Expr expr) {
        super(token, null);
        this.expr = expr;
        this.type = Type.max(Type.INT, expr.type);

        if (type == null) {
            error("type error");
        }
    }

    public Expr generate() {
        return new Unary(op, expr.reduce());
    }

    @Override
    public String toString() {
        return op.toString() + " " + expr.toString();
    }
}
