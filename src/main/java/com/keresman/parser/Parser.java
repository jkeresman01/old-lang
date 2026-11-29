package com.keresman.parser;

import com.keresman.inter.expr.Access;
import com.keresman.inter.expr.And;
import com.keresman.inter.expr.Arith;
import com.keresman.inter.expr.Constant;
import com.keresman.inter.expr.Expr;
import com.keresman.inter.expr.Id;
import com.keresman.inter.expr.Not;
import com.keresman.inter.expr.Or;
import com.keresman.inter.expr.Rel;
import com.keresman.inter.expr.Unary;
import com.keresman.inter.stmt.Break;
import com.keresman.inter.stmt.Do;
import com.keresman.inter.stmt.Else;
import com.keresman.inter.stmt.If;
import com.keresman.inter.stmt.Seq;
import com.keresman.inter.stmt.Set;
import com.keresman.inter.stmt.SetElem;
import com.keresman.inter.stmt.Stmt;
import com.keresman.inter.stmt.While;
import com.keresman.lexer.Lexer;
import com.keresman.lexer.Num;
import com.keresman.lexer.Tag;
import com.keresman.lexer.Token;
import com.keresman.lexer.Word;
import com.keresman.symbols.Array;
import com.keresman.symbols.Environment;
import com.keresman.symbols.Type;

import java.io.IOException;

public class Parser {
    //Lexical analyzer for this token
    private Lexer lexer;

    //Lookahead token
    private Token lookahead;

    //Current or top symbol table
    Environment top;

    // storage used for declarations
    int used = 0;

    public Parser(Lexer lexer) throws IOException {
        this.lexer = lexer;
        move();
    }

    public void move() throws IOException {
        this.lookahead = lexer.scan();
    }

    public void error(String msg) {
        throw new RuntimeException("Near line %d : %s".formatted(lexer.line, msg));
    }

    public void match(int tag) throws IOException {
        if (lookahead.tag == tag) {
            move();
        } else {
            error("syntax error");
        }
    }

    //program -> block
    public void parse() throws IOException {
        Stmt stmt = block();
        int begin = stmt.newLabel();
        int after = stmt.newLabel();
        stmt.emitLabel(begin);
        stmt.generate(begin, after);
        stmt.emitLabel(after);
    }

    // block -> { decls stmts }
    private Stmt block() throws IOException {
        match('{');
        Environment savedEnv = top;
        this.top = new Environment(top);

        decls();
        Stmt stmt = stmts();
        match('}');
        this.top = savedEnv;
        return stmt;
    }

    //Declarations end up in symbol-table entries for identifiers
    //Declarations can also result in instructions to reserve storage for the identifiers at runtime
    private void decls() throws IOException {
        while (lookahead.tag == Tag.BASIC) { // D -> type ID
            Type type = type();
            Token tok = lookahead;
            match(Tag.ID);
            match(';');

            Id id = new Id((Word) tok, type, used);
            top.put(tok, id);
            used = used + type.width;
        }
    }

    private Type type() throws IOException {
        Type type = (Type) lookahead; //expect lookahead.Ttag == Tag.BASIC
        match(Tag.BASIC);
        if (lookahead.tag != '[') return type; // T -> basic
        else return dims(type); // return array type
    }

    private Type dims(Type type) throws IOException {
        match('[');
        Token tok = lookahead;
        match(Tag.NUM);
        match(']');

        if (lookahead.tag == '[') {
            type = dims(type);
        }

        return new Array(((Num) tok).value, type);
    }

    private Stmt stmts() throws IOException {
        if (lookahead.tag == '}') return Stmt.NULL;
        else return new Seq(stmt(), stmts());
    }

    private Stmt stmt() throws IOException {
        Expr expr;
        Stmt s, s1, s2;
        Stmt savedStatement;    //Saved enclosing loop for breaks
        switch (lookahead.tag) {
            case ';':
                move();
                return Stmt.NULL;
            case Tag.IF:
                //if (bool) s1 else s2
                match(Tag.IF);
                match('(');
                expr = bool();
                match(')');
                s1 = stmt();
                if (lookahead.tag != Tag.ELSE) return new If(expr, s1);
                match(Tag.ELSE);
                s2 = stmt();
                return new Else(expr, s1, s2);
            case Tag.WHILE:
                While whileNode = new While();
                savedStatement = Stmt.ENCLOSING;
                Stmt.ENCLOSING = whileNode;

                // while (bool) s1
                match(Tag.WHILE);
                match('(');
                expr = bool();
                match(')');
                s1 = stmt();
                whileNode.init(expr, s1);

                Stmt.ENCLOSING = savedStatement;  //reset Stmt.Enclosing
                return whileNode;
            case Tag.DO:
                // do stmt while (bool);
                Do doNode = new Do();
                savedStatement = Stmt.ENCLOSING;
                Stmt.ENCLOSING = doNode;

                match(Tag.DO);
                s1 = stmt();
                match(Tag.WHILE);
                match('(');
                expr = bool();
                match(')');
                match(';');
                doNode.init(expr, s1);
                Stmt.ENCLOSING = savedStatement;
                return doNode;
            case Tag.BREAK:
                match(Tag.BREAK);
                match(';');
                return new Break();
            case '{':
                return block();
            default:
                return assign();
        }
    }

