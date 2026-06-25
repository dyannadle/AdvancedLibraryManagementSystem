import controller.AuthController;
import controller.BookController;
import controller.IssueController;
import io.javalin.Javalin;
import service.AuthService;
import service.LibraryService;
import util.DBConnection;

public class Main {
    public static void main(String[] args) {
        // Initialize Database
        try {
            DBConnection.getConnection().close();
            System.out.println("Database connection established.");
        } catch (Exception e) {
            System.err.println("Failed to initialize database: " + e.getMessage());
            return;
        }

        // Initialize Services
        AuthService authService = new AuthService();
        LibraryService libraryService = new LibraryService();

        // Initialize Controllers
        AuthController authController = new AuthController(authService);
        BookController bookController = new BookController(libraryService);
        IssueController issueController = new IssueController(libraryService);

        // Start Javalin App
        Javalin app = Javalin.create(config -> {
            config.bundledPlugins.enableCors(cors -> cors.addRule(it -> it.anyHost()));
        }).start(7000);

        // Define Routes
        app.post("/api/login", authController::login);
        app.post("/api/register", authController::register);

        app.get("/api/books", bookController::getAllBooks);
        app.post("/api/books", bookController::addBook);

        app.get("/api/issues", issueController::getAllIssues);
        app.get("/api/issues/user/{userId}", issueController::getStudentIssues);
        app.post("/api/issues/issue", issueController::issueBook);
        app.post("/api/issues/return", issueController::returnBook);

        System.out.println("Advanced Library Management System API started on http://localhost:7000");
    }
}
