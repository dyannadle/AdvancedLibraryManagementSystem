package util;

import java.util.Scanner;

/**
 * =========================================================================================
 * INPUTUTIL CLASS - The "Safety Net" for User Typing
 * =========================================================================================
 * 
 * PURPOSE:
 * Users make mistakes. If we ask for a number (ID) and they type "hello",
 * a normal Java program would CRASH with an Exception.
 * 
 * This class catches those mistakes and asks them to try again,
 * making the app "Bulletproof".
 * =========================================================================================
 */
public class InputUtil {

    // The standard tool for reading text from the keyboard.
    private Scanner scanner;

    /**
     * @param scanner - We pass the scanner from Main so we don't create multiple
     *                ones.
     */
    public InputUtil(Scanner scanner) {
        this.scanner = scanner;
    }

    /**
     * Reads a plain line of text.
     * 
     * @param prompt - The message to show the user (e.g., "Enter Name: ")
     * @return The text they typed.
     */
    public String readString(String prompt) {
        // Show the question
        System.out.print(prompt);
        // Read the line and .trim() removes any accidental spaces at start or end.
        return scanner.nextLine().trim();
    }

    /**
     * =========================================================================================
     * METHOD: readInt - Safe number reading
     * =========================================================================================
     * 
     * PURPOSE:
     * Guarantees that the method WILL NOT finish until the user provides a real
     * number.
     * 
     * @param prompt - The question to ask.
     * @return A valid integer.
     */
    public int readInt(String prompt) {
        // We use a "While(true)" loop to repeat until the user gets it right.
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine();

            try {
                // Integer.parseInt attempts to turn "123" into the number 123.
                return Integer.parseInt(input);
            } catch (NumberFormatException e) {
                // If they typed "abc", execution jumps here instead of crashing the app!
                System.out.println("Wait! That's not a number. Please try again.");
                // Since we didn't 'return', the 'while' loop repeats!
            }
        }
    }
}
