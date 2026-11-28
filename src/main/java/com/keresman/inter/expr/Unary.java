package com.keresman.inter.expr;

import java.util.Optional;
import com.keresman.lexer.Token;
import com.keresman.symbols.Type;

//One operand counterpart to Arith
public class Unary extends Expr {

    public Expr expr;

    public Unary(Token token, Expr expr) {
        super(token, null);
        this.expr = expr;

        Optional<Type> typeOpt = Type.max(Type.INT, expr.type);

        //AAAAAAAA, buts
        if (typeOpt.isPresent()) {
            type = typeOpt.get();
        } else {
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
