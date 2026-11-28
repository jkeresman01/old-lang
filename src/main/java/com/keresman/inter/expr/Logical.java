package com.keresman.inter.expr;

import java.util.Optional;

import com.keresman.lexer.Token;
import com.keresman.symbols.Type;

//Provides some common functionally for logical OR|AND|NOT
// expr1 and expr2 are operands of the logical operator
public class Logical extends Expr {

    public Expr expr1;
    public Expr expr2;

    public Logical(Token token, Expr expr1, Expr expr2) {
        super(token, null);

        this.expr1 = expr1;
        this.expr2 = expr2;

        //AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA
        Optional<Type> t = check(expr1.type, expr2.type);

        if(t.isEmpty()) {
            error("Type error");
        } else {
            type = t.get();
        }
    }

    public Optional<Type> check(Type t1, Type t2) {
        if (t1 == Type.BOOL && t2 == Type.BOOL) {
            return Optional.of(Type.BOOL);
        }

        return Optional.empty();
    }

    public Expr generate() {
        int f = newLabel();
        int a = newLabel();

        var temp = new Temp(type);
        this.jumping(0, f);

        emit(temp.toString() + " = true");
        emit("goto L" + a);

        emitLabel(f);
        emit(temp.toString() + " = false");
        emitLabel(a);

        return temp;
    }

    @Override
    public String toString() {
        return expr1.toString() + " " + op.toString() + " " + expr2.toString();
    }
}
