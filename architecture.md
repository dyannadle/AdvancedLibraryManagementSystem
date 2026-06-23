# System Architecture

## Overview
The application follows a classic 3-Tier Layered Architecture implemented as a Console Application. There is a clean separation of concerns among the View, Service, and Data Access layers.

## Architecture Diagram (Text Form)

```mermaid
graph TD
    User([User Console Input]) <--> |Main.java Loop| View[View Layer: ConsoleView]
    User <--> |Input Scanner| Main[Controller: Main.java]
    
    Main --> |Invokes Actions| ServiceLayer[Service Layer: AuthService & LibraryService]
    
    ServiceLayer --> |Data Retrieval & Persistence| DAOLayer[DAO Layer: UserDAO, BookDAO, IssueDAO]
    
    DAOLayer --> |SQL Queries via JDBC| DBConnection[Utility: DBConnection]
    DBConnection --> |Reads/Writes| SQLite[(SQLite Database: library.db)]
```

## Layers

### 1. View Layer (`src/view/`, `src/Main.java`)
- `Main.java` acts as the Controller, handling the continuous `while(true)` loop.
- `ConsoleView.java` is responsible for all `System.out.println` formatting.

### 2. Service Layer (`src/service/`)
- Contains the Business Logic.
- `AuthService` handles hashing passwords and validating uniqueness.
- `LibraryService` handles domain rules (e.g., maximum 3 books allowed to be issued).

### 3. DAO Layer (`src/dao/`)
- Pure Data Access.
- Contains SQL Strings (`SELECT`, `INSERT`, `UPDATE`).
- Translates `java.sql.ResultSet` rows into plain `model.*` objects.

### 4. Model Layer (`src/model/`)
- Pure Data Carriers.
- `User`, `Book`, `IssueRecord`.

### 5. Utility Layer (`src/util/`)
- Shared helpers.
- `DBConnection` provides the JDBC connection.
- `InputUtil` handles safely reading inputs.
- `PasswordUtil` hashes/verifies passwords.
