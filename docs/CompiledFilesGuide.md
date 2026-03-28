# Guide to Compiled Files (.class)

You are looking at the `bin` (binary) folder. These files are the "Machine Code" versions of your Java files. You cannot read them with text editors, but here is exactly what each one does inside the computer memory when the program runs.

## 1. Main Application
- **`Main.class`**: The Commander.
    - **Role**: This is the first file the computer loads. It starts the "Infinite Loop" that keeps the menu valid on your screen. It listens to your keyboard inputs and directs traffic to the other files.

## 2. Models (Data Definitions)
These files tell the computer how to structure data in memory (RAM).
- **`model/User.class`**:
    - **Role**: Tells the computer, "A User consists of an ID(int), Username(String), and Role(String)." When you login, the computer creates a blob of memory using this blueprint to hold your info.
- **`model/Book.class`**:
    - **Role**: Tells the computer, "A Book consists of Title, Author, and Count." It’s used to pass book data around in memory.
- **`model/IssueRecord.class`**:
    - **Role**: Defines the structure of a "Receipt" in memory. It holds the start date, end date, and who borrowed what.

## 3. Services (The Logic)
These files contain the actual instructions (algorithms) the CPU executes.
- **`service/AuthService.class`**:
    - **Role**: Contains the compiled logic for security. It has the instructions: "Take input string -> Hash it -> Compare with DB -> Return Result."
- **`service/LibraryService.class`**:
    - **Role**: Contains the business rules. It has instructions like: "IF copies > 0 THEN decrease count ELSE throw error."

## 4. DAOs (Database Workers)
These files contain the instructions for talking to the Hard Drive (Database).
- **`dao/UserDAO.class`**:
    - **Role**: Contains the specific SQL strings (`INSERT...`, `SELECT...`) embedded in bytecode. It knows how to send these strings to the SQLite driver.
- **`dao/BookDAO.class`**:
    - **Role**: Same as UserDAO but for Books. It handles fetching the book list from the file system.
- **`dao/IssueDAO.class`**:
    - **Role**: Handles writing and reading the 'Issue Records' table.

## 5. Utilities (Helpers)
- **`util/DBConnection.class`**:
    - **Role**: The Gatekeeper. It holds the active link to the `library.db` file. It ensures the computer doesn't open 100 separate connections (which would crash it), but reuses just one (Singleton Pattern).
- **`util/PasswordUtil.class`**:
    - **Role**: The Mathematician. It contains the complex mathematical formulas (SHA-256) to scramble passwords.

## 6. Exceptions
- **`exception/LibraryException.class`**:
    - **Role**: A special error tag. When something goes wrong (logic-wise), the computer creates an instance of this class to flag the system "Stop! We have a library-specific problem."

---
**Summary**: 
- `src` files = For Humans (Readable English/Code).
- `bin` files = For Robots (Optimized Bytecode).
- **They map 1-to-1.** `src/model/User.java` becomes `bin/model/User.class`.
