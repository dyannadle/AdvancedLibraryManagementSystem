package model;

import java.sql.Timestamp;

/**
 * =========================================================================================
 * USER MODEL CLASS - POJO (Plain Old Java Object)
 * =========================================================================================
 * 
 * PURPOSE:
 * This class represents a 'User' entity in our Library Management System.
 * It's a MODEL class, meaning it's a simple data container that mirrors the
 * 'users' table
 * in our database.
 * 
 * DESIGN PATTERN: POJO (Plain Old Java Object)
 * - No business logic, just data storage
 * - Private fields with public getters/setters (Encapsulation)
 * - Multiple constructors for different use cases
 * 
 * WHY ENCAPSULATION?
 * By making fields private and providing getters/setters, we:
 * 1. Control how data is accessed and modified
 * 2. Can add validation in setters if needed later
 * 3. Follow Java Bean conventions (required by many frameworks)
 * 
 * DATABASE MAPPING:
 * This class maps to the 'users' table with columns:
 * - user_id (INT, PRIMARY KEY, AUTO_INCREMENT)
 * - username (VARCHAR, UNIQUE)
 * - password_hash (VARCHAR) - stores BCrypt hashed password
 * - role (VARCHAR) - either "ADMIN", "STUDENT", "LIBRARIAN", or "MASTERADMIN"
 * - created_at (TIMESTAMP) - when the user registered
 * =========================================================================================
 */
public class User {

    // =========================================================================================
    // PRIVATE FIELDS (Instance Variables)
    // =========================================================================================
    // These are private to enforce ENCAPSULATION - other classes cannot directly
    // access them.
    // They can only be accessed through getter/setter methods below.

    /**
     * Primary key from database. Uniquely identifies each user.
     * AUTO_INCREMENT in database means this is assigned automatically when a new
     * user is inserted.
     */
    private int userId;

    /**
     * The login name chosen by the user. Must be unique across all users.
     * This is what the user types when logging in.
     */
    private String username;

    /**
     * The HASHED password, NOT the plain text password.
     * We NEVER store actual passwords - only their BCrypt hash.
     * Example: "password123" becomes
     * "$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy"
     */
    private String passwordHash;

    /**
     * The user's role in the system. Determines what actions they can perform.
     * Valid values: "ADMIN", "STUDENT", "LIBRARIAN", "MASTERADMIN"
     * Used for authorization checks throughout the application.
     */
    private String role;

    /**
     * Timestamp of when this user account was created.
     * java.sql.Timestamp is used because it maps directly to SQL TIMESTAMP type.
     * Automatically set by database using CURRENT_TIMESTAMP.
     */
    private Timestamp createdAt;

    // =========================================================================================
    // CONSTRUCTORS
    // =========================================================================================
    // Multiple constructors allow us to create User objects in different scenarios.

    /**
     * DEFAULT CONSTRUCTOR (No arguments)
     * 
     * WHY DO WE NEED THIS?
     * - Required by some frameworks (like Spring, Hibernate) that use reflection
     * - Allows creating an empty User object and then setting fields one by one
     * - Java Bean specification requires a no-arg constructor
     * 
     * USAGE EXAMPLE:
     * User user = new User();
     * user.setUsername("john");
     * user.setRole("STUDENT");
     */
    public User() {
        // Empty body - all fields will have default values (0 for int, null for
        // objects)
    }

    /**
     * FULL CONSTRUCTOR (All fields)
     * 
     * WHEN TO USE:
     * - When reading a complete user record FROM the database
     * - When we have all the information including the database-generated ID
     * 
     * PARAMETERS:
     * 
     * @param userId       - The database primary key (already assigned)
     * @param username     - The user's login name
     * @param passwordHash - The BCrypt hashed password
     * @param role         - The user's role (ADMIN/STUDENT/etc.)
     * @param createdAt    - When the account was created
     * 
     *                     USAGE EXAMPLE:
     *                     // After executing: SELECT * FROM users WHERE user_id = 1
     *                     User user = new User(1, "john_doe", "$2a$10$...",
     *                     "STUDENT", timestamp);
     */
    public User(int userId, String username, String passwordHash, String role, Timestamp createdAt) {
        // 'this' keyword refers to the current object's fields
        // It's needed here because parameter names match field names
        this.userId = userId;
        this.username = username;
        this.passwordHash = passwordHash;
        this.role = role;
        this.createdAt = createdAt;
    }

