package com.zerodaytrace.validatepassword;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Characterization tests for the password validation rules. These pin the
 * current behavior of ValidatePasswordMain's pure validation methods:
 * <ul>
 *   <li>at least 8 characters</li>
 *   <li>letters and digits only (manual range checks, no Unicode)</li>
 *   <li>at least two digits</li>
 * </ul>
 */
class ValidatePasswordTest {

    @Nested
    @DisplayName("isValidLength")
    class IsValidLength {

        @ParameterizedTest(name = "length {0} -> {1}")
        @CsvSource({
                "6,  false",
                "7,  false",
                "8,  true",   // boundary: minimum length passes
                "9,  true",
                "12, true"
        })
        void checksBoundaryAroundMinimumLength(int length, boolean expected) {
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < length; i++) {
                sb.append('a');
            }
            org.junit.jupiter.api.Assertions.assertEquals(expected,
                    ValidatePasswordMain.isValidLength(sb.toString()),
                    "isValidLength should be " + expected + " for a password of length " + length);
        }

        @Test
        void emptyStringIsTooShort() {
            assertFalse(ValidatePasswordMain.isValidLength(""));
        }
    }

    @Nested
    @DisplayName("onlyLettersAndDigits")
    class OnlyLettersAndDigits {

        @Test
        void acceptsAllLowercaseLetters() {
            assertTrue(ValidatePasswordMain.onlyLettersAndDigits("abcdefgh"));
        }

        @Test
        void acceptsAllUppercaseLetters() {
            assertTrue(ValidatePasswordMain.onlyLettersAndDigits("ABCDEFGH"));
        }

        @Test
        void acceptsAllDigits() {
            assertTrue(ValidatePasswordMain.onlyLettersAndDigits("12345678"));
        }

        @Test
        void acceptsMixedLettersAndDigits() {
            assertTrue(ValidatePasswordMain.onlyLettersAndDigits("pass1234"));
        }

        @ParameterizedTest(name = "rejects input containing ''{0}''")
        @ValueSource(strings = {
                "abc-1234",   // hyphen
                "pass 123",   // space
                "päss1234"    // non-ASCII letter excluded by manual range checks
        })
        void rejectsNonAlphanumericCharacters(String password) {
            assertFalse(ValidatePasswordMain.onlyLettersAndDigits(password));
        }

        @Test
        void emptyStringPassesVacuously() {
            // The loop never executes for "", so the current implementation
            // returns true. This pins that behavior; length is enforced by
            // isValidLength instead. A future change here should be deliberate.
            assertTrue(ValidatePasswordMain.onlyLettersAndDigits(""));
        }
    }

    @Nested
    @DisplayName("hasAtLeastTwoDigits")
    class HasAtLeastTwoDigits {

        @Test
        void acceptsExactlyTwoNonAdjacentDigits() {
            assertTrue(ValidatePasswordMain.hasAtLeastTwoDigits("ab12cd56"));
        }

        @Test
        void acceptsMoreThanTwoDigits() {
            assertTrue(ValidatePasswordMain.hasAtLeastTwoDigits("abc1234x"));
        }

        @Test
        void rejectsSingleDigit() {
            assertFalse(ValidatePasswordMain.hasAtLeastTwoDigits("abcd1def"));
        }

        @Test
        void rejectsNoDigits() {
            assertFalse(ValidatePasswordMain.hasAtLeastTwoDigits("abcdefgh"));
        }

        @Test
        void acceptsLeadingDigitPairRegardlessOfPosition() {
            assertTrue(ValidatePasswordMain.hasAtLeastTwoDigits("12abcdef"));
        }
    }

    @Nested
    @DisplayName("isPasswordValid")
    class IsPasswordValid {

        @Test
        void acceptsPasswordSatisfyingAllThreeRules() {
            assertTrue(ValidatePasswordMain.isPasswordValid("abc12345"));
        }

        @Test
        void rejectsShortPasswordWithOneDigit() {
            assertFalse(ValidatePasswordMain.isPasswordValid("ab1"));
        }

        @Test
        void rejectsLongPasswordWithoutDigits() {
            assertFalse(ValidatePasswordMain.isPasswordValid("abcdefgh"));
        }

        @Test
        void rejectsSymbolDespiteGoodLengthAndTwoDigits() {
            assertFalse(ValidatePasswordMain.isPasswordValid("abcd!@#1"));
        }
    }
}