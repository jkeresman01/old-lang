package com.keresman.inter.stmt;

import com.keresman.inter.expr.Expr;
import com.keresman.inter.expr.Id;
import com.keresman.symbols.Type;

//Implement assignment with an identifier on the left side and an expression on the rhs
public class Set extends Stmt{
    public Id id;
    public Expr expr;

    public Set(Id id, Expr expr) {
        this.id = id;
        this.expr = expr;

        if (check(id.type, expr.type) == null) {
            System.out.println("DEBUG: Id-type: %s - Expr.type: %s".formatted(id.type, expr.type));
            error("Type error");
        }
    }

    public Type check(Type type1, Type type2) {
        if (Type.isNumeric(type1) && Type.isNumeric(type2)) return type2;
        else if (type1 == Type.BOOL && type2 == Type.BOOL) return type2;
        else return null;
    }

    @Override
    public void generate(int b, int a) {
        emit(id.toString() + " = " + expr.generate().toString());
    }
}
