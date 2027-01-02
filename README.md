<div align="center">

  <h1>old-lang</h1>

  <img src="https://raw.githubusercontent.com/github/explore/main/topics/java/java.png" height="100" alt="Java Logo" />

  <h6>Fish can't see water</h6>

  ![Java](https://img.shields.io/badge/Java-21+-blue?style=for-the-badge&logo=java)


</div>

## Table of Contents

- [Language Syntax](#language-syntax)
- [Frontend](#frontend)
- [Middleend](#middle-end)
- [Backend](#backend)

## Language Syntax


### Do statements

**`dowhile`**

```bash
func main {
     int var {
         dowhile { var >= 0 } { var var - 1 }
     }
}
```

**`dotimes`**

```lisp
func main {
    int sum {
        dotimes { int count 100 } { sum sum + count }
    }
```

```lisp
func main {
    int sum {
        dotimes { count 100 } { sum sum + count }
    }
}
```

```lisp
func main {
    int sum {
        dotimes { it 100 } { sum sum + it }
    }
}
```

```lisp
func main {
    int sum {
        dotimes { 100 } { sum sum + it }
    }
}
```

```lisp
func main {
    int [20] array {
        dotimes { int i 20 } { array[i] i + 1 }
    }
}
```

```lisp
func main {
    int [30] array {
        dotimes { i 30 } { array[i] i + 1 }
    }
}
```

```lisp
func main {
    int [50] array {
         dotimes { 50 } { array[it] it + 1 }
    }
}
```

```lisp
func main {
    float [50] array {
         dotimes { 50 } { array[it] it + 1 }
    }
}

```

**`dooption`**

```go
func calculateScore(float score): float {
    float fallFactor { fallFactor 0.8 }
    return fallFactor * score
}

func main {
   float score {
       int age { age 20 }
       score { calculateScore 10.0 }
       dooption { { age >= 10 } { score 32 } }
                { { age >= 20 } { score 22 } }
                { { age >= 30 } { score 32 } }
                { { age >= 40 } { score 42 } }
                { { maybe } { score 42 } }
   }
}
```

**`dountil`**

```lisp
func main {
     int var {
         dountil { var >= 10 } { var var + 1 }
     }
}
```

**`foreach`**

```go
func main {
    int[100] arr {
        foreach { arr } { it it + 1 }
    }
}
```

### Error handling

**`tryrecover`**

```go
func parse(int x): int {
    unless { x >= 0 } { warn 1 }
    return x * 2
}

func main {
    int total {
        tryrecover { total total + { parse -1 } } { total 0 }
    }
}
```

### Conditional execution

**`if`**

```go
func main {
      int i { i 2 }
      if { i < 100 || i > 200 && i != 3 } { i 3000 }
}
```

**`if` / `else`**

```go
func main {
      int i { i 2 }
      if { i <= 2 } { i 10 }
      else { i 20 }
}
```

**`unless`**

```lisp
func main {
    int i { i 100 }
    unless { i == 100 } { i 20 }
}
```

### Arrays

**Array initialization with `dotimes`**

```lisp
func main {
    int[100] a {
        dotimes { int i 100 } { a[i] i + 1 }
    }
}
```

**Array element assignments**

```go
func main {
    int[4] a {
        { a[0] 200 }
        { a[2] 100 }
        { a[1] 400 }
        { a[3] 300 }
    }
}
```

**Array initialization with `dotimes`**

```lisp
func main {
    int [20] array {
        dotimes { int i 20 } { array[i] i + 1 }
    }
}
```

```lisp
func main {
    int [30] array1 {
        dotimes { i 30 } { array1[i] i + 1 }
    }
}
```

```lisp
func main {
    int [50] array2 {
        dotimes { 50 } { array2[it] it + 1 }
    }
}
```

```lisp
func main {
    float [50] array3 {
        dotimes { 50 } { array3[it] it + 1 }
    }
}
```

### Functions

Functions use typed parameters and may declare a return type. Call a function by
its name followed by its arguments.

**Arithmetic functions**

```go
func add(int left, int right): int {
    return left + right
}

func sub(int left, int right): int {
    return left - right
}

func div(int left, int right): int {
    return left / right
}

func mul(int left, int right): int {
    return left * right
}

func main {
    int res { res 100 }
    res { add 10 10 }
    res { sub 10 10 }
    res { div 10 10 }
    res { mul 10 10 }
}
```

**Function call inside `dotimes`**

```go
func add(int left, int right): int {
    return left + right
}

func main {
    int var {
        dotimes { 100 } { variable { add var it } }
    }
}
```

**Function call inside `foreach`**

```go
func increment(int value): int {
    return value + 1
}

func main {
    int[3] numbers {
        { numbers[0] 1 }
        { numbers[1] 2 }
        { numbers[2] 3 }
    }
    
    foreach { numbers } { it { increment it } }
}
```

**Argument type mismatch (invalid example)**

```go
func addSolidNine(int left, int right): int {
    return left + right
}

func main {
    int result { result { addSolidNine 9 10 } }
    int result { result { addSolidNine 9 true } }
}
```

## Frontend ##

### Usage
```bash
mvn clean package
java -cp old-lang-frontend/target/classes com.keresman.Main output.jir < old-lang-frontend/src/main/resources/examples/control-flow/dotimes.old
```

```bash
func main {
    int sum {
        dotimes { 100 } { sum sum + it }
    }
}
```

```bash
        call main, 0
        function main:
L1:     t1 = 100
        it = 0
L3:     if it < t1 goto L4
        goto L2
L4:     sum = sum + it
L5:     it = it + 1
        goto L3
L2:     return
        end main
```

```bash
func main {
     int sum {
          int i { i 100 }
          dowhile { i < 100 } {
               { sum sum + 1 }
               { i i - 1 }
          }
     }
}
```

```bash
        call main, 0
        function main:
L1:     i = 100
L3:     iffalse i < 100 goto L2
L4:     sum = sum + 1
L5:     i = i - 1
        goto L3
L2:     return
        end main
```

## Middle end

### Usage

```bash
java - cp out Main file.tac 
```

```bash
java - cp out Main --no-opt --basicBlocks file.tac   # just partition
```
Options: `--no-opt`, `--basicBlocks`, `--trace` (stderr, after every pass that changed)


### Optimizations:

#### Constant folding

Evaluates integer operations on constants.

#### Copy propagation

Replaces a variable by the constant or variable it is a copy of, within one basic block,
and folds each instruction as soon as its operands become constant.

That lets:

```python
a = 0
a = a + 5
a = a + 10
```

collapse to

```python
a = 15 
```
in a single pass.

The knowledge is dropped at block boundaries (so loops are safe), when either side of
a copy is overwritten.

#### Branch folding

Resolves conditional jumps whose operands are both constant: an always-taken jump
becomes a plain goto, a never-taken one is deleted.

## Backend

```bash
........
```
