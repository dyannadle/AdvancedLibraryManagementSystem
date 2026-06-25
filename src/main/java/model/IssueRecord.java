package model;

import java.sql.Timestamp;

/**
 * =========================================================================================
 * ISSUERECORD MODEL CLASS - Transaction Log
 * =========================================================================================
 * 
 * PURPOSE:
 * This class represents a book borrowing transaction - a "receipt" or "log
 * entry"
 * that records when a student borrows a book and when they return it.
 * 
 * REAL-WORLD ANALOGY:
 * Think of this like a library checkout card that tracks:
 * - WHO borrowed the book (userId)
 * - WHAT book they borrowed (bookId)
 * - WHEN they borrowed it (issueDate)
 * - WHEN it's due back (dueDate)
 * - WHEN they actually returned it (returnDate)
 * - Current STATUS (ISSUED or RETURNED)
 * 
 * LIFECYCLE OF AN ISSUERECORD:
 * 1. Student borrows book → New IssueRecord created with status="ISSUED",
 * returnDate=null
 * 2. Student returns book → Same IssueRecord updated with status="RETURNED",
 * returnDate=now
 * 
 * WHY KEEP RETURNED RECORDS?
 * - Historical tracking (who borrowed what and when)
 * - Generate reports (most popular books, frequent borrowers)
 * - Calculate late fees (if dueDate < returnDate)
 * - Audit trail for library management
 * 
 * DATABASE MAPPING:
 * This class maps to the 'issue_records' table with columns:
 * - issue_id (INT, PRIMARY KEY, AUTO_INCREMENT)
 * - user_id (INT, FOREIGN KEY → users.user_id)
 * - book_id (INT, FOREIGN KEY → books.book_id)
 * - issue_date (TIMESTAMP) - When book was borrowed
 * - due_date (TIMESTAMP) - When book should be returned
 * - return_date (TIMESTAMP, NULL) - When book was actually returned (NULL if
 * still borrowed)
 * - status (VARCHAR) - "ISSUED" or "RETURNED"
 * =========================================================================================
 */
public class IssueRecord {

    // =========================================================================================
    // PRIVATE FIELDS (Instance Variables)
    // =========================================================================================

    /**
     * Primary key from database. Uniquely identifies each borrowing transaction.
     * AUTO_INCREMENT means database assigns this automatically.
     */
    private int issueId;

    /**
     * FOREIGN KEY: References users.user_id
     * Identifies WHO borrowed the book.
     * 
     * IMPORTANT: This is just the ID number, not the full User object.
     * If we need full user details, we'd do a JOIN query or separate lookup.
     * 
     * Example: userId = 5 means the user with user_id=5 borrowed this book
     */
    private int userId;

    /**
     * FOREIGN KEY: References books.book_id
     * Identifies WHAT book was borrowed.
     * 
     * IMPORTANT: This is just the ID number, not the full Book object.
     * If we need full book details, we'd do a JOIN query or separate lookup.
     * 
     * Example: bookId = 12 means the book with book_id=12 was borrowed
     */
    private int bookId;

    /**
     * WHEN the book was borrowed (checked out).
     * Automatically set to current time when record is created.
     * 
     * java.sql.Timestamp includes both date AND time:
     * Example: "2024-01-15 14:30:00"
     */
    private Timestamp issueDate;

    /**
     * WHEN the book should be returned (deadline).
     * Typically calculated as: issueDate + 14 days (or library's policy)
     * 
     * Can be NULL if library doesn't enforce due dates.
     * Used to calculate if book is overdue: (current_time > dueDate)
     * 
     * Example: If issued on Jan 1, dueDate might be Jan 15
     */
    private Timestamp dueDate;

    /**
     * WHEN the book was actually returned.
     * 
     * IMPORTANT: This is NULL while book is still borrowed!
     * Only gets set when student returns the book.
     * 
     * LOGIC:
     * - returnDate == null → Book is currently borrowed (status = "ISSUED")
     * - returnDate != null → Book has been returned (status = "RETURNED")
     * 
     * LATE FEE CALCULATION:
     * If returnDate > dueDate, the book was returned late!
     */
    private Timestamp returnDate;

    /**
     * Current status of this borrowing transaction.
     * 
     * VALID VALUES:
     * - "ISSUED" → Book is currently borrowed (returnDate is NULL)
     * - "RETURNED" → Book has been returned (returnDate is set)
     * 
     * WHY HAVE STATUS WHEN WE HAVE RETURNDATE?
     * - Makes queries easier: SELECT * FROM issue_records WHERE status='ISSUED'
     * - More explicit and readable than checking if returnDate IS NULL
     * - Could extend to other statuses: "OVERDUE", "LOST", etc.
     */
    private String status;

    // =========================================================================================
    // CONSTRUCTORS
    // =========================================================================================

    /**
     * DEFAULT CONSTRUCTOR (No arguments)
     * 
     * WHY NEEDED?
     * - Required by frameworks using reflection
     * - Allows creating empty IssueRecord and populating fields later
     * 
     * USAGE:
     * IssueRecord record = new IssueRecord();
     * record.setUserId(5);
     * record.setBookId(12);
     */
    public IssueRecord() {
        // Empty - fields get default values
    }

