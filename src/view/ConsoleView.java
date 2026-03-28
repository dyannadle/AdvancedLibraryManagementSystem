package view;

import model.Book;
import model.IssueRecord;
import model.User;
import java.util.List;

/**
 * =========================================================================================
 * CONSOLEVIEW CLASS - The "Face" of the Application
 * =========================================================================================
 * 
 * PURPOSE:
 * This class is responsible for EVERYTHING the user sees on the screen.
 * It contains all the `System.out.println` statements used to draw menus
 * and display data tables.
 * 
 * DESIGN PHILOSOPHY:
 * We want a "Clean Separation of Concerns".
 * - DAOs handle Data.
 * - Services handle Logic.
 * - This View class handles Presentation.
 * 
 * If we ever wanted to change the text or layout, we only change this file!
 * =========================================================================================
 */
public class ConsoleView {

    // Simple greeting shown when the app starts
    public void showWelcomeMessage() {
        System.out.println("=== Welcome to Advanced Library Management System ===");
    }

    /**
     * Shows the menu for people NOT logged in.
     */
    public void showAuthMenu() {
        System.out.println("\n--- Auth Menu ---");
        System.out.println("1. Login");
        System.out.println("2. Register");
        System.out.println("3. Exit");
    }

    /**
     * Shows a different menu depending on who is logged in.
     * 
     * @param user - The logged-in person (tells us their Role)
     */
    public void showUserMenu(User user) {
        System.out.println("\n--- Main Menu (" + user.getRole() + ") ---");
        System.out.println("1. View All Books");
        System.out.println("2. Search Books");

        // Logic check: Only show Admin options if the user is an ADMIN
        if ("ADMIN".equals(user.getRole())) {
            System.out.println("3. Add New Book");
            System.out.println("4. View All Issues (Not implemented)");
        } else {
            // Otherwise show Student options
            System.out.println("3. Issue a Book");
            System.out.println("4. Return a Book");
            System.out.println("5. View My Issues");
        }
        System.out.println("6. Logout");
    }

    /**
     * Draws a nice table to display multiple books.
     * 
     * @param books - The list of books to print
     */
    public void printBooks(List<Book> books) {
        if (books == null || books.isEmpty()) {
            System.out.println("No books found.");
            return;
        }

        System.out.println("\n--- Book List ---");
        // String.format helps us create columns. %-30s means "string with 30 spaces
        // width"
        System.out.println(String.format("%-5s %-30s %-20s %-10s", "ID", "Title", "Author", "Avail"));
        System.out.println("---------------------------------------------------------------------");

        for (Book b : books) {
            System.out.println(String.format("%-5d %-30s %-20s %-10d",
                    b.getBookId(),
                    truncate(b.getTitle(), 30), // Don't let long titles break the table
                    truncate(b.getAuthor(), 20),
                    b.getAvailableCopies()));
        }
    }

    /**
     * Prints a record of what books are borrowed.
     */
    public void printIssues(List<IssueRecord> issues) {
        if (issues == null || issues.isEmpty()) {
            System.out.println("No active issues found.");
            return;
        }
        System.out.println("\n--- Issue Records ---");
        for (IssueRecord r : issues) {
            System.out.println("Issue ID: " + r.getIssueId() +
                    " | Book ID: " + r.getBookId() +
                    " | Date: " + r.getIssueDate() +
                    " | Status: " + r.getStatus());
        }
    }

    // Common standard messages
    public void showMessage(String message) {
        System.out.println(">> " + message);
    }

    public void showError(String error) {
        System.out.println("!! ERROR: " + error);
    }

    /**
     * HELPER: Truncate
     * If a title is 100 characters long, it will ruin our table columns.
     * This method cuts it off and adds "..." if it's too long.
     */
    private String truncate(String str, int width) {
        if (str == null)
            return "";
        if (str.length() > width) {
            return str.substring(0, width - 3) + "...";
        }
        return str;
    }
}
