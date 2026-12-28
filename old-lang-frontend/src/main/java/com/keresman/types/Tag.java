package com.keresman.types;

/**
 * Integer codes that identify the kind of each token.
 *
 * Single-character tokens such as '+' or '{' use their character code as the
 * tag, so every named tag here starts at 256, above the range of a char.
 * The remaining named tags identify keywords, identifiers, numbers and
 * multi-character operators.
 *
 * Three of the constants, INDEX, MINUS and TEMP, are never produced by the
 * lexer. They are used as tags of nodes in the syntax tree, for array
 * accesses, unary minus and compiler temporaries.
 */
public final class Tag {

    private Tag() {
    }

    public static final int
            AND       =     256,
            BASIC     =     257,
            BREAK     =     258,
            DO        =     259,
            ELSE      =     260,
            EQ        =     261,
            FALSE     =     262,
            GE        =     263,
            ID        =     264,
            IF        =     265,
            INDEX     =     266,
            LE        =     267,
            MINUS     =     268,
            NE        =     269,
            NUM       =     270,
            OR        =     271,
            REAL      =     272,
            TEMP      =     273,
            TRUE      =     274,
            WHILE     =     275,
            FOR       =     276,
            CASE      =     277,
            DEFAULT   =     278,
            SWITCH    =     279,
            DOTIMES   =     280,
            UNLESS    =     281,
            FUNC      =     282,
            RETURN    =     283,
            COND      =     284,
            WINDOW    =     285,
            OPEN      =     286,
            CLOSE     =     287,
            TYPECASE  =     288,
            UNTIL     =     289,
            TRY       =     290,
            RECOVER   =     291,
            WARN      =     292,
            ERROR     =     293,
            FOREACH   =     294,
            EOF       =     -1;
}