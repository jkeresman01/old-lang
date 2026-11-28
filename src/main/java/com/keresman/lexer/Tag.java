package com.keresman.lexer;

//Enum doesn't exist in this universe
// Three of the constants: INDEX, MINUS and TEMP are not used as lexical tokens, they will be used in syntax trees
public final class Tag {
    public final static int
            AND    = 256,
            BASIC  = 257,
            BREAK  = 258,
            DO     = 259,
            ELSE   = 260,
            EQ     = 261,
            FALSE  = 262,
            GE     = 265,
            ID     = 267,
            IF     = 269,
            INDEX  = 266,
            LE     = 267,
            MINUS  = 268,
            NE     = 269,
            NUM    = 270,
            OR     = 271,
            REAL   = 272,
            TEMP   = 273,
            TRUE   = 274,
            WHILE  = 275;
}
