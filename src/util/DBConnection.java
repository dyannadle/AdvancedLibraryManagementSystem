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
    // This variable holds the only instance of DBConnection allowed to exist.
    private static DBConnection instance;

    // This is the actual live connection link to the database.
    private Connection connection;

    // The "Address" of the database file.
    // 'jdbc:sqlite:' tells Java we are using the SQLite driver.
    // 'library.db' is the name of the file on your computer.
    private static final String URL = "jdbc:sqlite:library.db";

    /**
     * PRIVATE CONSTRUCTOR
     * Runs once when we first call `getInstance()`.
     */
    private DBConnection() {
        try {
            // STEP 1: Load the Driver
            // We tell Java to look for the "SQLite JDBC" software in your project.
            Class.forName("org.sqlite.JDBC");

            // STEP 2: Open the connection
            // We ask the DriverManager to give us a link to the file at 'URL'.
            this.connection = DriverManager.getConnection(URL);

            System.out.println("Database connected successfully.");
        } catch (ClassNotFoundException e) {
            // This happens if the SQLite JAR file is missing from your project.
            System.err.println("JDBC Driver not found. Make sure you added the SQLite jar!");
        } catch (SQLException e) {
            // This happens if the file 'library.db' is locked or corrupted.
            System.err.println("Could not connect to database: " + e.getMessage());
        }
    }

    /**
     * =========================================================================================
     * METHOD: getInstance - The only way to get this object
     * =========================================================================================
     */
    public static synchronized DBConnection getInstance() {
        // If it's the very first time...
        if (instance == null) {
            // ...run the constructor!
            instance = new DBConnection();
        } else {
            // If it already exists, check if the connection is still "alive"
            try {
                if (instance.getConnection() == null || instance.getConnection().isClosed()) {
                    // If it died (rare for SQLite), restart it.
                    instance = new DBConnection();
                }
            } catch (SQLException e) {
                instance = new DBConnection();
            }
        }
        // Return the one-and-only manager.
        return instance;
    }

    /**
     * @return The active SQL Connection object.
     */
    public Connection getConnection() {
        return connection;
    }
}
