package com.keresman.inter.expr;

import com.keresman.lexer.Token;
import com.keresman.symbols.Type;

import java.util.Optional;

// Implements binary operators like '+' or '*'
public class Arith extends Op {

    public Expr expr1;
    public Expr expr2;

    public Arith(Token token, Expr expr1, Expr expr2) {
        super(token, null);

        this.expr1 = expr1;
        this.expr2 = expr2;

        //Check whether the two operands can be coerced to a common numeric type
        Optional<Type> typeOpt = Type.max(expr1.type, expr2.type);

        //AAAAAAAA, if they can be coerced to a common numeric type cool, otherwise report a type a error
        if (typeOpt.isPresent()) {
            type = typeOpt.get();
        } else {
            error("type error");
        }
    }

    @Override
    public Expr generate() {
       return new Arith(op, expr1.reduce(), expr2.reduce());
    }

    @Override
    public String toString() {
        return expr1.toString() + " " + op.toString() + " " + expr2.toString();
    }
}
