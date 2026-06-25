package model;

/**
 * =========================================================================================
 * BOOK MODEL CLASS - POJO (Plain Old Java Object)
 * =========================================================================================
 * 
 * PURPOSE:
 * This class represents a 'Book' entity in our Library Management System.
 * It models a physical book (or set of copies) that the library owns.
 * 
 * REAL-WORLD ANALOGY:
 * Think of this as a "catalog card" in a traditional library card catalog.
 * It describes the book and tracks how many copies we have.
 * 
 * KEY CONCEPT: Total vs Available Copies
 * - totalCopies: How many copies the library owns in total (never changes
 * unless we buy more)
 * - availableCopies: How many are currently on the shelf (decreases when
 * issued, increases when returned)
 * 
 * EXAMPLE:
 * - Library buys 5 copies of "Harry Potter" → totalCopies = 5, availableCopies
 * = 5
 * - Student borrows 2 copies → totalCopies = 5, availableCopies = 3
 * - Student returns 1 copy → totalCopies = 5, availableCopies = 4
 * 
 * DATABASE MAPPING:
 * This class maps to the 'books' table with columns:
 * - book_id (INT, PRIMARY KEY, AUTO_INCREMENT)
 * - isbn (VARCHAR, UNIQUE) - International Standard Book Number
 * - title (VARCHAR) - Name of the book
 * - author (VARCHAR) - Who wrote it
 * - publisher (VARCHAR) - Publishing company
 * - total_copies (INT) - Total owned by library
 * - available_copies (INT) - Currently available for borrowing
 * =========================================================================================
 */
public class Book {

    // =========================================================================================
    // PRIVATE FIELDS (Instance Variables)
    // =========================================================================================

    /**
     * Primary key from database. Uniquely identifies each book record.
     * AUTO_INCREMENT means database assigns this automatically.
     */
    private int bookId;

    /**
     * ISBN (International Standard Book Number)
     * A unique identifier for books worldwide, like a barcode.
     * Format examples: "978-3-16-148410-0" or "0-306-40615-2"
     * 
     * WHY STORE ISBN?
     * - Helps prevent duplicate entries
     * - Can be used to fetch book info from external APIs
     * - Industry standard for book identification
     */
    private String isbn;

    /**
     * The name/title of the book.
     * Example: "To Kill a Mockingbird"
     */
    private String title;

    /**
     * The author(s) who wrote the book.
     * Example: "Harper Lee"
     * Note: For simplicity, we store multiple authors as one string (e.g.,
     * "Author1, Author2")
     */
    private String author;

    /**
     * The publishing company that published this book.
     * Example: "Penguin Random House"
     */
    private String publisher;

    /**
     * Total number of copies the library owns.
     * This number should ONLY change when:
     * - Library purchases more copies (increase)
     * - Library removes damaged copies (decrease)
     * 
     * This does NOT change when books are issued/returned!
     */
    private int totalCopies;

    /**
     * Number of copies currently available for borrowing.
     * This number changes frequently:
     * - Decreases when a student issues a book
     * - Increases when a student returns a book
     * 
     * BUSINESS RULE: availableCopies should NEVER exceed totalCopies!
     * BUSINESS RULE: availableCopies should NEVER be negative!
     */
    private int availableCopies;

    // =========================================================================================
    // CONSTRUCTORS
    // =========================================================================================

    /**
     * DEFAULT CONSTRUCTOR (No arguments)
     * 
     * WHY NEEDED?
     * - Required by frameworks that use reflection (Spring, Hibernate)
     * - Allows creating empty Book object and populating fields later
     * 
     * USAGE:
     * Book book = new Book();
     * book.setTitle("1984");
     * book.setAuthor("George Orwell");
     */
    public Book() {
        // Empty - all fields get default values (0 for int, null for String)
    }

    /**
     * FULL CONSTRUCTOR (All fields - used when reading FROM database)
     * 
     * WHEN TO USE:
     * - When we retrieve a complete book record from the database
     * - When we already have all information including the database ID
     * 
     * @param bookId          - Database primary key (already assigned)
     * @param isbn            - International Standard Book Number
     * @param title           - Book title
     * @param author          - Author name(s)
     * @param publisher       - Publishing company
     * @param totalCopies     - Total copies owned
     * @param availableCopies - Currently available copies
     * 
     *                        USAGE:
     *                        // After: SELECT * FROM books WHERE book_id = 1
     *                        Book book = new Book(1, "978-0-06-112008-4", "To Kill
     *                        a Mockingbird",
     *                        "Harper Lee", "HarperCollins", 5, 3);
     */
    public Book(int bookId, String isbn, String title, String author, String publisher,
            int totalCopies, int availableCopies) {
        // Assign all parameters to corresponding fields
        this.bookId = bookId;
        this.isbn = isbn;
        this.title = title;
        this.author = author;
        this.publisher = publisher;
        this.totalCopies = totalCopies;
        this.availableCopies = availableCopies;
    }

