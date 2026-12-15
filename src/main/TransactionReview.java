package main;

public final class TransactionReview {
    private TransactionReview() {}

    public static String deposit(String accountNumber, double amount) {
        return String.format("Deposit $%.2f into account #%s",
                amount, accountNumber);
    }

    public static String withdrawal(
            String accountNumber, double amount, double balance) {
        String details = String.format("Withdraw $%.2f from account #%s",
                amount, accountNumber);
        if (amount > balance) {
            details += "\nWarning: this will overdraw the account, "
                    + "and an overdraft fee will apply.";
        }
        return details;
    }

    public static String transfer(
            String sourceNumber, String targetNumber, double amount) {
        return String.format(
                "Transfer $%.2f from account #%s to account #%s",
                amount, sourceNumber, targetNumber);
    }
}