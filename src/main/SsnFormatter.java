package main;

final class SsnFormatter {
    private SsnFormatter() {}

    static String normalize(String ssn) {
        if (ssn == null) {
            throw new IllegalArgumentException("SSN is required.");
        }

        String trimmed = ssn.trim();
        validateFormat(trimmed);

        String digits = trimmed.replace("-", "");
        validateGroups(digits);

        return digits.substring(0, 3) + "-"
            + digits.substring(3, 5) + "-"
            + digits.substring(5);
    }

    private static void validateFormat(String trimmed) {
        if (!trimmed.matches("\\d{3}-\\d{2}-\\d{4}")
                && !trimmed.matches("\\d{9}")) {
            throw new IllegalArgumentException(
                "SSN must be 9 digits (123-45-6789 or 123456789).");
        }
    }

    private static void validateGroups(String digits) {
        if (digits.startsWith("000")
                || digits.startsWith("666")
                || digits.charAt(0) == '9'
                || digits.substring(3, 5).equals("00")
                || digits.endsWith("0000")) {
            throw new IllegalArgumentException("SSN is not valid.");
        }
    }

    static boolean isValid(String ssn) {
        try {
            normalize(ssn);
            return true;
        } catch (IllegalArgumentException exception) {
            return false;
        }
    }

    static String mask(String ssn) {
        return "***-**-" + normalize(ssn).substring(7);
    }
}
