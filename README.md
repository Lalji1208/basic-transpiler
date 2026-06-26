# GW-BASIC to C Compiler

A compiler that transpiles a subset of **GW-BASIC** programs into **C code** and automatically compiles the generated C source into an executable using **GCC**.

## Features

### Implemented Language Features

* Variable assignment (`LET`)
* Integer arithmetic

  * `+`
  * `-`
  * `*`
  * `/`
* Variables
* Parenthesized expressions
* `PRINT`
* `WHILE ... WEND`
* `IF`
* Comparison operators

  * `=`
  * `<>`
  * `<`
  * `>`
  * `<=`
  * `>=`
* `INPUT`
* `END`
* `GOTO`
* `FOR ... NEXT`

---

## Compiler Pipeline

```text
GW-BASIC Source
        │
        ▼
JavaCC Parser
        │
        ▼
Abstract Syntax Tree (AST)
        │
        ▼
C Code Generator
        │
        ▼
Generated C Source (output.c)
        │
        ▼
GCC Compiler
        │
        ▼
Executable (output.exe)
```

---

## Technologies Used

* Java 17
* JavaCC
* Maven
* GCC (MSYS2/MinGW)
* Visual Studio Code

---

## Project Structure

```text
basic-transpiler/
│
├── examples/                 # Sample BASIC programs
├── generated/
│   ├── output.c              # Generated C source
│   └── output.exe            # Compiled executable
│
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── de/hft_stuttgart/cpl/
│   │   │       ├── ast/
│   │   │       ├── codegen/
│   │   │       ├── interpreter/
│   │   │       └── App.java
│   │   │
│   │   └── javacc/
│   │       └── GWBasic.jj
│   │
│   └── resources/
│
└── pom.xml
```

---

## How It Works

1. Reads a GW-BASIC source file.
2. Parses the program using JavaCC.
3. Builds an Abstract Syntax Tree (AST).
4. Generates equivalent C code.
5. Saves the generated source as `generated/output.c`.
6. Invokes GCC automatically.
7. Produces `generated/output.exe`.

---

## Example

### GW-BASIC

```basic
10 LET A = 5
20 WHILE A
30 PRINT A
40 LET A = A - 1
50 WEND
60 END
```

Generated C

```c
#include <stdio.h>

int main() {

    int A;

    A = 5;

    while (A) {
        printf("%d\n", A);
        A = A - 1;
    }

    return 0;
}
```

---

## Build Requirements

* Java 17+
* Maven
* GCC (MSYS2/MinGW)

---

## Build

```bash
mvn clean compile
```

---

## Run

```bash
mvn exec:java -Dexec.mainClass="de.hft_stuttgart.cpl.App"
```

The compiler generates:

```
generated/output.c
generated/output.exe
```

---

## Supported Statements

| Statement    | Status |
| ------------ | ------ |
| LET          | ✅      |
| PRINT        | ✅      |
| WHILE / WEND | ✅      |
| IF           | ✅      |
| INPUT        | ✅      |
| END          | ✅      |
| GOTO         | ✅      |
| FOR / NEXT   | ✅      |

---

## Supported Expressions

* Integer literals
* Variables
* Arithmetic expressions
* Parenthesized expressions
* Comparison expressions

---

## Future Improvements

Possible future extensions include:

* String variables
* Arrays (`DIM`)
* Floating-point numbers
* Functions and procedures
* Additional GW-BASIC statements
* Optimized C code generation

---

## Authors

* Lalji

---

## License

This project was developed for educational purposes as part of a compiler design project.
