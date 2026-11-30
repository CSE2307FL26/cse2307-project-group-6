
package main;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Bank {

    private final String ssn;
    private List<BankAccount> accounts;

    public Bank() {
        this.ssn = null;
        this.accounts = new ArrayList<>();
        this.accounts.add(new BankAccount());
    }

    public Bank(String ssn) {
        this.ssn = BankAccount.normalizeSsn(ssn);
        this.accounts = new ArrayList<>();
        this.accounts.add(new BankAccount(this.ssn));
    }

    public BankAccount openAccount() {
        BankAccount newAccount = (ssn == null)
            ? new BankAccount()
            : new BankAccount(ssn);

        this.accounts.add(newAccount);
        return newAccount;
    }
    
    public BankAccount mergeAccounts(String sourceAccountNumber, String targetAccountNumber) {
        BankAccount source = getAccountByNumber(sourceAccountNumber);
        BankAccount target = getAccountByNumber(targetAccountNumber);

        if (source == target) {
            throw new IllegalArgumentException("Cannot merge an account into itself.");
        }

        if (source.getBalance() > 0) {
            source.transfer(target, source.getBalance());
        }

        accounts.remove(source);
        return target;
    }
    public BankAccount getAccount(int accountIndex) {
        if (accountIndex < 0 || accountIndex >= accounts.size()) {
            throw new IllegalArgumentException("Account does not exist.");
        }

        return accounts.get(index);
    }

    public BankAccount getAccountByNumber(String accountNumber) {
        for (BankAccount account : accounts) {
            if (account.getAccountNumber().equals(accountNumber)) {
                return account;
            }
        }

        throw new IllegalArgumentException(
            "No account with number " + accountNumber + "."
        );
    }

    public double closeAccount(int index) {
        if (index < 0 || index >= accounts.size()) {
            throw new IllegalArgumentException(
                "Account does not exist."
            );
        }

        if (accounts.size() == 1) {
            throw new IllegalStateException(
                "Cannot close your only account."
            );
        }

        BankAccount account = accounts.get(index);

        // Prevent closure of a frozen account.
        if (account.isFrozen()) {
            throw new IllegalStateException(
                "Account closure declined. "
                + BankAccount.FROZEN_ACCOUNT_REASON
            );
        }

        BankAccount closedAccount = accounts.remove(index);
        return closedAccount.getBalance();
    }

    public List<BankAccount> getAccounts() {
        return Collections.unmodifiableList(accounts);
    }

    public int getNumberOfAccounts() {
        return accounts.size();
    }

    public String getSsn() {
        return ssn;
    }

    public String getMaskedSsn() {
        return ssn == null
            ? "none on file"
            : BankAccount.maskSsn(ssn);
    }
}
