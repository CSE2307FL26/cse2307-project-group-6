
package main;

import java.util.List;

public class Bank {
    private final String ssn;
    private final AccountDirectory directory;
    private final AdministratorAccess administrator = new AdministratorAccess();

    public Bank() {
        this.ssn = null;
        this.directory = new AccountDirectory(null);
    }

    public Bank(String ssn) {
        this.ssn = BankAccount.normalizeSsn(ssn);
        this.directory = new AccountDirectory(this.ssn);
    }

    public boolean loginAdministrator(String password) {
        return administrator.login(password);
    }

    public void addBeneficiary(BankAccount account, String beneficiarySsn) {
        directory.requireOwnedAccount(account);
        account.addBeneficiary(beneficiarySsn);
    }

    public void logoutAdministrator() {
        administrator.logout();
    }

    public void collectFee(BankAccount account, double amount) {
        administrator.requireLogin();
        directory.requireOwnedAccount(account);
        account.collectFee(amount);
    }

    public void addInterest(BankAccount account, double rate) {
        administrator.requireLogin();
        directory.requireOwnedAccount(account);
        account.addInterest(rate);
    }

    public BankAccount openAccount(AccountType... types) {
        if (types == null || types.length > 1
                || (types.length == 1 && types[0] == null)) {
            throw new IllegalArgumentException("Choose one account type.");
        }

        AccountType type = types.length == 0
            ? AccountType.CHECKING : types[0];

        return directory.openAccount(type);
    }

    public BankAccount openAccountForOtherCustomer(String otherSsn) {
        return directory.openAccountForOtherCustomer(otherSsn);
    }

    public BankAccount mergeAccounts(String sourceNumber, String targetNumber) {
        return directory.mergeAccounts(sourceNumber, targetNumber);
    }

    public BankAccount getAccount(int index) {
        return directory.getAccount(index);
    }

    public BankAccount getAccountByNumber(String number) {
        return directory.getAccountByNumber(number);
    }

    public BankAccount findAccountByNumber(String number) {
        return directory.findAccountByNumber(number);
    }

    public void transferBetweenOwnAccounts(BankAccount source,
            BankAccount destination, double amount) {
        directory.transferBetweenOwnAccounts(source, destination, amount);
    }

    public void transferToAccountNumber(BankAccount source,
            String destinationNumber, double amount) {
        directory.transferToAccountNumber(source, destinationNumber, amount);
    }

    public boolean toggleAccountFreeze(BankAccount account) {
        return directory.toggleAccountFreeze(account);
    }

    public double closeAccount(int index) {
        return directory.closeAccount(index);
    }

    public List<BankAccount> getAccounts() {
        return directory.getAccounts();
    }

    public int getNumberOfAccounts() {
        return directory.getNumberOfAccounts();
    }

    public String getSsn() {
        return ssn;
    }

    public double getTotalBalance() {
        return directory.getTotalBalance();
    }

    public String getMaskedSsn() {
        return ssn == null ? "none on file" : BankAccount.maskSsn(ssn);
    }
}
