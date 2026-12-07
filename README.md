<div align="center">

  <h1>old-lang</h1>

  <img src="https://raw.githubusercontent.com/github/explore/main/topics/java/java.png" height="100" alt="Java Logo" />

  <h6>A small compiler front end in Java, based on the one in the Dragon Book..</h6>

  ![Java](https://img.shields.io/badge/Java-21+-blue?style=for-the-badge&logo=java)


</div>

## Usage ##

```bash
mvn clean package
java -cp target/classes com.keresman.Main < examples/program_01.txt
```

## Grammar ##

```
program -> block
block   -> { declarations statements }
declarations -> (type ID ;)*
statement -> block | { ID expression } | if { bool } statement [else statement]
          | while { bool } statement | do statement while { bool }
          | dotimes { type ID expression } statement | switch guardedArm*
          | break
guardedArm -> { { bool } block } | { { default } block }
type    -> basic dims?
dims    -> [ NUM ] dims?
 bool    -> join (|| join)*
 join    -> equality (&& equality)*
 equality-> rel ((== | !=) rel)*
 rel     -> expr ((< | <= | >= | >) expr)?
 expr    -> term ((+ | -) term)*
 term    -> unary ((* | /) unary)*
 unary   -> - unary | ! unary | factor
 factor  -> ( bool ) | NUM | REAL | true | false | ID | ID arrayAccess
```

 `for` loops and the previous parenthesized Lisp blocks are not supported.
 Use `while { condition } { ... }` for general loops or
 `dotimes { int i count } { ... }` for counted loops. Conditions use ordinary
 infix expressions; braces group blocks and guarded switch arms.

#### Examples ####

```bash
{
    int x;
    x = 0;
    while (x < 10) x = x + 1;
}
```


```bash
L1:     t1 = 1 * 4
        a [ t1 ] = 1
L3:     t2 = 2 * 4
        a [ t2 ] = 3
L4:     t3 = 3 * 4
        a [ t3 ] = 4
L5:     t4 = 3 * 4
        t5 = a [ t4 ]
        iffalse t5 > 10 goto L2
L6:     t6 = 4 * 4
        a [ t6 ] = 20
L2:
```

```bash
{
    int x;
    x = 0;
    while (x < 10) x = x + 1;
}
```

```bash
L1:     x = 0
L3:     iffalse x < 10 goto L2
L4:     x = x + 1
        goto L3
L2:
```

```bash
{
    int [100] a;
    a[1] = 1;
    a[2] = 3;
    a[3] = 4;

    if(a[3] > 10) {
        a[4] = 20;
    }
}
```

```bash
{
    int i; int j; float v; float x; float[100] a;
    while(true) {
        do i = i + 1; while( a[i] < v);
        do j = j - 1; while( a[j] > v);
        if( i >= j ) break;
        x = a[i];
        a[i] = a[j];
        a[j] = x;
    }
}
```

```bash
L1:L3:  i = i + 1
L5:     t1 = i * 8
        t2 = a [ t1 ]
        if t2 < v goto L3
L4:     j = j - 1
L7:     t3 = j * 8
        t4 = a [ t3 ]
        if t4 > v goto L4
L6:     iffalse i >= j goto L8
L9:     goto L2
L8:     t5 = i * 8
        x = a [ t5 ]
L10:    t6 = i * 8
        t7 = j * 8
        t8 = a [ t7 ]
        a [ t6 ] = t8
L11:    t9 = j * 8
        a [ t9 ] = x
        goto L1
L2:
```
