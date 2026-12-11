package com.zerodaytrace.validatepassword;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Unit tests for the entropy-based strength scorer. Pins the pattern-penalty
 * counting and the weak/medium/strong bands (WEAK &lt; 36 bits, MEDIUM
 * 36-59 bits, STRONG >= 60 bits).
 */
class PasswordStrengthTest {

    @Nested
    @DisplayName("countPatternCharacters")
    class CountPatternCharacters {

        @ParameterizedTest(name = "\"{0}\" penalizes {1} characters")
        @CsvSource({
                "abcd,   2",      // ascending letter run: first two chars are free
                "dcba,   2",      // descending runs penalized the same way
                "1234,   2",      // digit sequences behave like letters
                "98765,  3",      // longer descending run: n - 2 characters penalized
                "abc,    1",
                "aaa,    2",      // repeats: every character after the first is penalized
                "aaabbb, 4",      // two separate repeat runs
                "Xk9$mQ, 0",      // no variety of runs -> nothing penalized
                "AbC,    0"       // mixed-case letters are not ASCII-adjacent
        })
        void countsPenalizedCharacters(String password, int expected) {
            assertEquals(expected, PasswordStrength.countPatternCharacters(password));
        }

        @Test
        void emptyStringHasNoPatterns() {
            assertEquals(0, PasswordStrength.countPatternCharacters(""));
        }
    }

    @Nested
    @DisplayName("estimateEntropyBits")
    class EstimateEntropyBits {

        @Test
        void nullAndPasswordReturnZero() {
            assertEquals(0.0, PasswordStrength.estimateEntropyBits(null), 1e-9);
            assertEquals(0.0, PasswordStrength.estimateEntropyBits(""), 1e-9);
        }

        @Test
        void lowercaseOnlyUsesLowercasePool() {
            // "pass": pool = 26 -> log2(26) ~= 4.7004 bits/char; the repeated
            // 's' costs one char, so effective length is 3.
            assertEquals(3 * (Math.log(26) / Math.log(2)),
                    PasswordStrength.estimateEntropyBits("pass"), 1e-9);
        }

        @Test
        void allPatternsPenalizedAwayToZero() {
            // "abcdef" is entirely a sequential run: 4 of 6 chars penalized,
            // leaving 2 effective characters.
            assertEquals(2 * (Math.log(26) / Math.log(2)),
                    PasswordStrength.estimateEntropyBits("abcdef"), 1e-9);
        }

        @Test
        void characterVarietyIncreasesBits() {
            // Same length and no penalized characters: each added class grows the pool.
            double lettersOnly = PasswordStrength.estimateEntropyBits("xy");   // pool 26
            double withDigit = PasswordStrength.estimateEntropyBits("x1");     // pool 36
            double withSymbol = PasswordStrength.estimateEntropyBits("x!");    // pool 58
            assertEquals(2 * (Math.log(26) / Math.log(2)), lettersOnly, 1e-9);
            assertTrue(withDigit > lettersOnly);
            assertTrue(withSymbol > withDigit);
        }

        @Test
        void neverReturnsNegative() {
            // "aaaaaaaa": every character after the first is penalized, leaving one
            // effective lowercase char; the score clamps at zero and stays >= 0.
            double bits = PasswordStrength.estimateEntropyBits("aaaaaaaa");
            assertTrue(bits >= 0);
            assertEquals(Math.log(26) / Math.log(2), bits, 1e-9);
        }
    }

    @Nested
    @DisplayName("score")
    class Score {

        @Test
        void weakForShortSinglePoolPassword() {
            // "password": lowercase-only pool (~4.7 bits/char) plus a repeated 's'
            assertEquals(PasswordStrength.Strength.WEAK, PasswordStrength.score("password"));
        }

        @Test
        void mediumForModerateMixedPassword() {
            // "Passw0rd": mixed pools but short and contains a repeated 's' (~42 bits)
            assertEquals(PasswordStrength.Strength.MEDIUM, PasswordStrength.score("Passw0rd"));
        }

        @Test
        void strongForLongVariedPasswordWithoutPatterns() {
            // 15 chars across all four pools with no runs -> ~98 bits
            assertEquals(PasswordStrength.Strength.STRONG,
                    PasswordStrength.score("Xy9$Kp2!vQ7#wZ"));
        }

        @Test
        void weakForPatternedEvenWhenLongEnough() {
            // "abcd1234efgh" looks decent but is three sequential runs: the
            // pattern penalty drops it below the medium threshold.
            assertEquals(PasswordStrength.Strength.WEAK, PasswordStrength.score("abcd1234efgh"));
        }

        @Test
        void nullAndPasswordScoreWeak() {
            assertEquals(PasswordStrength.Strength.WEAK, PasswordStrength.score(null));
            assertEquals(PasswordStrength.Strength.WEAK, PasswordStrength.score(""));
        }
    }
}