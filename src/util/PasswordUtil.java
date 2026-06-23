package util;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Base64;

/**
 * =========================================================================================
 * PASSWORDUTIL CLASS - The "Encryption Expert"
 * =========================================================================================
 * 
 * PURPOSE:
 * To protect user passwords using a technique called "Hashing".
 * 
 * WHAT IS HASHING?
 * It's a one-way process. You can turn "secret" into "a8f7d...",
 * but you cannot turn "a8f7d..." back into "secret".
 * 
 * WHY USE IT?
 * If a hacker gets into our database, they only see the scrambled hashes.
 * They still don't know the actual passwords!
 * =========================================================================================
 */
public class PasswordUtil {

    /**
     * =========================================================================================
     * METHOD: hashPassword - Scramble a password
     * =========================================================================================
     * 
     * @param password - The raw password (e.g., "123456")
     * @return String - The scrambled version (Hash)
     */
    public static String hashPassword(String password) {
        try {
            // Generate a random salt
            byte[] salt = new byte[16];
            java.security.SecureRandom.getInstanceStrong().nextBytes(salt);

            MessageDigest md = MessageDigest.getInstance("SHA-256");
            md.update(salt); // Add salt to the digest
            byte[] hashedBytes = md.digest(password.getBytes());

            String encodedSalt = Base64.getEncoder().encodeToString(salt);
            String encodedHash = Base64.getEncoder().encodeToString(hashedBytes);

            // Store format: "salt:hash"
            return encodedSalt + ":" + encodedHash;

        } catch (Exception e) {
            throw new RuntimeException("Critical Error: Scrambling algorithm not found!", e);
        }
    }

    public static boolean checkPassword(String plainPassword, String hashedPassword) {
        try {
            if (hashedPassword.contains(":")) {
                // New salted format
                String[] parts = hashedPassword.split(":");
                byte[] salt = Base64.getDecoder().decode(parts[0]);
                
                MessageDigest md = MessageDigest.getInstance("SHA-256");
                md.update(salt);
                byte[] hashedBytes = md.digest(plainPassword.getBytes());
                String newHash = Base64.getEncoder().encodeToString(hashedBytes);
                
                return newHash.equals(parts[1]);
            } else {
                // Legacy format (unsalted SHA-256)
                MessageDigest md = MessageDigest.getInstance("SHA-256");
                byte[] hashedBytes = md.digest(plainPassword.getBytes());
                String legacyHash = Base64.getEncoder().encodeToString(hashedBytes);
                return legacyHash.equals(hashedPassword);
            }
        } catch (Exception e) {
            return false;
        }
    }
}
