package com.keresman.inter.stmt;

import com.keresman.inter.expr.Expr;
import com.keresman.inter.expr.Id;
import com.keresman.symbols.Type;

import java.util.Objects;

//Implement assignment with an identifier on the left side and an expression on the rhs
public class Set extends Stmt{
    private final Id id;
    private final Expr expr;

    public Set(Id id, Expr expr) {
        this.id = id;
        this.expr = expr;

        if (check(id.getType(), expr.getType()) == null) {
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

    public Id getId() {
        return id;
    }

    public Expr getExpr() {
        return expr;
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        Set set = (Set) o;
        return Objects.equals(id, set.id) && Objects.equals(expr, set.expr);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, expr);
    }
}
