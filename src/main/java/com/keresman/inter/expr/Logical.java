package com.keresman.inter.expr;

import java.util.Optional;

import com.keresman.types.Token;
import com.keresman.symbols.Type;

//Provides some common functionally for logical OR|AND|NOT
// expr1 and expr2 are operands of the logical operator
public class Logical extends Expr {

    Expr firstExpr;
    Expr secondExpr;

    public Logical(Token token, Expr firstExpr, Expr secondExpr) {
        super(token, null);

        this.firstExpr = firstExpr;
        this.secondExpr = secondExpr;

        //AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA
        Optional<Type> t = check(firstExpr.type, secondExpr.type);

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
        return firstExpr.toString() + " " + op.toString() + " " + secondExpr.toString();
    }
}
