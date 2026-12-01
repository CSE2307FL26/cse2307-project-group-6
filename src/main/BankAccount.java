
package main;

import java.util.ArrayList;
import java.util.List;

public class BankAccount {

    private static int nextAccountNumber = 10000001;

    public static final String FROZEN_ACCOUNT_REASON =
        "This account is temporarily frozen pending a security review. "
        + "To resolve the issue and restore account access, "
        + "please contact customer support at xxx-xxx-xxxx.";

    private final String accountNumber;
    private final String ssn;
    private double balance;
    private boolean frozen;
    private List<Transaction> transactionHistory;
    private static final double OVERDRAFT_FEE = 10.00;

    public BankAccount() {
        this.accountNumber = generateAccountNumber();
        this.ssn = null;
        this.balance = 0;
        this.frozen = false;
        this.transactionHistory = new ArrayList<>();
    }

    public BankAccount(String ssn) {
        this.accountNumber = generateAccountNumber();
        this.ssn = normalizeSsn(ssn);
        this.balance = 0;
        this.frozen = false;
        this.transactionHistory = new ArrayList<>();
    }

    private static synchronized String generateAccountNumber() {
        return String.valueOf(nextAccountNumber++);
    }

    public static String normalizeSsn(String ssn) {
        if (ssn == null) {
            throw new IllegalArgumentException("SSN is required.");
        }

        String trimmed = ssn.trim();
        String digits;

        if (trimmed.matches("\\d{3}-\\d{2}-\\d{4}")) {
            digits = trimmed.replace("-", "");
        } else if (trimmed.matches("\\d{9}")) {
            digits = trimmed;
        } else {
            throw new IllegalArgumentException(
                "SSN must be 9 digits (123-45-6789 or 123456789)."
            );
        }

        String area = digits.substring(0, 3);
        String group = digits.substring(3, 5);
        String serial = digits.substring(5);

        if (area.equals("000")
                || area.equals("666")
                || area.charAt(0) == '9'
                || group.equals("00")
                || serial.equals("0000")) {
            throw new IllegalArgumentException("SSN is not valid.");
        }

        return area + "-" + group + "-" + serial;
    }

    public static boolean isValidSsn(String ssn) {
        try {
            normalizeSsn(ssn);
            return true;
        } catch (IllegalArgumentException exception) {
            return false;
        }
    }

    public static String maskSsn(String ssn) {
        return "***-**-" + normalizeSsn(ssn).substring(7);
    }

    public void deposit(double amount) {
        validateNotFrozen();
        validatePositiveAmount(amount);

        if (!Double.isFinite(balance + amount)) {
            throw new IllegalArgumentException(
                "Deposit exceeds account limits."
            );
        }

        balance += amount;
        recordTransaction(TransactionType.DEPOSIT, amount);
    }

    public void withdraw(double amount) {
        validateNotFrozen();
        validatePositiveAmount(amount);

        boolean overdraft = amount > balance;
        double newBalance = balance - amount;

        if (overdraft) {
            newBalance -= OVERDRAFT_FEE;
        }

        if (!Double.isFinite(newBalance)) {
            throw new IllegalArgumentException(
                "Withdrawal exceeds account limits."
            );
        }

        // Show the withdrawal and any resulting overdraft fee separately.
        balance -= amount;
        recordTransaction(TransactionType.WITHDRAWAL, amount);

        if (overdraft) {
            balance -= OVERDRAFT_FEE;
            recordTransaction(TransactionType.FEE, OVERDRAFT_FEE);
        }
    }

    public void addInterest(double interestRate) {
        validateNotFrozen();
        validateInterestRate(interestRate);

        if (balance < 0) {
            throw new IllegalStateException(
                "Cannot pay interest to an overdrawn account. Resolve the overdraft first."
            );
        }

        double interestPayment = balance * (interestRate / 100);

        if (!Double.isFinite(interestPayment)
                || !Double.isFinite(balance + interestPayment)) {
            throw new IllegalArgumentException(
                "Interest payment is too large."
            );
        }

        balance += interestPayment;

        if (interestPayment > 0) {
            recordTransaction(
                TransactionType.INTEREST,
                interestPayment
            );
        }
    }

