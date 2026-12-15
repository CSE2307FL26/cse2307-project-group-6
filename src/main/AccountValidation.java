
package main;

final class AccountValidation {
    private AccountValidation() {}

    static void requireActive(BankAccount account) {
        if (account.isFrozen()) {
            throw new IllegalStateException(
                "Transaction declined. "
                + BankAccount.FROZEN_ACCOUNT_REASON);
        }
    }

    static void requirePositiveAmount(double amount) {
        if (!Double.isFinite(amount) || amount <= 0) {
            throw new IllegalArgumentException(
                "Amount must be positive and finite.");
        }
    }

    static void requireSufficientFunds(double amount, double balance) {
        if (amount > balance) {
            throw new IllegalArgumentException("Insufficient funds.");
        }
    }

    static void requireInterestRate(double rate) {
        if (!Double.isFinite(rate) || rate < 0) {
            throw new IllegalArgumentException(
                "Interest rate must be a non-negative number.");
        }
    }

    static void requireDestination(
            BankAccount source, BankAccount target, double amount) {
        if (target == null || target == source) {
            throw new IllegalArgumentException(
                "Invalid destination account.");
        }
        if (!Double.isFinite(target.getBalance() + amount)) {
            throw new IllegalArgumentException(
                "Transfer exceeds account limits.");
        }
    }
}
