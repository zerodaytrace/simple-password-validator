package com.zerodaytrace.validatepassword;

import java.util.Scanner;

public class ValidatePasswordMain {
    private static final int MIN_LENGTH = 8;
    private static final int MIN_DIGITS = 2;
    private static final int MAX_ATTEMPTS = 3;
    private static final int EXIT_TOO_MANY_ATTEMPTS = 1;
    private static final int EXIT_NO_INPUT = 2;

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        System.out.println("Welcome To The Simple Validator Password Program!");
        System.out.println("************************************************* \n");

        System.out.println("Please adhere to the following: ");

        System.out.println("1. A password must have at least eight characters.");
        System.out.println("2. A password must consist of only letters and digits.");
        System.out.println("3. A password must contain at least two digits. \n");

        int attempts = 0;

        while (attempts < MAX_ATTEMPTS) {
            String password = readPassword(scanner);
            if (password == null) {
                System.out.println();
                System.out.println("No input received. Exiting.");
                System.exit(EXIT_NO_INPUT);
            }
            attempts++;

            if (isPasswordValid(password)) {
                System.out.println("Password is valid.");
                PasswordStrength.Strength strength = PasswordStrength.score(password);
                double bits = PasswordStrength.estimateEntropyBits(password);
                System.out.printf("Password strength: %s (~%.0f bits)%n", strength, bits);
                return;
            } else {
                int remainingAttempts = MAX_ATTEMPTS - attempts;
                if (remainingAttempts > 0) {
                    System.out.println("Password is invalid.");
                    System.out.println("Attempts remaining: " + remainingAttempts + "\n");
                } else {
                    System.out.println("Password is invalid.");
                    System.out.println("Too many invalid attempts. Goodbye!");
                }
            }
        }

        scanner.close();
        System.exit(EXIT_TOO_MANY_ATTEMPTS);
    }

    private static String readPassword(Scanner scanner) {
        java.io.Console console = System.console();
        if (console != null) {
            char[] chars = console.readPassword("Input a password: ");
            return chars == null ? null : new String(chars);
        }
        System.out.print("Input a password: ");
        return scanner.hasNextLine() ? scanner.nextLine() : null;
    }

    // Returns true if the password satisfies all three conditions
    public static boolean isPasswordValid(String password) {
        return isValidLength(password) && onlyLettersAndDigits(password) && hasAtLeastTwoDigits(password);
    }

    // First condition states that at least MIN_LENGTH characters
    public static boolean isValidLength(String password) {
        return password.length() >= MIN_LENGTH;
    }

    public static boolean onlyLettersAndDigits(String password) {
        for (int i = 0; i < password.length(); i++) {
            char c = password.charAt(i);
            boolean isLetter = (c >= 'a' && c <= 'z' || (c >= 'A' && c <= 'Z'));

            boolean isDigit = (c >= '0' && c <= '9');
            if (!isLetter && !isDigit) {
                return false;  // Invalid character found
            }
        }
        return true;
    }

    // Third condition states that at least MIN_DIGITS digits
    public static boolean hasAtLeastTwoDigits(String password) {
        int digitCount = 0;

        for (int i = 0; i < password.length(); i++) {
            char c = password.charAt(i);
            if (c >= '0' && c <= '9') {
                digitCount++;
            }
        }
        return digitCount >= MIN_DIGITS;
    }
}
