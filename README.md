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

#### Examples ####

```bash
func main {
    int sum {
        { sum 0 }
        { dotimes { int i 100 } { sum sum + i } }
    }
}
```

```bash
        call main, 0
        function main:
L1:     sum = 0
L3:     t1 = 100
        i = 0
L4:     if i < t1 goto L5
        goto L2
L5:     sum = sum + i
L6:     i = i + 1
        goto L4
L2:     return
        end main
```

```bash
func main {
     int sum {
          { int i { i 100 }
            while {i < 100 } {
                 { sum sum + 1 }
                 { i i - 1 }
            }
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