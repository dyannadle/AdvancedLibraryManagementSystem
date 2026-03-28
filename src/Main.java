import model.Book;
import model.IssueRecord;
import model.User;
import service.AuthService;
import service.LibraryService;
import exception.LibraryException;
import util.InputUtil;
import view.ConsoleView;

import java.util.List;
import java.util.Scanner;

/**
 * =========================================================================================
 * MAIN CLASS - The "Director" of the Movie
 * =========================================================================================
 * 
 * PURPOSE:
 * This is the entry point of the application.
 * It coordinates Between the View (User Input) and the Services (Business
 * Logic).
 * 
 * HOW IT WORKS:
 * 1. It starts an infinite loop (`while(true)`).
 * 2. It asks the View to show a menu.
 * 3. It asks InputUtil to get the user's choice.
 * 4. It asks Services to perform the action.
 * 5. It asks View to show the result.
 * =========================================================================================
 */
public class Main {

    // These are static because they belong to the program itself, not a specific
    // instance.
    private static AuthService authService = new AuthService();
    private static LibraryService libraryService = new LibraryService();
    private static Scanner scanner = new Scanner(System.in);

    // Helpers to make our life easier
    private static InputUtil input = new InputUtil(scanner);
    private static ConsoleView view = new ConsoleView();

    // This tracks who is currently sitting at the keyword.
    // If null -> logged out. If not null -> they are logged in.
    private static User currentUser = null;

    /**
     * THE BIG STARTING POINT
     */
    public static void main(String[] args) {
        view.showWelcomeMessage();

        // The Heartbeat of the App: It never stops until we say 'System.exit(0)'
        while (true) {
            if (currentUser == null) {
                // If no one is logged in, show the Login/Register menu
                showAuthMenu();
            } else {
                // If logged in, show the Dashboard
                showUserMenu();
            }
        }
    }

    /**
     * Menu for Login/Registering
     */
    private static void showAuthMenu() {
        view.showAuthMenu();
        String choice = input.readString("Choose an option: ");

        switch (choice) {
            case "1":
                handleLogin();
                break;
            case "2":
                handleRegister();
                break;
            case "3":
                view.showMessage("Goodbye!");
                System.exit(0); // This stops the whole program
                break;
            default:
                view.showError("Invalid option, please try again.");
        }
    }

    private static void handleLogin() {
        String username = input.readString("Enter Username: ");
        String password = input.readString("Enter Password: ");

        // Ask the Brain (AuthService) to check the DB
        User user = authService.login(username, password);

        // If returned user isn't null, save them as our current user
        if (user != null) {
            currentUser = user;
        }
    }

    private static void handleRegister() {
        String username = input.readString("Enter Desired Username: ");
        String password = input.readString("Enter Password: ");
        String role = input.readString("Enter Role (ADMIN/STUDENT): ").toUpperCase();

        // Only allow these two roles for now
        if (!role.equals("ADMIN") && !role.equals("STUDENT")) {
            view.showError("Invalid role! Must be ADMIN or STUDENT.");
            return;
        }

        authService.register(username, password, role);
    }

    /**
     * Menu shown once you are logged in
     */
    private static void showUserMenu() {
        view.showUserMenu(currentUser);
        String choice = input.readString("Choose an option: ");

        // Options everyone can use:
        if (choice.equals("1")) {
            viewAllBooks();
            return;
        }
        if (choice.equals("2")) {
            searchBooks();
            return;
        }
        if (choice.equals("6")) {
            currentUser = null; // Simply resetting to null logs the person out
            view.showMessage("Logged out.");
            return;
        }

        // Options that depend on your Role:
        if ("ADMIN".equals(currentUser.getRole())) {
            handleAdminChoice(choice);
        } else {
            handleStudentChoice(choice);
        }
    }

    private static void handleAdminChoice(String choice) {
        switch (choice) {
            case "3":
                addBook();
                break;
            case "4":
                view.showMessage("Feature coming soon in the Web version!");
                break;
            default:
                view.showError("Invalid option for Admin.");
        }
    }

    private static void handleStudentChoice(String choice) {
        switch (choice) {
            case "3":
                issueBook();
                break;
            case "4":
                returnBook();
                break;
            case "5":
                viewMyIssues();
                break;
            default:
                view.showError("Invalid option for Student.");
        }
    }

    // --- Core Logic Handlers ---

    private static void viewAllBooks() {
        List<Book> books = libraryService.getAllBooks();
        view.printBooks(books);
    }

    private static void searchBooks() {
        String keyword = input.readString("Enter title or author to search: ");
        List<Book> books = libraryService.searchBooks(keyword);
        view.printBooks(books);
    }

    private static void addBook() {
        String isbn = input.readString("Enter ISBN: ");
        String title = input.readString("Enter Title: ");
        String author = input.readString("Enter Author: ");
        String publisher = input.readString("Enter Publisher: ");
        int copies = input.readInt("Enter Total Copies (number): ");

        Book newBook = new Book(isbn, title, author, publisher, copies);
        libraryService.addNewBook(newBook);
    }

    private static void issueBook() {
        int bookId = input.readInt("Enter Book ID to issue: ");

        try {
            // This is the Service method that checks all the rules
            libraryService.issueBook(currentUser.getUserId(), bookId);
        } catch (LibraryException e) {
            // Catching 'LibraryException' lets us show a friendly error to the user
            view.showError("Issue Failed: " + e.getMessage());
        }
    }

    private static void returnBook() {
        int issueId = input.readInt("Enter Issue ID to return: ");

        try {
            libraryService.returnBook(issueId);
        } catch (LibraryException e) {
            view.showError("Return Failed: " + e.getMessage());
        }
    }

    private static void viewMyIssues() {
        List<IssueRecord> records = libraryService.getStudentIssues(currentUser.getUserId());
        view.printIssues(records);
    }
}