    /**
     * NEW BOOK CONSTRUCTOR (For adding books TO database)
     * 
     * WHEN TO USE:
     * - When admin is adding a NEW book to the library
     * - Before inserting into database (no bookId yet)
     * - When we don't know the database ID yet
     * 
     * SMART DEFAULT:
     * Notice we set: availableCopies = totalCopies
     * This makes sense because when we first add a book, ALL copies are available!
     * 
     * @param isbn        - International Standard Book Number
     * @param title       - Book title
     * @param author      - Author name(s)
     * @param publisher   - Publishing company
     * @param totalCopies - How many copies library is adding
     * 
     *                    USAGE:
     *                    // Admin adds 10 copies of a new book
     *                    Book newBook = new Book("978-0-7432-7356-5", "1984",
     *                    "George Orwell",
     *                    "Signet Classic", 10);
     *                    bookDAO.insert(newBook); // Database will assign bookId
     */
    public Book(String isbn, String title, String author, String publisher, int totalCopies) {
        // Note: bookId is NOT set - database will auto-generate it
        this.isbn = isbn;
        this.title = title;
        this.author = author;
        this.publisher = publisher;
        this.totalCopies = totalCopies;

        // IMPORTANT: Initially, all copies are available since no one has borrowed yet
        this.availableCopies = totalCopies;
    }

    // =========================================================================================
    // GETTER METHODS (Accessors)
    // =========================================================================================
    // Allow other classes to READ the private fields

    /**
     * Get the book's unique database ID.
     * 
     * @return Primary key from books table
     */
    public int getBookId() {
        return bookId;
    }

    /**
     * Get the ISBN (International Standard Book Number).
     * 
     * @return ISBN string (e.g., "978-0-06-112008-4")
     */
    public String getIsbn() {
        return isbn;
    }

    /**
     * Get the book's title.
     * 
     * @return Title string
     */
    public String getTitle() {
        return title;
    }

    /**
     * Get the author's name.
     * 
     * @return Author string
     */
    public String getAuthor() {
        return author;
    }

    /**
     * Get the publisher's name.
     * 
     * @return Publisher string
     */
    public String getPublisher() {
        return publisher;
    }

    /**
     * Get total copies owned by library.
     * This represents the library's inventory count.
     * 
     * @return Total number of copies
     */
    public int getTotalCopies() {
        return totalCopies;
    }

    /**
     * Get currently available copies.
     * This is what students see when deciding if they can borrow.
     * 
     * @return Number of copies available for borrowing right now
     */
    public int getAvailableCopies() {
        return availableCopies;
    }

    // =========================================================================================
    // SETTER METHODS (Mutators)
    // =========================================================================================
    // Allow other classes to MODIFY the private fields

    /**
     * Set the book's database ID.
     * Usually called by DAO after inserting to set auto-generated ID.
     * 
     * @param bookId The database-assigned ID
     */
    public void setBookId(int bookId) {
        this.bookId = bookId;
    }

    /**
     * Set or update the ISBN.
     * 
     * @param isbn The new ISBN value
     */
    public void setIsbn(String isbn) {
        this.isbn = isbn;
    }

    /**
     * Set or update the book title.
     * 
     * @param title The new title
     */
    public void setTitle(String title) {
        this.title = title;
    }

    /**
     * Set or update the author.
     * 
     * @param author The new author name
     */
    public void setAuthor(String author) {
        this.author = author;
    }

    /**
     * Set or update the publisher.
     * 
     * @param publisher The new publisher name
     */
    public void setPublisher(String publisher) {
        this.publisher = publisher;
    }

    /**
     * Set or update total copies.
     * WHEN TO USE: When library purchases more copies or removes damaged ones.
     * 
     * @param totalCopies The new total count
     */
    public void setTotalCopies(int totalCopies) {
        this.totalCopies = totalCopies;
    }

    /**
     * Set or update available copies.
     * WHEN TO USE: When books are issued or returned.
     * WARNING: Business logic should ensure this never exceeds totalCopies!
     * 
     * @param availableCopies The new available count
     */
    public void setAvailableCopies(int availableCopies) {
        this.availableCopies = availableCopies;
    }

    // =========================================================================================
    // UTILITY METHODS
    // =========================================================================================

    /**
     * TOSTRING METHOD - Human-readable representation of this Book.
     * 
     * PURPOSE:
     * - Makes debugging easier
     * - Useful for logging
     * - Called automatically by System.out.println(book)
     * 
     * OUTPUT FORMAT:
     * "Book{bookId=1, isbn='978-0-06-112008-4', title='To Kill a Mockingbird',
     * author='Harper Lee', available=3}"
     * 
     * NOTE: We show 'available' instead of both totalCopies and availableCopies
     * because available is what users care about most!
     * 
     * @return Formatted string representation
     */
    @Override
    public String toString() {
        // Build a formatted string with key book information
        return "Book{" +
                "bookId=" + bookId + // Database ID
                ", isbn='" + isbn + '\'' + // ISBN in quotes
                ", title='" + title + '\'' + // Title in quotes
                ", author='" + author + '\'' + // Author in quotes
                ", available=" + availableCopies + // Most important info!
                '}';
        // Note: We omit publisher and totalCopies for brevity
    }
}