    public void transfer(BankAccount destination, double amount) {
        validateNotFrozen();
        validatePositiveAmount(amount);
        validateSufficientFunds(amount);
        validateDestination(destination, amount);

        // The receiving account must also be active.
        destination.validateNotFrozen();

        balance -= amount;
        recordTransaction(TransactionType.TRANSFER_OUT, amount);

        destination.balance += amount;
        destination.recordTransaction(
            TransactionType.TRANSFER_IN,
            amount
        );
    }

    public void collectFee(double feeAmount) {
        validateNotFrozen();
        validatePositiveAmount(feeAmount);
        validateSufficientFunds(feeAmount);

        balance -= feeAmount;
        recordTransaction(TransactionType.FEE, feeAmount);
    }

    // Freeze Account functionality.

    public void freeze() {
        frozen = true;
    }

    public void unfreeze() {
        frozen = false;
    }

    public boolean isFrozen() {
        return frozen;
    }

    private void validateNotFrozen() {
        if (frozen) {
            throw new IllegalStateException(
                "Transaction declined. " + FROZEN_ACCOUNT_REASON
            );
        }
    }

    private void recordTransaction(
            TransactionType type, double amount) {
        transactionHistory.add(
            new Transaction(type, amount, balance)
        );
    }

    private void validatePositiveAmount(double amount) {
        if (!Double.isFinite(amount) || amount <= 0) {
            throw new IllegalArgumentException(
                "Amount must be positive and finite."
            );
        }
    }

    private void validateSufficientFunds(double amount) {
        if (amount > balance) {
            throw new IllegalArgumentException(
                "Insufficient funds."
            );
        }
    }

    private void validateInterestRate(double interestRate) {
        if (!Double.isFinite(interestRate)
                || interestRate < 0) {
            throw new IllegalArgumentException(
                "Interest rate must be a non-negative number."
            );
        }
    }

    private void validateDestination(
            BankAccount destination, double amount) {

        if (destination == null || destination == this) {
            throw new IllegalArgumentException(
                "Invalid destination account."
            );
        }

        if (!Double.isFinite(destination.balance + amount)) {
            throw new IllegalArgumentException(
                "Transfer exceeds account limits."
            );
        }
    }

    public String getAccountNumber() {
        return accountNumber;
    }

    public String getSsn() {
        return ssn;
    }

    public String getMaskedSsn() {
        return ssn == null ? "none on file" : maskSsn(ssn);
    }

    public double getBalance() {
        return balance;
    }

    public List<Transaction> getTransactionHistory() {
        return new ArrayList<>(transactionHistory);
    }

    public enum TransactionType {
        DEPOSIT("Deposit", true),
        WITHDRAWAL("Withdrawal", false),
        TRANSFER_IN("Transfer in", true),
        TRANSFER_OUT("Transfer out", false),
        FEE("Fee", false),
        INTEREST("Interest", true);

        private final String label;
        private final boolean credit;

        TransactionType(String label, boolean credit) {
            this.label = label;
            this.credit = credit;
        }

        public String getLabel() {
            return label;
        }

        public boolean isCredit() {
            return credit;
        }
    }

    public static class Transaction {

        private final TransactionType type;
        private final double amount;
        private final double balanceAfter;

        public Transaction(
                TransactionType type,
                double amount,
                double balanceAfter) {
            this.type = type;
            this.amount = amount;
            this.balanceAfter = balanceAfter;
        }

        public TransactionType getType() {
            return type;
        }

        public double getAmount() {
            return amount;
        }

        public double getSignedAmount() {
            return type.isCredit() ? amount : -amount;
        }

        public double getBalanceAfter() {
            return balanceAfter;
        }
    }
}