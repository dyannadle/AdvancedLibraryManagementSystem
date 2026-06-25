package util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * =========================================================================================
 * DBCONNECTION CLASS - The "Bridge" to your Database
 * =========================================================================================
 * 
 * PURPOSE:
 * This class is responsible for establishing a connection between your Java
 * code
 * and the SQLite database file (`library.db`).
 * 
 * DESIGN PATTERN: SINGLETON
 * 1. Why? Because we only need ONE connection manager for the whole app.
 * 2. How?
 * - Private constructor (no one can say `new DBConnection()`).
 * - Static instance variable to hold the one copy.
 * - `getInstance()` method to access it.
 * 
 * JDBC (Java Database Connectivity):
 * This is the standard Java API to connect to databases.
 * =========================================================================================
 */
public class DBConnection {

    private static final String URL = "jdbc:sqlite:library.db";

    static {
        try {
            // Load the Driver once when the class is loaded
            Class.forName("org.sqlite.JDBC");
        } catch (ClassNotFoundException e) {
            System.err.println("JDBC Driver not found. Make sure you added the SQLite jar!");
        }
    }

    /**
     * @return A new active SQL Connection object.
     */
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL);
    }

    /**
     * Automatically initializes the database tables if they do not exist,
     * and seeds default accounts and sample books.
     */
    public static void initializeDatabase() {
        try (Connection conn = getConnection()) {
            java.sql.DatabaseMetaData dbm = conn.getMetaData();
            try (java.sql.ResultSet tables = dbm.getTables(null, null, "users", null)) {
                if (!tables.next()) {
                    System.out.println("Database tables not found. Initializing database from sql/schema.sql...");
                    
                    // Read schema file
                    java.nio.file.Path schemaPath = java.nio.file.Paths.get("sql", "schema.sql");
                    if (!java.nio.file.Files.exists(schemaPath)) {
                        System.err.println("schema.sql not found at " + schemaPath.toAbsolutePath());
                        return;
                    }
                    
                    String schema = new String(java.nio.file.Files.readAllBytes(schemaPath), java.nio.charset.StandardCharsets.UTF_8);
                    
                    // Split statements by semicolon
                    String[] statements = schema.split(";");
                    try (java.sql.Statement stmt = conn.createStatement()) {
                        for (String sql : statements) {
                            if (!sql.trim().isEmpty()) {
                                stmt.execute(sql);
                            }
                        }
                    }
                    System.out.println("Database schema created successfully.");
                    
                    // Seed initial data
                    seedData(conn);
                }
            }
        } catch (Exception e) {
            System.err.println("Error initializing database: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private static void seedData(Connection conn) throws SQLException {
        System.out.println("Seeding default data...");
        
        // Seed users
        String insertUser = "INSERT INTO users (username, password_hash, role) VALUES (?, ?, ?)";
        try (java.sql.PreparedStatement stmt = conn.prepareStatement(insertUser)) {
            // Seed Admin (admin / admin123)
            stmt.setString(1, "admin");
            stmt.setString(2, PasswordUtil.hashPassword("admin123"));
            stmt.setString(3, "ADMIN");
            stmt.executeUpdate();

            // Seed Student (student / student123)
            stmt.setString(1, "student");
            stmt.setString(2, PasswordUtil.hashPassword("student123"));
            stmt.setString(3, "STUDENT");
            stmt.executeUpdate();
        }

        // Seed books
        String insertBook = "INSERT INTO books (isbn, title, author, publisher, total_copies, available_copies) VALUES (?, ?, ?, ?, ?, ?)";
        try (java.sql.PreparedStatement stmt = conn.prepareStatement(insertBook)) {
            // Book 1
            stmt.setString(1, "978-0134685991");
            stmt.setString(2, "Effective Java");
            stmt.setString(3, "Joshua Bloch");
            stmt.setString(4, "Addison-Wesley");
            stmt.setInt(5, 5);
            stmt.setInt(6, 5);
            stmt.executeUpdate();

            // Book 2
            stmt.setString(1, "978-0132350884");
            stmt.setString(2, "Clean Code");
            stmt.setString(3, "Robert C. Martin");
            stmt.setString(4, "Prentice Hall");
            stmt.setInt(5, 3);
            stmt.setInt(6, 3);
            stmt.executeUpdate();
            
            // Book 3
            stmt.setString(1, "978-0596007126");
            stmt.setString(2, "Head First Design Patterns");
            stmt.setString(3, "Eric Freeman");
            stmt.setString(4, "O'Reilly Media");
            stmt.setInt(5, 4);
            stmt.setInt(6, 4);
            stmt.executeUpdate();
        }
        
        System.out.println("Database successfully seeded!");
        System.out.println(" -> Admin Account: admin / admin123");
        System.out.println(" -> Student Account: student / student123");
    }
}
