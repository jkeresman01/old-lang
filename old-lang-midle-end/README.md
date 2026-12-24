# Middle end

Three-address code in, basic basicBlocks, optimized three-address code out.

```java
 import com.keresman.Main;

java -
cp out
Main file.tac
java -
cp out
Main --no-opt --
basicBlocks file.tac   #
just partition
```

Options: `--no-opt`, `--basicBlocks`, `--trace` (stderr, after every pass that
changed something), `--globals=a,b` (never treated as dead).