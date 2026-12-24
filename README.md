t ts<div align="center">

  <h1>old-lang</h1>

  <img src="https://raw.githubusercontent.com/github/explore/main/topics/java/java.png" height="100" alt="Java Logo" />

  <h6>A small compiler front end in Java, based on the one in the Dragon Book..</h6>

  ![Java](https://img.shields.io/badge/Java-21+-blue?style=for-the-badge&logo=java)


</div>

## Frontend ##

### Usage
```bash
mvn clean package
java -cp old-lang-frontend/target/classes com.keresman.Main < old-lang-frontend/src/main/resources/examples/control-flow/dotimes.old
```

### Examples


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
          while { i < 100 } {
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
Options: `--no-opt`, `--basicBlocks`, `--trace` (stderr, after every pass that changed s

Optimizer layer, currently supported optimizations:

### Optimizations:

#### Constant folding

Evaluates integer operations on constants.

#### Copy propagation

Replaces a variable by the constant or variable it is a copy of, within
one basic block, and folds each instruction as soon as its operands
become constant.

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
The knowledge is dropped at block boundaries (so loops are safe), when
either side of a copy is overwritten, and, for globals, at every call.

#### Branch folding

Resolves conditional jumps whose operands are both constant: an
always-taken jump becomes a plain goto, a never-taken one is
deleted.
omething)

## Backend

```bash
........
```
