package service;

import dao.BookDAO;
import dao.IssueDAO;
import model.Book;
import model.IssueRecord;
import exception.LibraryException;
import java.sql.SQLException;
import java.util.List;

/**
 * =========================================================================================
 * LIBRARYSERVICE CLASS - The "Logic Core" of Library Tasks
 * =========================================================================================
 * 
 * PURPOSE:
 * While DAOs handle "Data", this class handles "Decisions".
 * Example: A DAO can save a record, but this Service decides IF a student
 * is allowed to borrow it based on rules (max books, availability, etc.).
 * 
 * STRUCTURE:
 * It uses both 'BookDAO' and 'IssueDAO' together to complete complex tasks.
 * =========================================================================================
 */
public class LibraryService {

    // Dependencies: We need these to communicate with the DB tables
    private BookDAO bookDAO;
    private IssueDAO issueDAO;

    /**
     * CONSTRUCTOR - Runs once when app starts
     */
    public LibraryService() {
        this.bookDAO = new BookDAO();
        this.issueDAO = new IssueDAO();
    }

    /**
     * =========================================================================================
     * METHOD: addNewBook - For Admins to stock the library
     * =========================================================================================
     */
    public void addNewBook(Book book) {
        try {
            // Simple logic: Just send it to the DAO
            bookDAO.addBook(book);
            System.out.println("Book added successfully: " + book.getTitle());
        } catch (SQLException e) {
            System.out.println("Error adding book: " + e.getMessage());
        }
    }

    /**
     * =========================================================================================
     * METHOD: getAllBooks - Viewing the catalog
     * =========================================================================================
     */
    public List<Book> getAllBooks() {
        try {
            return bookDAO.getAllBooks();
        } catch (SQLException e) {
            System.out.println("Error fetching books: " + e.getMessage());
            return null;
        }
    }

    /**
     * =========================================================================================
     * METHOD: issueBook - The most complex logic in the app
     * =========================================================================================
     * 
     * WHY SO COMPLEX?
     * Because several things must be checked BEFORE we say "Yes":
     * 1. Does the book ID exist?
     * 2. Are there copies left on the shelf?
     * 3. Has the student already reached their limit (Max 3 books)?
     * 
     * @param userId - Who is borrowing
     * @param bookId - Which book
     * @throws LibraryException - Custom error message for UI to display
     */
    public void issueBook(int userId, int bookId) throws LibraryException {
        try {
            // STEP 1: Find the book details
            Book book = bookDAO.getBookById(bookId);

            // Validation: Does current ID even exist in DB?
            if (book == null) {
                throw new LibraryException("Book not found with ID: " + bookId);
            }

            // STEP 2: Logic - Is it in stock?
            if (book.getAvailableCopies() <= 0) {
                throw new LibraryException("Book is out of stock!");
            }

            // STEP 3: Rule - Borrowing limit check
            // We check how many 'Active' (not returned) books this user has
            List<IssueRecord> activeIssues = issueDAO.getActiveIssues(userId);
            if (activeIssues != null && activeIssues.size() >= 3) {
                throw new LibraryException("Limit reached! You can only hold 3 books at a time.");
            }

            // STEP 4: Preparation - Reduce the stock count
            int newCount = book.getAvailableCopies() - 1;
            bookDAO.updateAvailableCopies(bookId, newCount);

            // STEP 5: Transaction - Create the checkout record
            issueDAO.issueBook(userId, bookId);

            System.out.println("Book issued successfully!");

        } catch (SQLException e) {
            // Wrap low-level SQL errors into our friendly LibraryException
            throw new LibraryException("Database error during issue: " + e.getMessage());
        }
    }

    /**
     * =========================================================================================
     * METHOD: returnBook - Bringing a book back
     * =========================================================================================
     * 
     * LOGIC:
     * 1. Validate the transaction record exists.
     * 2. Prevent double-returns.
     * 3. Increase the stock count back up by 1.
     */
    public void returnBook(int issueId) throws LibraryException {
        try {
            // STEP 1: Find the record of the checkout
            IssueRecord record = issueDAO.getIssueById(issueId);

            // Validation: If no such record, we can't return it
            if (record == null) {
                throw new LibraryException("No record found with ID: " + issueId);
            }

            // STEP 2: Prevent logic errors
            if ("RETURNED".equals(record.getStatus())) {
                throw new LibraryException("This book is already returned.");
            }

            // STEP 3: Database update - change status to RETURNED
            issueDAO.returnBook(issueId);

            // STEP 4: Inventory update - put the copy back on the shelf
            Book book = bookDAO.getBookById(record.getBookId());
            if (book != null) {
                int newStock = book.getAvailableCopies() + 1;
                bookDAO.updateAvailableCopies(book.getBookId(), newStock);
            }

            System.out.println("Book returned successfully!");

        } catch (SQLException e) {
            throw new LibraryException("Database error during return: " + e.getMessage());
        }
    }

    // Shortcut to view a user's borrowed books
    public List<IssueRecord> getStudentIssues(int userId) {
        try {
            return issueDAO.getActiveIssues(userId);
        } catch (SQLException e) {
            System.out.println("Error fetching records: " + e.getMessage());
            return null;
        }
    }

    // Shortcut for keyword searching
    public List<Book> searchBooks(String keyword) {
        try {
            return bookDAO.searchBooks(keyword);
        } catch (SQLException e) {
            System.out.println("Error searching books: " + e.getMessage());
            return null;
        }
    }
}
