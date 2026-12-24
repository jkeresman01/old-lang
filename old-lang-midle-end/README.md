# Middle end

Optimizer layer, currently supported optimizations:

## Optimizations:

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

## Usage

```bash
java - cp out Main file.tac 
```

```bash
java - cp out Main --no-opt --basicBlocks file.tac   # just partition
```
Options: `--no-opt`, `--basicBlocks`, `--trace` (stderr, after every pass that changed something)



