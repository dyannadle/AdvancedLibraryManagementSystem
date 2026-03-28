# Project Structure Map

This document provides a visual map of the entire **Advanced Library Management System**. 
Use this to understand where everything is located.

```text
AdvancedLibraryManagementSystem/
│
├── bin/                              <-- [DO NOT EDIT] Compiled code for the computer
│   ├── model/                        (Binary versions of models)
│   ├── dao/                          (Binary versions of DAOs)
│   ├── service/                      (Binary versions of Services)
│   ├── util/                         (Binary versions of Utils)
│   ├── exception/                    (Binary version of Exception)
│   ├── Main.class                    (The executable file)
│   └── README_FOR_STUDENTS.txt       (Warning file explaining this folder)
│
├── docs/                             <-- Documentation Folder
│   ├── CodeWalkthrough.md            (Beginner's guide to the code logic)
│   ├── CompiledFilesGuide.md         (Explanation of the bin folder)
│   ├── ProjectStructure.md           (This file!)
│   └── ER_Diagram.png                (Database design image - if present)
│
├── sql/
│   └── schema.sql                    <-- Database Setup (CREATE TABLE commands)
│
├── src/                              <-- [EDIT HERE] Source Code Folder
│   │
│   ├── model/                        <-- "Data Containers"
│   │   ├── Book.java                 (Structure of a Book)
│   │   ├── User.java                 (Structure of a User)
│   │   └── IssueRecord.java          (Structure of a Borrowing Receipt)
│   │
│   ├── dao/                          <-- "Data Workers" (Database Access)
│   │   ├── BookDAO.java              (Add/Update Books in DB)
│   │   ├── UserDAO.java              (Add/Get Users in DB)
│   │   └── IssueDAO.java             (Issue/Return Books in DB)
│   │
│   ├── service/                      <-- "The Brains" (Business Logic)
│   │   ├── LibraryService.java       (Rules for borrowing/returning)
│   │   └── AuthService.java          (Rules for login/register)
│   │
│   ├── util/                         <-- "Helpers"
│   │   ├── DBConnection.java         (Manages Database Link - Singleton)
│   │   └── PasswordUtil.java         (Security/Hashing)
│   │
│   ├── exception/
│   │   └── LibraryException.java     (Custom error messages)
│   │
│   └── Main.java                     <-- ENTRY POINT (Start here!)
│
├── lib/                              <-- (Optional) Folder for JAR libraries like sqlite-jdbc
├── library.db                        <-- The actual database file (created after running)
└── README.md                         <-- Main instruction manual
```

## Quick Start Guide
1.  **Start Reading**: Open `src/Main.java`.
2.  **Understand Logic**: Open `src/service/LibraryService.java`.
3.  **Check Database**: Open `sql/schema.sql`.
