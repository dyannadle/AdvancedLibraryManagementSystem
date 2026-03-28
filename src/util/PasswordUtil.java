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
            // STEP 1: We use the "SHA-256" recipe.
            // This is a very strong mathematical way to scramble data.
            MessageDigest md = MessageDigest.getInstance("SHA-256");

            // STEP 2: Scramble the bytes
            // We feed the password string into the scrambler.
            byte[] hashedBytes = md.digest(password.getBytes());

            // STEP 3: Make it readable
            // The result is messy binary "bytes". We use Base64 to turn it into
            // a nice string that we can easily save in a database column.
            return Base64.getEncoder().encodeToString(hashedBytes);

        } catch (NoSuchAlgorithmException e) {
            // This only happens if your version of Java is broken/ancient.
            throw new RuntimeException("Critical Error: Scrambling algorithm not found!", e);
        }
    }

    /**
     * =========================================================================================
     * METHOD: checkPassword - Verify if typed password is correct
     * =========================================================================================
     * 
     * @param plainPassword  - What the user just typed in the login screen.
     * @param hashedPassword - The scrambled version we previously saved in the DB.
     * @return boolean - true if they match!
     */
    public static boolean checkPassword(String plainPassword, String hashedPassword) {
        // Since we can't "un-scramble" the hash, we do the reverse:
        // We scramble the NEWLY typed password...
        String newHash = hashPassword(plainPassword);

        // ...and see if the result looks EXACTLY like the old one!
        return newHash.equals(hashedPassword);
    }
}
