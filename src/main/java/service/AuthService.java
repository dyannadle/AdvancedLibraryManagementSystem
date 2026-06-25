package service;

import dao.UserDAO;
import model.User;
import util.PasswordUtil;
import java.sql.Connection;
import java.sql.SQLException;
import util.DBConnection;

/**
 * =========================================================================================
 * AUTHSERVICE CLASS - The "Security Officer" of the Application
 * =========================================================================================
 * 
 * PURPOSE:
 * This class handles all logic related to Users: Joining (Registering) and
 * Entry (Logging in).
 * 
 * ROLE IN ARCHITECTURE:
 * It sits in the SERVICE LAYER (The Brain).
 * - It doesn't know HOW the database works (that's the DAO's job).
 * - It doesn't know HOW the screen looks (that's the View's job).
 * - It just handles the "Rules" (e.g., "Passwords must be secure", "Usernames
 * must be unique").
 * =========================================================================================
 */
public class AuthService {

    // Variable to hold the DAO (Data Access Object)
    // We need this to ask the database questions.
    private UserDAO userDAO;

    /**
     * CONSTRUCTOR - Setup the service
     */
    public AuthService() {
        // Initialize the DAO so we can use it throughout this class.
        this.userDAO = new UserDAO();
    }

    /**
     * =========================================================================================
     * METHOD: register - Sign up a new user
     * =========================================================================================
     * 
     * @param username - The name the user wants
     * @param password - The secret password (plain text initially)
     * @param role     - Who is this? "ADMIN" or "STUDENT"
     * @return User - The created user object, or null if registration failed
     */
    public User register(String username, String password, String role) {
        try (Connection conn = DBConnection.getConnection()) {
            // STEP 1: Rule - Duplicate names not allowed
            // We ask the DAO "Does this name exist?"
            User existingUser = userDAO.getUserByUsername(conn, username);

            // If found (not null), registration cannot proceed
            if (existingUser != null) {
                System.out.println("Registration Failed: Username '" + username + "' already exists.");
                return null;
            }

            // STEP 2: Rule - Never store real passwords!
            // We convert "mypassword123" into a scrambled "hash" like "$2a$10$X..."
            // This is for security. Even if a hacker steals our DB, they won't see your
            // password.
            String hashedPassword = PasswordUtil.hashPassword(password);

            // STEP 3: Create the "Package" (Object)
            // We bundle the info into a User object
            User newUser = new User(username, hashedPassword, role);

            // STEP 4: Hand it to the DAO to save permanently
            userDAO.addUser(conn, newUser);

            System.out.println("User registered successfully!");
            return newUser;

        } catch (SQLException e) {
            // If the database connection breaks or is offline
            System.out.println("Database Error during registration: " + e.getMessage());
            return null;
        }
    }

    /**
     * =========================================================================================
     * METHOD: login - Authenticate an existing user
     * =========================================================================================
     * 
     * @param username - Typed username
     * @param password - Typed password (plain text)
     * @return User - The logged in User object if successful
     */
    public User login(String username, String password) {
        try (Connection conn = DBConnection.getConnection()) {
            // STEP 1: Find the user in the database
            User user = userDAO.getUserByUsername(conn, username);

            // If user is null, the name doesn't exist in our records
            if (user == null) {
                System.out.println("Login Failed: User not found.");
                return null;
            }

            // STEP 2: Verification
            // We cannot just compare strings (plain_pwd == hash).
            // We must use the bcrypt library to check if the typed password
            // matches the scrambled hash in our DB.
            boolean isMatch = PasswordUtil.checkPassword(password, user.getPasswordHash());

            if (isMatch) {
                // Success!
                System.out.println("Login Successful! Welcome, " + user.getUsername());
                return user;
            } else {
                // Wrong password
                System.out.println("Login Failed: Incorrect password.");
                return null;
            }

        } catch (SQLException e) {
            System.out.println("Database Error during login: " + e.getMessage());
            return null;
        }
    }
}
