# CodeAlpha — Task 1: Data Redundancy Removal System

**Intern:** Fathimath Neha Mirsa Sajid
**ID:** CA/DF1/33895
**Internship:** CodeAlpha Cloud Computing

---

## About

A Java console application that identifies, classifies, and removes duplicate/redundant data from a SQLite database. Ensures only unique, verified records are stored.

## Features

- Add new records with full validation
- Auto-detect duplicate entries (by email and phone)
- Classify records as UNIQUE or DUPLICATE
- Remove all duplicates with one command
- View clean unique records only
- Generate detailed redundancy report
- Interactive console menu

## How to Run

**Step 1 — Compile:**
```
cd CodeAlpha_DataRedundancy
dir /s /b src\*.java > sources.txt
javac -cp "lib/sqlite-jdbc.jar" -d out\classes @sources.txt
```

**Step 2 — Run:**
```
java -cp "out\classes;lib/sqlite-jdbc.jar" com.codealpha.redundancy.DataRedundancyApp
```

## Tech Stack

- Java 21
- SQLite (sqlite-jdbc)
- JDBC

## Project Structure

```
src/
└── com/codealpha/redundancy/
    ├── DataRedundancyApp.java
    ├── model/DataRecord.java
    ├── service/DatabaseService.java
    ├── service/RedundancyService.java
    ├── service/ValidationService.java
    └── ui/ConsoleUI.java
```
