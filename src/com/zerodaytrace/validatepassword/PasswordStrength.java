package com.zerodaytrace.validatepassword;

public final class PasswordStrength {

    public enum Strength { WEAK, MEDIUM, STRONG }

    private static final double MEDIUM_BITS = 36.0;
    private static final double STRONG_BITS = 60.0;

    private static final int POOL_LOWER = 26;
    private static final int POOL_UPPER = 26;
    private static final int POOL_DIGIT = 10;
    private static final int POOL_SYMBOL = 32;

    private PasswordStrength() { }

    public static Strength score(String password) {
        double bits = estimateEntropyBits(password);

        if (bits >= STRONG_BITS)
            return Strength.STRONG;

        if (bits >= MEDIUM_BITS)
            return Strength.MEDIUM;
        return Strength.WEAK;
    }


    public static double estimateEntropyBits(String password) {
        if (password == null || password.isEmpty()) {
            return 0.0;
        }

        int pool = poolSize(password);
        double bitsPerChar = Math.log(pool) / Math.log(2);
        int effectiveLength = password.length() - countPatternCharacters(password);

        return Math.max(effectiveLength, 0) * bitsPerChar;
    }

    private static int poolSize(String password) {
        boolean hasLower = false, hasUpper = false, hasDigit = false, hasSymbol = false;

        for (int i = 0; i < password.length(); i++) {
            char c = password.charAt(i);

            if (c >= 'a' && c <= 'z')
                hasLower = true;
            else if (c >= 'A' && c <= 'Z')
                hasUpper = true;
            else if (c >= '0' && c <= '9')
                hasDigit = true;
            else hasSymbol = true;
        }

        int pool = 0;
        if (hasLower) pool += POOL_LOWER;
        if (hasUpper) pool += POOL_UPPER;
        if (hasDigit) pool += POOL_DIGIT;
        if (hasSymbol) pool += POOL_SYMBOL;

        return Math.max(pool, 2);
    }


    static int countPatternCharacters(String password) {
        if (password == null)
            return 0;

        int penalized = 0;

        for (int i = 1; i < password.length(); i++) {
            char prev = password.charAt(i - 1);
            char curr = password.charAt(i);

            if (curr == prev) {
                penalized++;
            } else if (i >= 2 && (curr == prev + 1 || curr == prev - 1)) {
                char beforePrev = password.charAt(i - 2);

                boolean ascending = curr == prev + 1 && prev == beforePrev + 1;
                boolean descending = curr == prev - 1 && prev == beforePrev - 1;

                if (ascending || descending) {
                    penalized++;
                }
            }
        }
        return penalized;
    }
}