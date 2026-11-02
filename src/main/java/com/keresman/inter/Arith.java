package com.keresman.inter;

import java.util.Optional;
import com.keresman.symbols.Type;
import com.keresman.lexer.Token;

public class Arith extends Op {

    public Expr expr1;
    public Expr expr2;

    public Arith(Token token, Expr expr1, Expr expr2) {
        super(token, null);

        this.expr1 = expr1;
        this.expr2 = expr2;

        Optional<Type> typeOpt = Type.max(expr1.type, expr2.type);

        //AAAAAAAA, but 
        if (typeOpt.isPresent()) {
            type = typeOpt.get();
        } else {
            error("type error");
        }
    }
}
