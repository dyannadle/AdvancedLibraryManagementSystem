package exception;

/**
 * =========================================================================================
 * LIBRARYEXCEPTION CLASS - Our Custom Error Type
 * =========================================================================================
 * 
 * PURPOSE:
 * Why create our own exception?
 * Because standard errors like 'SQLException' are too technical for regular
 * users.
 * They don't want to hear about "Result Set pointers" or "SQL Grammar".
 * 
 * They want to know: "The book is out of stock" or "You have too many books".
 * 
 * HOW IT WORKS:
 * This class inherits (extends) from the standard Java 'Exception' class.
 * This makes it a real exception that can be 'thrown' and 'caught'.
 * =========================================================================================
 */
public class LibraryException extends Exception {

    /**
     * CONSTRUCTOR 1: Basic Message
     * Used for intentional blocks (e.g., "Max books reached")
     * 
     * @param message - The text to show the user.
     */
    public LibraryException(String message) {
        // 'super' sends the message to the parent Exception class
        super(message);
    }

    /**
     * CONSTRUCTOR 2: Message + Original Problem
     * Used when a technical error happens that we want to "wrap" in a friendly
     * name.
     * 
     * @param message - Our friendly text.
     * @param cause   - The original error (e.g., the SQLException).
     */
    public LibraryException(String message, Throwable cause) {
        super(message, cause);
    }
}
