# Inventory Management System

> Java 21 Portfolio Project — by **Nikhil Kumar** | [GitHub](https://github.com/nikhil938112)

## Overview

Production-style inventory tracker with CSV file persistence, low-stock alerts, audit logging, and category-based reporting.

## Tech Stack

- **Language:** Java 21, HashMap, CSV I/O, Streams, Exception Handling

## Project Structure

```
12-inventory-management/
├── src/                  # Java source files
│   └── com/nikhil/...
├── frontend/
│   └── index.html        # Web UI (open in browser)
└── README.md
```

## How to Run

### Java Backend (CLI)
```bash
# Compile
javac -d out -sourcepath src (Get-ChildItem -Recurse src -Filter *.java).FullName

# Run
java -cp out com.nikhil.inventory.Main
```

### Web Frontend
Simply open `frontend/index.html` in any modern browser — no server needed!

## Key Concepts Demonstrated

- CSV file I/O for data persistence
- Low-stock threshold alerting system
- Audit logging with timestamps
- Stream-based reporting and aggregation

---

*Part of Nikhil Kumar's Java portfolio — demonstrating Java 21 skills.*
