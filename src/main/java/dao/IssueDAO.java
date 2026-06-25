package dao;

import model.IssueRecord;
import util.DBConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * =========================================================================================
 * ISSUEDAO CLASS - Data Access Object for Issue Records
 * =========================================================================================
 * 
 * PURPOSE:
 * This class tracks the borrowing history.
 * It handles the 'issue_records' table which links Users to Books.
 * 
 * REAL-WORLD ANALOGY:
 * This is the "Lending Log" or "Checkout Journal" where we record exactly
 * who took which book and when they brought it back.
 * 
 * DATABASE TABLE: issue_records
 * Columns:
 * - issue_id (PK)
 * - user_id (FK -> users)
 * - book_id (FK -> books)
 * - issue_date (Timestamp, default now)
 * - due_date (Timestamp, set by library policy)
 * - return_date (Timestamp, null until returned)
 * - status (VARCHAR: 'ISSUED' or 'RETURNED')
 * =========================================================================================
 */
public class IssueDAO {

    /**
     * =========================================================================================
     * METHOD: issueBook - Record a NEW borrowing transaction
     * =========================================================================================
     * 
     * @param userId - ID of the student/admin borrowing the book
     * @param bookId - ID of the book being borrowed
     * @throws SQLException - If database insert fails
     */
    public void issueBook(Connection conn, int userId, int bookId) throws SQLException {
        // We use 'ISSUED' as the initial status.
        // The issue_date column is usually set by CURRENT_TIMESTAMP by the DB itself.
        String sql = "INSERT INTO issue_records (user_id, book_id, status) VALUES (?, ?, 'ISSUED')";

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {

            // Fill in the IDs
            stmt.setInt(1, userId);
            stmt.setInt(2, bookId);

            // Execute the insert
            stmt.executeUpdate();
        }
    }

    /**
     * =========================================================================================
     * METHOD: returnBook - MARK an existing issue as returned
     * =========================================================================================
     * 
     * PURPOSE:
     * When a student returns a book, we update the status and record the actual
     * timestamp.
     * 
     * @param issueId - The ID of the transaction record to close
     */
    public void returnBook(Connection conn, int issueId) throws SQLException {
        // We update status to 'RETURNED'
        // AND set return_date to the exact moment the command runs in SQL.
        String sql = "UPDATE issue_records SET status = 'RETURNED', return_date = CURRENT_TIMESTAMP WHERE issue_id = ?";

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, issueId);
            stmt.executeUpdate();
        }
    }

    /**
     * =========================================================================================
     * METHOD: getActiveIssues - Find what a user currently has in their possession
     * =========================================================================================
     * 
     * @param userId - The ID of the user to check
     * @return List<IssueRecord> - A list of books NOT YET returned
     */
    public List<IssueRecord> getActiveIssues(Connection conn, int userId) throws SQLException {
        List<IssueRecord> list = new ArrayList<>();
        // Critical part: status = 'ISSUED' filters out books already returned
        String sql = "SELECT * FROM issue_records WHERE user_id = ? AND status = 'ISSUED'";

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, userId);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    // Convert DB row to IssueRecord object
                    list.add(new IssueRecord(
                            rs.getInt("issue_id"),
                            rs.getInt("user_id"),
                            rs.getInt("book_id"),
                            rs.getTimestamp("issue_date"),
                            rs.getTimestamp("due_date"),
                            rs.getTimestamp("return_date"),
                            rs.getString("status")));
                }
            }
        }
        return list;
    }

    /**
     * =========================================================================================
     * METHOD: getIssueById - Fetch details of a single transaction
     * =========================================================================================
     * 
     * @param issueId - Primary key to look up
     * @return IssueRecord or null
     */
    public IssueRecord getIssueById(Connection conn, int issueId) throws SQLException {
        String sql = "SELECT * FROM issue_records WHERE issue_id = ?";

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, issueId);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return new IssueRecord(
                            rs.getInt("issue_id"),
                            rs.getInt("user_id"),
                            rs.getInt("book_id"),
                            rs.getTimestamp("issue_date"),
                            rs.getTimestamp("due_date"),
                            rs.getTimestamp("return_date"),
                            rs.getString("status"));
                }
            }
        }
        return null;
    }

    public List<IssueRecord> getAllIssues(Connection conn) throws SQLException {
        List<IssueRecord> list = new ArrayList<>();
        String sql = "SELECT * FROM issue_records";

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    list.add(new IssueRecord(
                            rs.getInt("issue_id"),
                            rs.getInt("user_id"),
                            rs.getInt("book_id"),
                            rs.getTimestamp("issue_date"),
                            rs.getTimestamp("due_date"),
                            rs.getTimestamp("return_date"),
                            rs.getString("status")));
                }
            }
        }
        return list;
    }
}