    /**
     * FULL CONSTRUCTOR (All fields - used when reading FROM database)
     * 
     * WHEN TO USE:
     * - When retrieving complete records from database
     * - When we have all information including database-generated ID
     * 
     * @param issueId    - Database primary key (already assigned)
     * @param userId     - Foreign key to users table (who borrowed)
     * @param bookId     - Foreign key to books table (what was borrowed)
     * @param issueDate  - When book was borrowed
     * @param dueDate    - When book should be returned (can be null)
     * @param returnDate - When book was actually returned (null if still borrowed)
     * @param status     - Current status ("ISSUED" or "RETURNED")
     * 
     *                   USAGE:
     *                   // After: SELECT * FROM issue_records WHERE issue_id = 1
     *                   IssueRecord record = new IssueRecord(1, 5, 12, issueTS,
     *                   dueTS, null, "ISSUED");
     */
    public IssueRecord(int issueId, int userId, int bookId, Timestamp issueDate,
            Timestamp dueDate, Timestamp returnDate, String status) {
        // Assign all parameters to corresponding fields
        this.issueId = issueId;
        this.userId = userId;
        this.bookId = bookId;
        this.issueDate = issueDate;
        this.dueDate = dueDate;
        this.returnDate = returnDate;
        this.status = status;
    }

    // =========================================================================================
    // GETTER METHODS (Accessors)
    // =========================================================================================
    // Allow other classes to READ the private fields

    /**
     * Get the unique transaction ID.
     * 
     * @return Primary key from issue_records table
     */
    public int getIssueId() {
        return issueId;
    }

    /**
     * Get the ID of the user who borrowed the book.
     * 
     * @return Foreign key to users table
     */
    public int getUserId() {
        return userId;
    }

    /**
     * Get the ID of the book that was borrowed.
     * 
     * @return Foreign key to books table
     */
    public int getBookId() {
        return bookId;
    }

    /**
     * Get when the book was borrowed.
     * 
     * @return Timestamp of checkout
     */
    public Timestamp getIssueDate() {
        return issueDate;
    }

    /**
     * Get when the book is due back.
     * 
     * @return Timestamp of due date (can be null)
     */
    public Timestamp getDueDate() {
        return dueDate;
    }

    /**
     * Get when the book was actually returned.
     * 
     * @return Timestamp of return (null if still borrowed)
     */
    public Timestamp getReturnDate() {
        return returnDate;
    }

    /**
     * Get the current status of this transaction.
     * 
     * @return "ISSUED" or "RETURNED"
     */
    public String getStatus() {
        return status;
    }

    // =========================================================================================
    // SETTER METHODS (Mutators)
    // =========================================================================================
    // Allow other classes to MODIFY the private fields

    /**
     * Set the transaction ID.
     * Usually called by DAO after inserting to set auto-generated ID.
     * 
     * @param issueId The database-assigned ID
     */
    public void setIssueId(int issueId) {
        this.issueId = issueId;
    }

    /**
     * Set which user borrowed the book.
     * 
     * @param userId Foreign key to users table
     */
    public void setUserId(int userId) {
        this.userId = userId;
    }

    /**
     * Set which book was borrowed.
     * 
     * @param bookId Foreign key to books table
     */
    public void setBookId(int bookId) {
        this.bookId = bookId;
    }

    /**
     * Set when the book was borrowed.
     * 
     * @param issueDate Timestamp of checkout
     */
    public void setIssueDate(Timestamp issueDate) {
        this.issueDate = issueDate;
    }

    /**
     * Set when the book is due back.
     * 
     * @param dueDate Timestamp of deadline
     */
    public void setDueDate(Timestamp dueDate) {
        this.dueDate = dueDate;
    }

    /**
     * Set when the book was returned.
     * WHEN TO USE: When student returns a book, set this to current time.
     * 
     * @param returnDate Timestamp of return (or null if not yet returned)
     */
    public void setReturnDate(Timestamp returnDate) {
        this.returnDate = returnDate;
    }

    /**
     * Set the transaction status.
     * WHEN TO USE:
     * - Set to "ISSUED" when book is borrowed
     * - Set to "RETURNED" when book is returned
     * 
     * @param status "ISSUED" or "RETURNED"
     */
    public void setStatus(String status) {
        this.status = status;
    }

    // =========================================================================================
    // UTILITY METHODS
    // =========================================================================================

    /**
     * TOSTRING METHOD - Human-readable representation of this IssueRecord.
     * 
     * PURPOSE:
     * - Makes debugging easier
     * - Useful for logging transactions
     * - Called automatically by System.out.println(record)
     * 
     * OUTPUT FORMAT:
     * "IssueRecord{issueId=1, userId=5, bookId=12, status='ISSUED'}"
     * 
     * NOTE: We only show the most important fields for brevity.
     * Dates are omitted to keep output concise.
     * 
     * @return Formatted string representation
     */
    @Override
    public String toString() {
        // Build a formatted string with key transaction information
        return "IssueRecord{" +
                "issueId=" + issueId + // Transaction ID
                ", userId=" + userId + // Who borrowed
                ", bookId=" + bookId + // What was borrowed
                ", status='" + status + '\'' + // Current status
                '}';
        // Note: Dates are omitted for brevity - add them if needed for debugging
    }
}
