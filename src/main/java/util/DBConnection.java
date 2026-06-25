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
}
