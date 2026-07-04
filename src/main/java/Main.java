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
            DBConnection.initializeDatabase();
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
        int port = Integer.parseInt(System.getenv().getOrDefault("PORT", "7000"));
        Javalin app = Javalin.create(config -> {
            config.bundledPlugins.enableCors(cors -> cors.addRule(it -> it.anyHost()));
        }).start(port);

        // Security Filter
        app.before(ctx -> {
            String path = ctx.path();
            // Allow public access to login, register, and GET books
            if (path.startsWith("/api/login") || path.startsWith("/api/register") || 
               (path.startsWith("/api/books") && ctx.method().name().equals("GET"))) {
                return;
            }

            // Secure all other routes
            String authHeader = ctx.header("Authorization");
            if (authHeader == null || !authHeader.startsWith("Bearer ")) {
                throw new io.javalin.http.UnauthorizedResponse("Missing or invalid Authorization header");
            }

            String token = authHeader.substring(7);
            com.auth0.jwt.interfaces.DecodedJWT decodedJWT = util.JwtUtil.verifyToken(token);
            if (decodedJWT == null) {
                throw new io.javalin.http.UnauthorizedResponse("Invalid or expired token");
            }

            // Store user info in context for controllers
            ctx.attribute("userId", decodedJWT.getClaim("userId").asInt());
            ctx.attribute("role", decodedJWT.getClaim("role").asString());
        });

        // Define Routes
        app.post("/api/login", authController::login);
        app.post("/api/register", authController::register);

        app.get("/api/books", bookController::getAllBooks);
        app.post("/api/books", bookController::addBook);

        app.get("/api/issues", issueController::getAllIssues);
        app.get("/api/issues/user/{userId}", issueController::getStudentIssues);
        app.post("/api/issues/issue", issueController::issueBook);
        app.post("/api/issues/return", issueController::returnBook);

        System.out.println("Advanced Library Management System API started on port: " + port);
    }
}