    private Stmt assign() throws IOException {
        Stmt stmt;
        Token token = lookahead;
        match(Tag.ID);
        Id id = top.get(token);

        if (id == null) error("%s is undeclared".formatted(token));

        if (lookahead.tag == '=') {
            move();
            stmt = new Set(id, bool());
        } else {
            Access access = offset(id);
            match('=');
            stmt = new SetElem(access, bool());
        }
        match(';');
        return stmt;
    }

    private Expr bool() throws IOException {
        Expr expr = join();

        while (lookahead.tag == Tag.OR) {
            Token token = lookahead;
            move();
            expr = new Or(token, expr, join());
        }

        return expr;
    }

    private Expr join() throws IOException {
        Expr expr = equality();

        while (lookahead.tag == Tag.AND) {
            Token token = lookahead;
            move();
            expr = new And(token, expr, equality());
        }

        return expr;
    }

    private Expr equality() throws IOException {
        Expr expr = rel();
        while (lookahead.tag == Tag.EQ || lookahead.tag == Tag.NE) {
            Token token = lookahead;
            move();
            expr = new Rel(token, expr, rel());
        }

        return expr;
    }

    private Expr rel() throws IOException {
        Expr expr = expr();
        switch (lookahead.tag) {
            case '<':
            case Tag.LE:
            case Tag.GE:
            case '>':
                Token token = lookahead;
                move();
                return new Rel(token, expr, expr());
            default:
                return expr;
        }
    }

    private Expr expr() throws IOException {
        Expr expr = term();

        while (lookahead.tag == '+' || lookahead.tag == '-') {
            Token token = lookahead;
            move();
            expr = new Arith(token, expr, term());
        }

        return expr;
    }


    private Expr term() throws IOException {
        Expr expr = unary();

        while (lookahead.tag == '*' || lookahead.tag == '/') {
            Token token = lookahead;
            move();
            expr = new Arith(token, expr, unary());
        }

        return expr;
    }

    private Expr unary() throws IOException {
        if (lookahead.tag == '-') {
            move();
            return new Unary(Word.MINUS, unary());
        } else if (lookahead.tag == '!') {
            Token token = lookahead;
            move();
            return new Not(token, unary());
        } else return factor();
    }

    private Expr factor() throws IOException {
        Expr expr = null;

        switch (lookahead.tag) {
            case '(':
                move();
                expr = bool();
                match(')');
                return expr;
            case Tag.NUM:
                expr = new Constant(lookahead, Type.INT);
                move();
                return expr;
            case Tag.REAL:
                expr = new Constant(lookahead, Type.FLOAT);
                move();
                return expr;
            case Tag.TRUE:
                expr = Constant.TRUE;
                move();
                return expr;
            case Tag.FALSE:
                expr = Constant.FALSE;
                move();
                return expr;
            case Tag.ID:
                Id id = top.get(lookahead);
                if (id == null)  {
                    error("%s is undeclared".formatted(lookahead.toString()));
                }
                move();
                if (lookahead.tag != '[') return id;
                else return offset(id);
            default:
                error("syntax error");
                return expr;
        }
    }

    private Access offset(Id id)  throws IOException {
        Expr i;
        Expr w;
        Expr t1, t2;
        Expr loc;

        Type type = id.type;

        match('['); i = bool(); match(']'); // first index, I -> [ E ]

        type = ((Array)type).of;
        w = new Constant(type.width);
        t1 = new Arith(new Token('*'), i, w);
        loc = t1;

        while (lookahead.tag == '[') {      // multi-dimensional array
            match('['); i = bool(); match(']');
            type = ((Array)type).of;

            w = new Constant(type.width);

            t1 = new Arith(new Token('*'), i, w);
            t2 = new Arith(new Token('+'), loc, t1);

            loc = t2;
        }

        return new Access(id, loc, type);
    }
}

