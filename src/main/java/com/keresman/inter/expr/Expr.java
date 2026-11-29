package com.keresman.inter.expr;

import com.keresman.inter.Node;
import com.keresman.types.Token;
import com.keresman.symbols.Type;

public class Expr extends Node {

    Token op;
    Type type;

    Expr(Token token, Type type) {
        this.op = token;
        this.type = type;
    }

    public Expr generate() {
        return this;
    }

    public Expr reduce() {
        return this;
    }

    public void jumping(int t, int f) {
        emitJumps(toString(), t, f);
    }
    
    public void emitJumps(String test, int t, int f) {
        if ( t != 0 && f != 0 ) {
            emit("if " + test + " goto L" + t);
            emit("goto L" + f);
        } else if( t != 0 ) {
            emit("if " + test + " goto L" + t);
        } else if( f != 0 ) {
            emit("iffalse " + test + " goto L" + f);
        } else ; // Nothing since both t and f fallthrough
    }

    @Override
    public String toString() {
        return op.toString();
    }

    public Type getType() {
        return type;
    }
}
