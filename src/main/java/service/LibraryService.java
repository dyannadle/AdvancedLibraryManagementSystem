package service;

import dao.BookDAO;
import dao.IssueDAO;
import model.Book;
import model.IssueRecord;
import exception.LibraryException;
import util.DBConnection;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

/**
 * =========================================================================================
 * LIBRARYSERVICE CLASS - The "Logic Core" of Library Tasks
 * =========================================================================================
 */
public class LibraryService {

    private BookDAO bookDAO;
    private IssueDAO issueDAO;

    public LibraryService() {
        this.bookDAO = new BookDAO();
        this.issueDAO = new IssueDAO();
    }

    public void addNewBook(Book book) throws LibraryException {
        try (Connection conn = DBConnection.getConnection()) {
            bookDAO.addBook(conn, book);
            System.out.println("Book added successfully: " + book.getTitle());
        } catch (SQLException e) {
            System.out.println("Error adding book: " + e.getMessage());
            throw new LibraryException("Failed to add book. ISBN may already exist.");
        }
    }

    public List<Book> getAllBooks() {
        try (Connection conn = DBConnection.getConnection()) {
            return bookDAO.getAllBooks(conn);
        } catch (SQLException e) {
            System.out.println("Error fetching books: " + e.getMessage());
            return null;
        }
    }

    public void issueBook(int userId, int bookId) throws LibraryException {
        try (Connection conn = DBConnection.getConnection()) {
            // Start Transaction
            conn.setAutoCommit(false);

            try {
                // STEP 1: Find the book details
                Book book = bookDAO.getBookById(conn, bookId);

                // Validation: Does current ID even exist in DB?
                if (book == null) {
                    throw new LibraryException("Book not found with ID: " + bookId);
                }

                // STEP 2: Logic - Is it in stock?
                if (book.getAvailableCopies() <= 0) {
                    throw new LibraryException("Book is out of stock!");
                }

                // STEP 3: Rule - Borrowing limit check
                List<IssueRecord> activeIssues = issueDAO.getActiveIssues(conn, userId);
                if (activeIssues != null && activeIssues.size() >= 3) {
                    throw new LibraryException("Limit reached! You can only hold 3 books at a time.");
                }

                // STEP 4: Transactional update using relative change
                bookDAO.updateAvailableCopies(conn, bookId, -1);

                // STEP 5: Create the checkout record
                issueDAO.issueBook(conn, userId, bookId);

                // Commit Transaction
                conn.commit();
                System.out.println("Book issued successfully!");

            } catch (Exception e) {
                // Rollback on any failure
                conn.rollback();
                throw new LibraryException("Database error during issue: " + e.getMessage());
            } finally {
                // Reset auto-commit back to default
                conn.setAutoCommit(true);
            }

        } catch (SQLException e) {
            throw new LibraryException("Connection error during issue: " + e.getMessage());
        }
    }

    public void returnBook(int issueId) throws LibraryException {
        try (Connection conn = DBConnection.getConnection()) {
            // Start Transaction
            conn.setAutoCommit(false);

            try {
                // STEP 1: Find the record of the checkout
                IssueRecord record = issueDAO.getIssueById(conn, issueId);

                if (record == null) {
                    throw new LibraryException("No record found with ID: " + issueId);
                }

                if ("RETURNED".equals(record.getStatus())) {
                    throw new LibraryException("This book is already returned.");
                }

                // STEP 3: Change status to RETURNED
                issueDAO.returnBook(conn, issueId);

                // STEP 4: Inventory update - put the copy back on the shelf
                bookDAO.updateAvailableCopies(conn, record.getBookId(), 1);

                // Commit Transaction
                conn.commit();
                System.out.println("Book returned successfully!");

            } catch (Exception e) {
                // Rollback on any failure
                conn.rollback();
                throw new LibraryException("Database error during return: " + e.getMessage());
            } finally {
                conn.setAutoCommit(true);
            }

        } catch (SQLException e) {
            throw new LibraryException("Connection error during return: " + e.getMessage());
        }
    }

    public List<IssueRecord> getStudentIssues(int userId) {
        try (Connection conn = DBConnection.getConnection()) {
            return issueDAO.getActiveIssues(conn, userId);
        } catch (SQLException e) {
            System.out.println("Error fetching records: " + e.getMessage());
            return null;
        }
    }

    public List<IssueRecord> getAllIssues() {
        try (Connection conn = DBConnection.getConnection()) {
            return issueDAO.getAllIssues(conn);
        } catch (SQLException e) {
            System.out.println("Error fetching all records: " + e.getMessage());
            return null;
        }
    }

    public List<Book> searchBooks(String keyword) {
        try (Connection conn = DBConnection.getConnection()) {
            return bookDAO.searchBooks(conn, keyword);
        } catch (SQLException e) {
            System.out.println("Error searching books: " + e.getMessage());
            return null;
        }
    }
}
