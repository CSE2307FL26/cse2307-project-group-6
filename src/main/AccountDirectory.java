
package main;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

final class AccountDirectory {
    private final String ssn;
    private final List<BankAccount> accounts = new ArrayList<>();
    private final Map<String, BankAccount> accountsByNumber = new HashMap<>();

    AccountDirectory(String ssn) {
        this.ssn = ssn;
        openAccount(AccountType.CHECKING);
    }

    BankAccount openAccount(AccountType type) {
        BankAccount account = ssn == null
            ? new BankAccount(type)
            : new BankAccount(ssn, type);
        
        accounts.add(account);
        registerAccount(account);
        return account;
    }

    BankAccount openAccountForOtherCustomer(String otherSsn) {
        BankAccount account = new BankAccount(otherSsn);
        registerAccount(account);
        return account;
    }

    BankAccount mergeAccounts(String sourceNumber, String targetNumber) {
        BankAccount source = getAccountByNumber(sourceNumber);
        BankAccount target = getAccountByNumber(targetNumber);

        validateMerge(source, target);

        if (source.getBalance() > 0) {
            source.transfer(target, source.getBalance());
        }
        for (String beneficiary : source.getBeneficiarySsns()) {
            if (!target.getBeneficiarySsns().contains(beneficiary)) {
                target.addBeneficiary(beneficiary);
            }
        }
        unregisterAccount(source);
        return target;
    }

    private void validateMerge(BankAccount source, BankAccount target) {
        if (source == target) {
            throw new IllegalArgumentException(
                    "Cannot merge an account into itself.");
        }
        if (source.isFrozen() || target.isFrozen()) {
            throw new IllegalStateException(
                    "Cannot merge a frozen account. "
                            + BankAccount.FROZEN_ACCOUNT_REASON);
        }
        if (source.getBalance() < 0) {
            throw new IllegalStateException(
                    "Resolve the source account overdraft before merging.");
        }
    }

    BankAccount getAccount(int index) {
        if (index < 0 || index >= accounts.size()) {
            throw new IllegalArgumentException("Account does not exist.");
        }
        return accounts.get(index);
    }

    BankAccount getAccountByNumber(String number) {
        for (BankAccount account : accounts) {
            if (account.getAccountNumber().equals(number)) {
                return account;
            }
        }
        throw new IllegalArgumentException(
                "No account with number " + number + ".");
    }

    BankAccount findAccountByNumber(String number) {
        BankAccount account = accountsByNumber.get(number);
        if (account == null) {
            throw new IllegalArgumentException(
                    "No account with number " + number + " exists.");
        }
        return account;
    }

    void transferBetweenOwnAccounts(
            BankAccount source, BankAccount target, double amount) {
        requireOwnedAccount(source);
        requireOwnedAccount(target);
        source.transfer(target, amount);
    }

    void transferToAccountNumber(
            BankAccount source, String number, double amount) {
        requireOwnedAccount(source);
        source.transfer(findAccountByNumber(number), amount);
    }

    boolean toggleAccountFreeze(BankAccount account) {
        requireOwnedAccount(account);

        if (account.isFrozen()) {
            account.unfreeze();
        } else {
            account.freeze();
        }
        return account.isFrozen();
    }

    double closeAccount(int index) {
        BankAccount account = getAccount(index);

        if (accounts.size() == 1) {
            throw new IllegalStateException(
                    "Cannot close your only account.");
        }

        validateClosure(account);
        unregisterAccount(account);
        return account.getBalance();
    }

    private void validateClosure(BankAccount account) {
        if (account.isFrozen()) {
            throw new IllegalStateException(
                    "Account closure declined. "
                            + BankAccount.FROZEN_ACCOUNT_REASON);
        }
        if (account.getBalance() < 0) {
            throw new IllegalStateException(
                    "Resolve the account overdraft before closing.");
        }
    }

    void requireOwnedAccount(BankAccount account) {
        if (account == null || !accounts.contains(account)) {
            throw new IllegalArgumentException(
                    "Account does not belong to this customer.");
        }
    }

    List<BankAccount> getAccounts() {
        return Collections.unmodifiableList(accounts);
    }

    int getNumberOfAccounts() {
        return accounts.size();
    }

    double getTotalBalance() {
        double total = 0;
        for (BankAccount account : accounts) {
            total += account.getBalance();
        }
        return total;
    }

    private void registerAccount(BankAccount account) {
        accountsByNumber.put(account.getAccountNumber(), account);
    }

    private void unregisterAccount(BankAccount account) {
        accounts.remove(account);
        accountsByNumber.remove(account.getAccountNumber());
    }
}
