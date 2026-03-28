# Scientific Calculator — Java Swing

A fully-featured scientific calculator built with Java Swing, following
clean architecture principles: UI is completely separated from math logic.

---

## Project Structure

```
ScientificCalculator/
│
├── src/
│   └── calculator/
│       ├── CalculatorUI.java       ← Swing GUI (frames, buttons, display)
│       ├── MathEngine.java         ← Core math logic (Shunting-Yard parser)
│       ├── CalculatorException.java← Custom error type
│       └── MathEngineTest.java     ← Unit tests (no framework needed)
│
├── manifest.txt                    ← JAR entry point declaration
├── build.sh                        ← Linux/macOS build script
├── build.bat                       ← Windows build script
└── README.md
```

---

## Requirements

- **Java JDK 11+** (JDK, not just JRE — you need `javac`)
- Download from: https://adoptium.net or https://www.oracle.com/java/technologies/downloads/

---

## Build & Run

### Linux / macOS
```bash
chmod +x build.sh
./build.sh          # Compile, run tests, produce JAR
./build.sh run      # Same + launch the GUI
```

### Windows
```bat
build.bat           # Compile, run tests, produce JAR
build.bat run       # Same + launch the GUI
```

### Manual (any OS)
```bash
# 1. Compile
mkdir out
javac -d out src/calculator/*.java

# 2. Run unit tests
java -cp out calculator.MathEngineTest

# 3. Package as executable JAR
jar cfm ScientificCalculator.jar manifest.txt -C out .

# 4. Run the GUI
java -jar ScientificCalculator.jar
```

---

## Supported Operations

### Arithmetic
| Button | Operation       |
|--------|-----------------|
| `+`    | Addition        |
| `-`    | Subtraction     |
| `×`    | Multiplication  |
| `÷`    | Division        |
| `^`    | Exponent        |
| `%`    | Modulo          |

### Scientific Functions
| Button  | Function                         |
|---------|----------------------------------|
| `sin`   | Sine (deg or rad)                |
| `cos`   | Cosine                           |
| `tan`   | Tangent                          |
| `asin`  | Inverse sine                     |
| `acos`  | Inverse cosine                   |
| `atan`  | Inverse tangent                  |
| `log`   | Base-10 logarithm                |
| `ln`    | Natural logarithm                |
| `√`     | Square root                      |
| `x²`    | Square (appends `^2`)            |
| `xʸ`   | Power (appends `^`)              |
| `eˣ`   | Exponential (`e^x`)              |
| `n!`    | Factorial (integers 0–20)        |
| `π`     | Pi constant                      |
| `e`     | Euler's number                   |
| `abs`   | Absolute value                   |
| `ceil`  | Ceiling (round up)               |
| `floor` | Floor (round down)               |

### Controls
| Button | Action                           |
|--------|----------------------------------|
| `C`    | Clear all                        |
| `⌫`    | Delete last character            |
| `±`    | Negate expression                |
| `DEG`  | Toggle degree/radian mode        |
| `INV`  | Inverse trig (sin → asin, etc.)  |
| `=`    | Evaluate expression              |

---

## Architecture

### Separation of Concerns

```
┌─────────────────────┐        ┌──────────────────────────┐
│    CalculatorUI      │        │       MathEngine          │
│  (Java Swing GUI)    │──────▶│  (Expression Evaluator)  │
│                      │        │                          │
│ • Builds panels/btns │        │ • Tokenizer              │
│ • ActionListeners    │        │ • Shunting-Yard (infix   │
│ • Display rendering  │        │   → RPN conversion)      │
│ • Input routing      │        │ • RPN stack evaluator    │
│                      │        │ • java.lang.Math calls   │
└─────────────────────┘        └──────────────────────────┘
```

### Expression Evaluation Pipeline

```
User types: "sin(30) + sqrt(16)"

1. Tokenize →  [FUNC:sin] [LPAREN] [NUM:30] [RPAREN] [OP:+] [FUNC:sqrt] ...
2. Shunting-Yard → RPN: 30 sin 16 sqrt +
3. Stack eval  → push 30 → sin(30°)=0.5 → push 16 → sqrt=4 → 0.5+4 = 4.5
4. Format → "4.5"
```

---

## Error Handling

The calculator handles all these gracefully (displays error message, does not crash):

- Division by zero (`5/0`)
- Square root of negative (`sqrt(-1)`)
- Log of zero or negative (`log(0)`)
- `asin`/`acos` out of domain (`asin(2)`)
- Mismatched parentheses (`(2+3`)
- Unknown identifiers (`xyz`)
- Factorial of non-integers or values > 20
- Empty expressions

---

## Testing

`MathEngineTest.java` includes 50+ test cases covering:
- All arithmetic operators and order of operations
- All scientific functions in both degree and radian modes
- Constants (π, e)
- Edge cases (0!, tan(90°), etc.)
- All expected error conditions

Run tests independently:
```bash
java -cp out calculator.MathEngineTest
```
