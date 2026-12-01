
package main;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Bank {

    private static final String DEMO_ADMIN_PASSWORD = "ab123";

    private final String ssn;
    private boolean administratorAuthenticated;
    private List<BankAccount> accounts;
    private Map<String, BankAccount> accountsByNumber = new HashMap<>();

    public Bank() {
        this.ssn = null;
        this.accounts = new ArrayList<>();
        this.accounts.add(new BankAccount());
        registerAccount(this.accounts.get(0));
    }

    public Bank(String ssn) {
        this.ssn = BankAccount.normalizeSsn(ssn);
        this.accounts = new ArrayList<>();
        this.accounts.add(new BankAccount(this.ssn));
        registerAccount(this.accounts.get(0));
    }

    /** Authenticate administrative actions for this bank session. */
    public boolean loginAdministrator(String password) {
        administratorAuthenticated = DEMO_ADMIN_PASSWORD.equals(password);
        return administratorAuthenticated;
    }

    /** End the administrative session after returning to the main menu. */
    public void logoutAdministrator() {
        administratorAuthenticated = false;
    }

    /** Collect fees only through an authenticated administrator session. */
    public void collectFee(BankAccount account, double amount) {
        requireAdministrator();
        requireOwnedAccount(account);
        account.collectFee(amount);
    }

    /** Apply interest only through an authenticated administrator session. */
    public void addInterest(BankAccount account, double rate) {
        requireAdministrator();
        requireOwnedAccount(account);
        account.addInterest(rate);
    }

    private void requireAdministrator() {
        if (!administratorAuthenticated) {
            throw new IllegalStateException("Administrator login required.");
        }
    }

    private void requireOwnedAccount(BankAccount account) {
        if (account == null || !accounts.contains(account)) {
            throw new IllegalArgumentException("Account does not belong to this customer.");
        }
    }

    public BankAccount openAccount() {
        BankAccount newAccount = (ssn == null)
            ? new BankAccount()
            : new BankAccount(ssn);

        this.accounts.add(newAccount);
        registerAccount(newAccount);
        return newAccount;
    }

    public BankAccount openAccountForOtherCustomer(String otherSsn) {
        BankAccount newAccount = new BankAccount(otherSsn);
        registerAccount(newAccount);
        return newAccount;
    }

    public BankAccount mergeAccounts(String sourceAccountNumber, String targetAccountNumber) {
        BankAccount source = getAccountByNumber(sourceAccountNumber);
        BankAccount target = getAccountByNumber(targetAccountNumber);

        if (source == target) {
            throw new IllegalArgumentException("Cannot merge an account into itself.");
        }
        if (source.isFrozen() || target.isFrozen()) {
            throw new IllegalStateException("Cannot merge a frozen account. "
                    + BankAccount.FROZEN_ACCOUNT_REASON);
        }
        if (source.getBalance() < 0) {
            throw new IllegalStateException("Resolve the source account overdraft before merging.");
        }

        if (source.getBalance() > 0) {
            source.transfer(target, source.getBalance());
        }

        accounts.remove(source);
        accountsByNumber.remove(source.getAccountNumber());
        return target;
    }

    public BankAccount getAccount(int accountIndex) {
        if (accountIndex < 0 || accountIndex >= accounts.size()) {
            throw new IllegalArgumentException("Account does not exist.");
        }

        return accounts.get(accountIndex);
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

    public BankAccount findAccountByNumber(String accountNumber) {
        BankAccount account = accountsByNumber.get(accountNumber);
        if (account == null) {
            throw new IllegalArgumentException(
                    "No account with number " + accountNumber + " exists.");
        }
        return account;
    }

    /** Transfer between the two accounts owned by the logged-in customer. */
    public void transferBetweenOwnAccounts(BankAccount source,
            BankAccount destination, double amount) {
        requireOwnedAccount(source);
        requireOwnedAccount(destination);
        source.transfer(destination, amount);
    }

    /** Transfer to a registered account number, including another customer. */
    public void transferToAccountNumber(BankAccount source,
            String destinationAccountNumber, double amount) {
        requireOwnedAccount(source);
        BankAccount destination = findAccountByNumber(destinationAccountNumber);
        source.transfer(destination, amount);
    }

    /** Toggle a customer's account between frozen and active. */
    public boolean toggleAccountFreeze(BankAccount account) {
        requireOwnedAccount(account);
        if (account.isFrozen()) {
            account.unfreeze();
        } else {
            account.freeze();
        }
        return account.isFrozen();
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
        if (account.isFrozen()) {
            throw new IllegalStateException("Account closure declined. "
                    + BankAccount.FROZEN_ACCOUNT_REASON);
        }
        if (account.getBalance() < 0) {
            throw new IllegalStateException("Resolve the account overdraft before closing.");
        }
        BankAccount closedAccount = this.accounts.remove(index);
        accountsByNumber.remove(closedAccount.getAccountNumber());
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

    private void registerAccount(BankAccount account) {
        accountsByNumber.put(account.getAccountNumber(), account);
    }
}
