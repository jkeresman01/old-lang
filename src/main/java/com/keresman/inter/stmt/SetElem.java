package com.keresman.inter.stmt;

import com.keresman.inter.expr.Access;
import com.keresman.inter.expr.Expr;
import com.keresman.inter.expr.Id;
import com.keresman.symbols.Array;
import com.keresman.symbols.Type;

//Implement assignment to an array element
public class SetElem extends Stmt {

    private final Id array;
    private final Expr index;
    private final Expr expr;

    public SetElem(Access access, Expr expr) {
        this.array = access.getArray();
        this.index = access.getIndex();
        this.expr = expr;

        if (check(access.getType(), this.expr.getType()) == null)  {
            error("type error");
        }
    }

    public Type check(Type type1, Type type2) {
        if (type1 instanceof Array || type2 instanceof Array) return null;
        else if(type1 == type2) return type2;
        else if(Type.isNumeric(type1) || Type.isNumeric(type2)) return type2;
        else return null;
    }

    @Override
    public void generate(int b, int a) {
        String s1 = index.reduce().toString();
        String s2 = expr.reduce().toString();
        emit(array.toString() + " [ " + s1 + " ] = " + s2);
    }
}
