package dao;

import model.Book;
import util.DBConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * =========================================================================================
 * BOOKDAO CLASS - Data Access Object for Books
 * =========================================================================================
 * 
 * PURPOSE:
 * This class handles all communication with the 'books' table in the database.
 * It provides methods to create, read, and update book information.
 * 
 * DESIGN PATTERN: DAO (Data Access Object)
 * - Encapsulates all SQL queries related to books.
 * - Used by the Service layer to perform database operations.
 * - Hides the complexity of JDBC (Java Database Connectivity) from the rest of
 * the app.
 * 
 * DATABASE TABLE: books
 * Columns:
 * - book_id (INT, PK, AUTOINCREMENT)
 * - isbn (VARCHAR, UNIQUE)
 * - title (VARCHAR)
 * - author (VARCHAR)
 * - publisher (VARCHAR)
 * - total_copies (INT)
 * - available_copies (INT)
 * =========================================================================================
 */
public class BookDAO {

    /**
     * =========================================================================================
     * METHOD: addBook - INSERT a new book into the library
     * =========================================================================================
     * 
     * PURPOSE:
     * Saves a new Book object to the 'books' table.
     * 
     * @param book - The Book object to save
     * @throws SQLException - If the query fails or ISBN already exists
     */
    public void addBook(Book book) throws SQLException {
        // SQL query with placeholders (?) for security
        String sql = "INSERT INTO books (isbn, title, author, publisher, total_copies, available_copies) VALUES (?, ?, ?, ?, ?, ?)";

        // Try-with-resources: Automatically closes the connection and statement
        try (Connection conn = DBConnection.getInstance().getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {

            // Mapping the Book object fields to the SQL placeholders (?)
            // 1st ? -> ISBN
            stmt.setString(1, book.getIsbn());
            // 2nd ? -> Title
            stmt.setString(2, book.getTitle());
            // 3rd ? -> Author
            stmt.setString(3, book.getAuthor());
            // 4th ? -> Publisher
            stmt.setString(4, book.getPublisher());
            // 5th ? -> Total Copies
            stmt.setInt(5, book.getTotalCopies());
            // 6th ? -> Available Copies (initially usually same as total)
            stmt.setInt(6, book.getAvailableCopies());

            // executeUpdate() executes commands that MODIFY data (INSERT, UPDATE, DELETE)
            stmt.executeUpdate();
        }
    }

    /**
     * =========================================================================================
     * METHOD: getAllBooks - Retrieve ALL books from the database
     * =========================================================================================
     * 
     * PURPOSE:
     * Returns a List containing every book record in the database.
     * 
     * @return List<Book> - A list of Book objects
     * @throws SQLException - If database access fails
     */
    public List<Book> getAllBooks() throws SQLException {
        // Create an empty list to store the results
        List<Book> books = new ArrayList<>();
        // Simple select query to get everything
        String sql = "SELECT * FROM books";

        try (Connection conn = DBConnection.getInstance().getConnection();
                // Since there are no parameters (?), we could use a simple Statement
                // But PreparedStatement is generally preferred for consistency
                Statement stmt = conn.createStatement();
                // ResultSet is the "table" returned by the query
                ResultSet rs = stmt.executeQuery(sql)) {

            // Loop through each row in the result set
            while (rs.next()) {
                // For each row, create a new Book object and add it to our list
                books.add(new Book(
                        rs.getInt("book_id"), // Extract column "book_id"
                        rs.getString("isbn"), // Extract column "isbn"
                        rs.getString("title"), // Extract column "title"
                        rs.getString("author"), // Extract column "author"
                        rs.getString("publisher"), // Extract column "publisher"
                        rs.getInt("total_copies"), // Extract column "total_copies"
                        rs.getInt("available_copies") // Extract column "available_copies"
                ));
            }
        }
        // Return the gathered list of books to the caller (usually LibraryService)
        return books;
    }

    /**
     * =========================================================================================
     * METHOD: getBookById - Find a specific book by its primary key
     * =========================================================================================
     * 
     * @param bookId - The ID of the book we want
     * @return Book - The found Book object, or null if not found
     */
    public Book getBookById(int bookId) throws SQLException {
        String sql = "SELECT * FROM books WHERE book_id = ?";
        try (Connection conn = DBConnection.getInstance().getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {

            // Set the ID to search for
            stmt.setInt(1, bookId);

            try (ResultSet rs = stmt.executeQuery()) {
                // If rs.next() is true, we found a match
                if (rs.next()) {
                    // Create and return the Book object from row data
                    return new Book(
                            rs.getInt("book_id"),
                            rs.getString("isbn"),
                            rs.getString("title"),
                            rs.getString("author"),
                            rs.getString("publisher"),
                            rs.getInt("total_copies"),
                            rs.getInt("available_copies"));
                }
            }
        }
        // If we reach here, no book was found with that ID
        return null;
    }

    /**
     * =========================================================================================
     * METHOD: updateAvailableCopies - Change the counts when a book is
     * borrowed/returned
     * =========================================================================================
     * 
     * PURPOSE:
     * This is critical! It updates the 'available_copies' column in the database.
     * 
     * @param bookId   - The ID of the book to update
     * @param newCount - The new number of copies available on the shelf
     */
    public void updateAvailableCopies(int bookId, int newCount) throws SQLException {
        // SQL Update statement
        String sql = "UPDATE books SET available_copies = ? WHERE book_id = ?";

        try (Connection conn = DBConnection.getInstance().getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {

            // Set the new count (?)
            stmt.setInt(1, newCount);
            // Identify which book to update (?)
            stmt.setInt(2, bookId);

            // Execute the update
            stmt.executeUpdate();
        }
    }

    /**
     * =========================================================================================
     * METHOD: searchBooks - SEARCH books by title or author keywords
     * =========================================================================================
     * 
     * PURPOSE:
     * Allows users to find books without knowing the exact title or ID.
     * Uses the SQL 'LIKE' operator for partial matches.
     * 
     * @param keyword - The search term (e.g., "Java", "Harry")
     * @return List<Book> - Matching books
     */
    public List<Book> searchBooks(String keyword) throws SQLException {
        List<Book> books = new ArrayList<>();
        // % is a wildcard in SQL. %keyword% means "match anything containing this word"
        String query = "SELECT * FROM books WHERE title LIKE ? OR author LIKE ?";

        try (Connection conn = DBConnection.getInstance().getConnection();
                PreparedStatement stmt = conn.prepareStatement(query)) {

            // Prepare the search term with wildcards
            String searchTerm = "%" + keyword + "%";
            // Set the placeholders
            stmt.setString(1, searchTerm);
            stmt.setString(2, searchTerm);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    books.add(new Book(
                            rs.getInt("book_id"),
                            rs.getString("isbn"),
                            rs.getString("title"),
                            rs.getString("author"),
                            rs.getString("publisher"),
                            rs.getInt("total_copies"),
                            rs.getInt("available_copies")));
                }
            }
        }
        return books;
    }
}
