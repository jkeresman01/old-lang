package com.keresman.inter;

import com.keresman.lexer.Token;
import com.keresman.symbols.Type;

public class Expr extends Node {

    public Token op;
    public Type type;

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
            emit("ifflase " + test + " goto L" + f);
        } else ; // Nothing since both t and f falltrough
    }

    @Override
    public String toString() {
        return op.toString();
    }
    
}
