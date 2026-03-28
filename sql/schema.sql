-- == DATABASE SCHEMA ==
-- This file defines the structure of our database (library.db).
-- Think of this as creating the empty Excel sheets where we will store our data.

-- 1. USERS TABLE
-- Stores information about everyone who can log in (Admins and Students).
CREATE TABLE IF NOT EXISTS users (
    -- 'user_id': A unique ID number for each user. 
    -- 'INTEGER PRIMARY KEY': It's the main identifier.
    -- 'AUTOINCREMENT': The database will automatically assign 1, 2, 3... we don't need to pick numbers.
    user_id INTEGER PRIMARY KEY AUTOINCREMENT,

    -- 'username': The name they type to login. 
    -- 'TEXT NOT NULL': Must be text, cannot be empty.
    -- 'UNIQUE': No two users can have the same username.
    username TEXT NOT NULL UNIQUE,

    -- 'password_hash': The encrypted password.
    -- We never store the real password here for security.
    password_hash TEXT NOT NULL,

    -- 'role': Is this person a boss (ADMIN) or a student (STUDENT)?
    -- 'CHECK(...)': The database ensures only these two specific words are saved.
    role TEXT NOT NULL CHECK(role IN ('ADMIN', 'STUDENT')),

    -- 'created_at': When did they register?
    -- 'DEFAULT CURRENT_TIMESTAMP': If we don't specify a time, use "RIGHT NOW".
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 2. BOOKS TABLE
-- Stores the catalog of books in the library.
CREATE TABLE IF NOT EXISTS books (
    -- 'book_id': Unique ID for the book record.
    book_id INTEGER PRIMARY KEY AUTOINCREMENT,

    -- 'isbn': The global barcode number for the book. 
    -- Must be unique (two books can't have the same ISBN).
    isbn TEXT NOT NULL UNIQUE,

    -- 'title': Name of the book.
    title TEXT NOT NULL,

    -- 'author': Who wrote it.
    author TEXT NOT NULL,

    -- 'publisher': Company that printed it. (Optional, so no 'NOT NULL').
    publisher TEXT,

    -- 'total_copies': How many copies we bought in total.
    -- 'DEFAULT 0': If not specified, assume 0.
    total_copies INTEGER NOT NULL DEFAULT 0,

    -- 'available_copies': How many are currently on the shelf.
    available_copies INTEGER NOT NULL DEFAULT 0
);

-- 3. ISSUE RECORDS TABLE
-- Tracks the history of who borrowed what.
CREATE TABLE IF NOT EXISTS issue_records (
    -- 'issue_id': Unique ID for this specific transaction.
    issue_id INTEGER PRIMARY KEY AUTOINCREMENT,

    -- 'user_id': Which user borrowed it?
    -- This number connects to the 'users' table.
    user_id INTEGER NOT NULL,

    -- 'book_id': Which book did they borrow?
    -- This number connects to the 'books' table.
    book_id INTEGER NOT NULL,

    -- 'issue_date': When did they take it? Defaults to NOW.
    issue_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    -- 'due_date': When should they bring it back?
    due_date TIMESTAMP,

    -- 'return_date': When did they ACTUALLY bring it back?
    -- NULL means "Not returned yet".
    return_date TIMESTAMP,

    -- 'status': Simple text to say if it is 'ISSUED' (out) or 'RETURNED' (back).
    status TEXT NOT NULL CHECK(status IN ('ISSUED', 'RETURNED')),

    -- == FOREIGN KEYS ==
    -- These rules enforce relationships.
    -- "You cannot save a user_id here if that ID doesn't exist in the 'users' table."
    FOREIGN KEY (user_id) REFERENCES users(user_id),
    FOREIGN KEY (book_id) REFERENCES books(book_id)
);
