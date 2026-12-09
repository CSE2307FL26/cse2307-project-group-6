
package main;

import java.util.ArrayList;
import java.util.List;

public class BankAccount {

    public static final String FROZEN_ACCOUNT_REASON = "This account is temporarily frozen pending a security review. "
            + "To resolve the issue and restore account access, "
            + "please contact customer support at xxx-xxx-xxxx.";

    private final String accountNumber;
    private final String ssn;
    private double balance;
    private boolean frozen;
    private List<Transaction> transactionHistory;
    private static final double OVERDRAFT_FEE = 10.00;
    private static final double LOW_BALANCE_THRESHOLD = 1000.0;

    public BankAccount() {
        this.accountNumber = AccountNumbers.next();
        this.ssn = null;
        this.balance = 0;
        this.frozen = false;
        this.transactionHistory = new ArrayList<>();
    }

    public BankAccount(String ssn) {
        this.accountNumber = AccountNumbers.next();
        this.ssn = normalizeSsn(ssn);
        this.balance = 0;
        this.frozen = false;
        this.transactionHistory = new ArrayList<>();
    }

    public static String normalizeSsn(String ssn) {
        return SsnFormatter.normalize(ssn);
    }

    public static boolean isValidSsn(String ssn) {
        return SsnFormatter.isValid(ssn);
    }

    public static String maskSsn(String ssn) {
        return SsnFormatter.mask(ssn);
    }

    public void deposit(double amount) {
        AccountValidation.requireActive(this);
        AccountValidation.requirePositiveAmount(amount);

        if (!Double.isFinite(balance + amount)) {
            throw new IllegalArgumentException(
                    "Deposit exceeds account limits.");
        }

        balance += amount;
        recordTransaction(TransactionType.DEPOSIT, amount);
    }

    private final List<String> beneficiarySsns = new ArrayList<>();

    public void addBeneficiary(String beneficiarySsn) {
        AccountValidation.requireActive(this);
        String normalized = normalizeSsn(beneficiarySsn);
        if (normalized.equals(ssn)) {
            throw new IllegalArgumentException("Account owner cannot be their own beneficiary.");
        }
        if (beneficiarySsns.contains(normalized)) {
            throw new IllegalArgumentException("That person is already a beneficiary.");
        }
        beneficiarySsns.add(normalized);
    }

    public List<String> getBeneficiarySsns() {
        return new ArrayList<>(beneficiarySsns);
    }

    public void withdraw(double amount) {
        AccountValidation.requireActive(this);
        AccountValidation.requirePositiveAmount(amount);
        boolean overdraft = amount > balance;
        double newBalance = balance - amount - (overdraft ? OVERDRAFT_FEE : 0);
        if (!Double.isFinite(newBalance)) {
            throw new IllegalArgumentException("Withdrawal exceeds account limits.");
        }
        balance -= amount;
        recordTransaction(TransactionType.WITHDRAWAL, amount);
        if (overdraft) {
            balance -= OVERDRAFT_FEE;
            recordTransaction(TransactionType.FEE, OVERDRAFT_FEE);
        }
    }

    public void addInterest(double interestRate) {
        AccountValidation.requireActive(this);
        AccountValidation.requireInterestRate(interestRate);
        if (balance < 0) {
            throw new IllegalStateException(
                    "Cannot pay interest to an overdrawn account. Resolve the overdraft first.");
        }
        double payment = balance * (interestRate / 100);
        if (!Double.isFinite(payment) || !Double.isFinite(balance + payment)) {
            throw new IllegalArgumentException("Interest payment is too large.");
        }
        balance += payment;
        if (payment > 0) {
            recordTransaction(TransactionType.INTEREST, payment);
        }
    }

    public void transfer(BankAccount destination, double amount) {
        AccountValidation.requireActive(this);
        AccountValidation.requirePositiveAmount(amount);
        AccountValidation.requireSufficientFunds(amount, balance);
        AccountValidation.requireDestination(this, destination, amount);

        AccountValidation.requireActive(destination);

        balance -= amount;
        recordTransaction(TransactionType.TRANSFER_OUT, amount);

        destination.balance += amount;
        destination.recordTransaction(
                TransactionType.TRANSFER_IN,
                amount);
    }

    public void collectFee(double feeAmount) {
        AccountValidation.requireActive(this);
        AccountValidation.requirePositiveAmount(feeAmount);
        AccountValidation.requireSufficientFunds(feeAmount, balance);

        balance -= feeAmount;
        recordTransaction(TransactionType.FEE, feeAmount);
    }

    public boolean isLowBalance() {
        return this.balance < LOW_BALANCE_THRESHOLD;
    }

    public void freeze() {
        frozen = true;
    }

    public void unfreeze() {
        frozen = false;
    }

    public boolean isFrozen() {
        return frozen;
    }

    private void recordTransaction(TransactionType type, double amount) {
        transactionHistory.add(
                new Transaction(type, amount, balance));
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
