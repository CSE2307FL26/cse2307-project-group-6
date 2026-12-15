
package test;

import main.BankAccount;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

public class SsnFormatterTest {

    @Test
    void formattedSsnRemainsUnchanged() {
        assertEquals(
            "123-45-6789",
            BankAccount.normalizeSsn("123-45-6789")
        );
    }

    @Test
    void nineDigitsAreNormalizedWithHyphens() {
        assertEquals(
            "123-45-6789",
            BankAccount.normalizeSsn("123456789")
        );
    }

    @Test
    void surroundingWhitespaceIsTrimmed() {
        assertEquals(
            "123-45-6789",
            BankAccount.normalizeSsn(" 123456789 ")
        );
    }

    @Test
    void nullSsnIsRejected() {
        assertThrows(IllegalArgumentException.class,
            () -> BankAccount.normalizeSsn(null));
    }

    @Test
    void malformedSsnsAreRejected() {
        String[] invalid = {
            "",
            "12345",
            "123-45-678",
            "123 45 6789",
            "abc-de-fghi"
        };

        for (String ssn : invalid) {
            assertThrows(IllegalArgumentException.class,
                () -> BankAccount.normalizeSsn(ssn));
        }
    }

    @Test
    void forbiddenSsnGroupsAreRejected() {
        String[] invalid = {
            "000-45-6789",
            "666-45-6789",
            "900-45-6789",
            "123-00-6789",
            "123-45-0000"
        };

        for (String ssn : invalid) {
            assertThrows(IllegalArgumentException.class,
                () -> BankAccount.normalizeSsn(ssn));
        }
    }

    @Test
    void isValidReturnsTrueForAcceptedFormats() {
        assertTrue(BankAccount.isValidSsn("123-45-6789"));
        assertTrue(BankAccount.isValidSsn("123456789"));
    }

    @Test
    void isValidReturnsFalseForInvalidAndNullInputs() {
        assertFalse(BankAccount.isValidSsn("000-45-6789"));
        assertFalse(BankAccount.isValidSsn("invalid"));
        assertFalse(BankAccount.isValidSsn(null));
    }

    @Test
    void maskShowsOnlyLastFourDigits() {
        assertEquals(
            "***-**-6789",
            BankAccount.maskSsn("123-45-6789")
        );

        assertEquals(
            "***-**-6789",
            BankAccount.maskSsn("123456789")
        );
    }
}
