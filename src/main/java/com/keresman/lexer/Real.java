package com.keresman.lexer;

//Say no to records
//For floating point numbers
public class Real extends Token{
    public final float value;

    public Real(float value) {
        super(Tag.REAL);
        this.value = value;
    }

    @Override
    public String toString() {
        return "Real{" + "value=" + value + '}';
    }
}
