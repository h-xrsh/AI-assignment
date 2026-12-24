# Student Result Management System (Java)

A clean, console-based menu-driven Java application for managing student exam results, automatically computing totals, percentages, pass/fail status, and letter grades, with CSV persistence.

## Project Structure

```text
student-result-management-system/
├── src/
│   ├── Student.java          # Student model, input validation, grading logic & CSV parsing
│   ├── ResultManager.java    # Collection management, search, stats & CSV file I/O
│   └── Main.java             # Menu-driven console interface, tables & report cards
├── test/
│   └── ResultSystemTest.java # Self-contained automated verification test suite
├── data/
│   └── sample_students.csv   # Sample dataset covering A+ through F and edge cases
└── README.md
```

## Grading Criteria

| Percentage | Grade | Status |
| :--- | :---: | :---: |
| 90% and above | `A+` | PASS |
| 80% to 89.9% | `A` | PASS |
| 70% to 79.9% | `B` | PASS |
| 60% to 69.9% | `C` | PASS |
| 50% to 59.9% | `D` | PASS |
| Below 50% (or `< 33` in any single subject) | `F` | FAIL |

## Prerequisites

- Java Development Kit (JDK) 8 or higher (`javac` and `java` on your `PATH`).

## Compile & Run

From inside `student-result-management-system/`:

```powershell
mkdir out -Force
javac -d out src\Student.java src\ResultManager.java src\Main.java
java -cp out Main
```

## Run Verification Tests

```powershell
javac -d out src\Student.java src\ResultManager.java test\ResultSystemTest.java
java -cp out ResultSystemTest
```

## Sample Data

When running `Main`, choose option **5 (Load records from CSV file)** and enter `data/sample_students.csv` to load sample records demonstrating all grade bands (`A+` through `F`), the `89.9%` boundary, and the single-subject fail rule (`< 33`).
