# Student Management System (Java)

A console-based Student Management System built in core Java. It stores student records in memory using the Java Collections Framework, handles errors with custom exceptions, and saves and loads data from a text file.

## Features

- Add, view, search (by ID or name), update and delete student records
- List unique departments and show the class average
- Save records to a file and load them back
- Input validation with clear error messages
- Built-in concept demo: pass-by-value, variable scope and try/catch/finally

## Concepts Covered

| Topic | Where it is used |
|---|---|
| Methods and overloading | Three versions of `addStudent(...)` |
| Parameter passing and scope | Menu option 11 (concept demo) |
| `ArrayList` | Sorted lists for display and search results |
| `HashMap` | Student records stored by ID for fast lookup |
| `HashSet` | Unique department names |
| `try`, `catch`, `finally` | Input handling and the demo |
| `throw` and `throws` | `DuplicateStudentException`, `StudentNotFoundException`, `IOException` |
| File I/O | `saveToFile` and `loadFromFile` using try-with-resources |

## Project Structure

```
student-management-system/
├── StudentManagementSystem.java
├── sample_students.txt
├── README.md
└── .gitignore
```

## Requirements

- Java JDK 8 or higher

## How to Run

```bash
javac StudentManagementSystem.java
java StudentManagementSystem
```

## Menu

```
1.  Add student
2.  View all students
3.  Search by ID
4.  Search by name
5.  Update student
6.  Delete student
7.  List departments
8.  Show class average
9.  Save to file
10. Load from file
11. Concept demo
0.  Exit
```

## Data File Format

Records are saved to `students.txt` (or a file name you choose), one student per line:

```
id|name|department|marks
```

Example:

```
1|Asha|CSE|88.0
2|Ravi|ECE|72.0
```

Lines that are malformed or contain duplicate IDs are skipped when loading, and a message is printed for each one.

To try the load feature right away, choose option 10 and enter `sample_students.txt` as the file name.

## Author

Yazhini
