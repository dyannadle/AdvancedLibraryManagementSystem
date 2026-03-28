# Code Walkthrough for Beginners

This document explains the "Advanced Library Management System" code in simple terms. Use this to prepare for interviews!

## 1. The Big Picture
Imagine a library.
- **Model**: The physical items (Books, Identity Cards/Users).
- **DAO (Data Access Object)**: The Librarian who goes to the shelves (Database) to fetch or put back books. They don't make decisions; they just fetch.
- **Service**: The Manager. They decide IF you can borrow a book (e.g., "Do you have fines?", "Is the book available?"). They tell the Librarian (DAO) what to do.
- **Main**: The Front Desk. This is where you (the user) talk to the system.

## 2. Key Components

### 2.1 Models (`src/model/`)
These are simple classes.
- **User.java**: Holds user info (name, role).
- **Book.java**: Holds book info (title, author, copies).
- **IssueRecord.java**: A receipt. It says "User A borrowed Book B on date X".

### 2.2 DAOs (`src/dao/`) - "The Workers"
- **UserDAO**: `addUser()` puts a user in the DB. `getUserByUsername()` finds a user.
- **BookDAO**: `getAllBooks()` gets the list. `updateAvailableCopies()` changes the number on the shelf.
- **IssueDAO**: `issueBook()` writes the receipt.

### 2.3 Services (`src/service/`) - "The Brains"
**AuthService**: 
- `register()`: Checks if username exists (calls DAO). If not, hashes password (security) and saves user.
- `login()`: Fetches user. Checks if password matches hash.

**LibraryService**:
- `issueBook(userId, bookId)`:
    1. Checks if book exists.
    2. Checks if current stock > 0.
    3. If yes, it tells BookDAO to decrease stock (-1).
    4. Then tells IssueDAO to create a record.
- `returnBook(issueId)`:
    1. Checks if record exists.
    2. Marks record as "RETURNED".
    3. Tells BookDAO to increase stock (+1).

### 2.4 Main (`Main.java`) - "The Interface"
- Uses a `while(true)` loop to keep the program running until you choose 'Exit'.
- Uses `Scanner` to read what you type.
- Hints:
    - `currentUser` variable remembers who is logged in.
    - If `currentUser` is null, show Login menu.
    - If `currentUser` is not null, show Library menu.

## 3. Interview Concepts Used
- **Layered Architecture**: Separation of concerns (Model, View, Controller/Service).
- **Singleton Pattern**: In `DBConnection.java`, we ensure only ONE connection is made to the database to save resources.
- **Exception Handling**: We use `try-catch` blocks to handle database errors gracefully so the app doesn't crash.
- **Polymorphism**: In `Main.java`, we show different menus based on the User Role (Admin vs Student), though implemented simply with `if` checks here.