    /**
     * REGISTRATION CONSTRUCTOR (For new users)
     * 
     * WHEN TO USE:
     * - When creating a NEW user account (registration)
     * - Before inserting into database (no userId yet - database will generate it)
     * - createdAt will be set by database automatically
     * 
     * PARAMETERS:
     * 
     * @param username     - The desired login name
     * @param passwordHash - The BCrypt hashed password (already hashed by
     *                     PasswordUtil)
     * @param role         - The role being assigned (ADMIN/STUDENT/etc.)
     * 
     *                     USAGE EXAMPLE:
     *                     String hashedPwd =
     *                     PasswordUtil.hashPassword("password123");
     *                     User newUser = new User("jane_doe", hashedPwd,
     *                     "STUDENT");
     *                     userDAO.insert(newUser); // Database assigns userId and
     *                     createdAt
     */
    public User(String username, String passwordHash, String role) {
        // Note: userId and createdAt are NOT set here
        // They will be assigned by the database when we INSERT this user
        this.username = username;
        this.passwordHash = passwordHash;
        this.role = role;
    }

    // =========================================================================================
    // GETTER METHODS (Accessors)
    // =========================================================================================
    // These methods allow OTHER classes to READ the private fields.
    // They follow the naming convention: get + FieldName (with first letter
    // capitalized)

    /**
     * Returns the user's unique database ID.
     * 
     * @return The primary key value from the users table
     */
    public int getUserId() {
        return userId; // Simply return the private field's value
    }

    /**
     * Returns the user's login username.
     * 
     * @return The username string
     */
    public String getUsername() {
        return username;
    }

    /**
     * Returns the BCrypt hashed password.
     * WARNING: This is the HASH, not the actual password!
     * 
     * @return The password hash string (e.g., "$2a$10$...")
     */
    public String getPasswordHash() {
        return passwordHash;
    }

    /**
     * Returns the user's role in the system.
     * 
     * @return Role string: "ADMIN", "STUDENT", "LIBRARIAN", or "MASTERADMIN"
     */
    public String getRole() {
        return role;
    }

    /**
     * Returns when this user account was created.
     * 
     * @return Timestamp object representing the creation date/time
     */
    public Timestamp getCreatedAt() {
        return createdAt;
    }

    // =========================================================================================
    // SETTER METHODS (Mutators)
    // =========================================================================================
    // These methods allow OTHER classes to MODIFY the private fields.
    // They follow the naming convention: set + FieldName (with first letter
    // capitalized)

    /**
     * Sets the user's database ID.
     * Typically called by DAO after inserting a new user to set the auto-generated
     * ID.
     * 
     * @param userId The new user ID value
     */
    public void setUserId(int userId) {
        this.userId = userId; // 'this.userId' = field, 'userId' = parameter
    }

    /**
     * Sets or updates the username.
     * 
     * @param username The new username
     */
    public void setUsername(String username) {
        this.username = username;
    }

    /**
     * Sets or updates the password hash.
     * IMPORTANT: Always pass a HASHED password, never plain text!
     * 
     * @param passwordHash The BCrypt hashed password
     */
    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    /**
     * Sets or updates the user's role.
     * 
     * @param role The new role (should be validated before calling this)
     */
    public void setRole(String role) {
        this.role = role;
    }

    /**
     * Sets the creation timestamp.
     * Usually only set once when reading from database.
     * 
     * @param createdAt The timestamp when the account was created
     */
    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }

    // =========================================================================================
    // UTILITY METHODS
    // =========================================================================================

    /**
     * TOSTRING METHOD - Provides a human-readable representation of this User
     * object.
     * 
     * WHY OVERRIDE TOSTRING?
     * - By default, Object.toString() returns something like "User@4e25154f" (not
     * useful!)
     * - Our version returns: "User{userId=1, username='john_doe', role='STUDENT'}"
     * - Makes debugging easier when we print objects
     * 
     * @Override annotation tells Java we're replacing the inherited toString()
     *           method
     * 
     *           USAGE:
     *           User user = new User(1, "john", "hash", "STUDENT", timestamp);
     *           System.out.println(user); // Automatically calls toString()
     *           // Output: User{userId=1, username='john', role='STUDENT'}
     * 
     *           SECURITY NOTE:
     *           We deliberately DON'T include passwordHash in the output for
     *           security reasons!
     * 
     * @return A formatted string representation of this User
     */
    @Override
    public String toString() {
        // Using string concatenation to build the output
        // The + operator joins strings together
        return "User{" +
                "userId=" + userId + // Add the ID
                ", username='" + username + '\'' + // Add username in quotes
                ", role='" + role + '\'' + // Add role in quotes
                '}'; // Close the braces
        // Note: passwordHash and createdAt are intentionally excluded for
        // brevity/security
    }
}
