package com.keresman.inter.expr;

import com.keresman.types.Token;
import com.keresman.symbols.Array;
import com.keresman.symbols.Type;

import java.util.Optional;

//Implements operators <, <=, ==, !=, >=, >
public class Rel extends Logical{

    public Rel(Token token, Expr expr1, Expr expr2) {
        super(token, expr1, expr2);
    }
    
    public Optional<Type> check(Type type1, Type type2) {
        if (type1 instanceof Array || type2 instanceof Array) return Optional.empty();
        else if (type1 == type2) return Optional.of(Type.BOOL);
        else return Optional.empty();
    }

    @Override
    public void jumping(int t, int f) {
       Expr a = firstExpr.reduce();
       Expr b = secondExpr.reduce();

       String test = a.toString() + " " + op.toString() + " " + b.toString();
       emitJumps(test, t, f);
    }
}
