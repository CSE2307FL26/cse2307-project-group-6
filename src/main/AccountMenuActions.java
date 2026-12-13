
package main;

import java.io.IOException;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;

final class AccountMenuActions {
    private final Bank bank;
    private final MenuIO ui;

    AccountMenuActions(Bank bank, MenuIO ui) {
        this.bank = bank;
        this.ui = ui;
    }

    void performDeposit() {
        BankAccount account = ui.selectAccount(
                "Which account would you like to deposit into?");
        Double amount = ui.readNumber(
                "How much would you like to deposit: ");
        if (amount == null)
            return;
        try {
            account.deposit(amount);
            ui.printBalance(account);
        } catch (IllegalArgumentException | IllegalStateException exception) {
            ui.printFailure("Deposit", exception);
        }
    }


    void creditScore() {
        double total = bank.getTotalBalance();
        int score = CreditScore.calculateCreditScore(total);

        System.out.printf("Combined balance across %d accounts: $%.2f%n",
                bank.getNumberOfAccounts(), total);
        System.out.printf("Credit score: %d%n", score);
        System.out.println(CreditScore.explainCreditScore(total));
    }

    void performWithdraw() {
        BankAccount account = ui.selectAccount(
                "Which account would you like to withdraw from?");
        Double amount = ui.readNumber(
                "How much would you like to withdraw: ");
        if (amount == null)
            return;
        try {
            account.withdraw(amount);
            ui.printBalance(account);
        } catch (IllegalArgumentException | IllegalStateException exception) {
            ui.printFailure("Withdrawal", exception);
        }
    }

    void mergeTwoAccounts() {
        int count = bank.getNumberOfAccounts();
        if (count < 2) {
            System.out.println("You need at least two accounts to merge.");
            return;
        }
        ui.displayAccounts();
        int sourceIndex = ui.readSelection(count,
                "Select the account to merge FROM (it will be closed): ") - 1;
        int targetIndex = ui.readSelection(count,
                "Select the account to merge INTO: ") - 1;
        mergeSelectedAccounts(
                bank.getAccount(sourceIndex), bank.getAccount(targetIndex));
    }

    private void mergeSelectedAccounts(
            BankAccount source, BankAccount target) {
        try {
            bank.mergeAccounts(
                    source.getAccountNumber(), target.getAccountNumber());
            System.out.printf(
                    "Merged account #%s into #%s. New balance: $%.2f%n",
                    source.getAccountNumber(),
                    target.getAccountNumber(), target.getBalance());
        } catch (IllegalArgumentException | IllegalStateException exception) {
            ui.printFailure("Merge", exception);
        }
    }

    void displayBalance() {
        BankAccount account = ui.selectAccount(
                "Which account's balance would you like to check?");
        ui.printBalance(account);
    }

    void addBeneficiary() {
        BankAccount account = ui.selectAccount(
                "Which account is this beneficiary for?");
        String beneficiarySsn = ui.readLine(
                "Enter the beneficiary's SSN (123-45-6789): ");
        try {
            bank.addBeneficiary(account, beneficiarySsn);
            System.out.printf("Beneficiary %s added to account #%s.%n",
                    BankAccount.maskSsn(beneficiarySsn), account.getAccountNumber());
        } catch (IllegalArgumentException | IllegalStateException exception) {
            ui.printFailure("Add beneficiary", exception);
        }
    }

    void viewTransactionHistory() {
        BankAccount account = ui.selectAccount(
                "Which account's history would you like to view?");
        List<BankAccount.Transaction> history = account.getTransactionHistory();
        if (history.isEmpty()) {
            System.out.println("No transactions yet.");
            return;
        }
        System.out.println("Transaction history:");
        System.out.printf(
                "%-14s %12s %14s%n", "Type", "Amount", "Balance");
        for (BankAccount.Transaction transaction : history) {
            printTransaction(transaction);
        }
    }

    private void printTransaction(BankAccount.Transaction transaction) {
        String sign = transaction.getType().isCredit() ? "+" : "-";
        System.out.printf(
                "%-14s %12s %14s%n",
                transaction.getType().getLabel(),
                String.format("%s$%.2f", sign, transaction.getAmount()),
                String.format("$%.2f", transaction.getBalanceAfter()));
    }

    void exportTransactionHistory() {
        BankAccount account = ui.selectAccount(
                "Which account's transaction history would you like to export?");
        String suggested = "transactions_" + account.getAccountNumber() + ".csv";
        String filename = ui.readLine(
                "Enter a CSV file path (press Enter for " + suggested + "): ");
        if (filename.isEmpty())
            filename = suggested;
        else if (!filename.toLowerCase(Locale.ROOT).endsWith(".csv"))
            filename += ".csv";
        try {
            Path path = Path.of(filename);
            TransactionCSVExporter.export(account, path);
            System.out.println("Transaction history exported to: " + path.toAbsolutePath());
        } catch (IOException | InvalidPathException exception) {
            ui.printFailure("CSV export", exception);
        }
    }

    void openNewAccount() {
        AccountType type = ui.selectAccountType();
        BankAccount account = bank.openAccount(type);

        System.out.printf(
            "%s account opened! Account #%s (SSN %s)%n",
            type.getLabel(),
            account.getAccountNumber(),
            account.getMaskedSsn());

        System.out.printf(
            "You now have %d accounts.%n",
            bank.getNumberOfAccounts());
    }

    void closeExistingAccount() {
        int count = bank.getNumberOfAccounts();
        if (count == 1) {
            System.out.println("You cannot close your only account.");
            return;
        }
        ui.displayAccounts();
        int index = ui.readSelection(count,
                "Select the account number to close: ") - 1;
        closeSelectedAccount(index);
    }

    private void closeSelectedAccount(int index) {
        try {
            double payout = bank.closeAccount(index);
            System.out.printf(
                    "Account closed. Payout: $%.2f%n", payout);
        } catch (IllegalArgumentException | IllegalStateException exception) {
            ui.printFailure("Account closure", exception);
        }
    }

    void performFreezeAccount() {
        BankAccount account = ui.selectAccount(
                "Which account would you like to freeze or unfreeze?");
        try {
            boolean frozen = bank.toggleAccountFreeze(account);
            printFreezeStatus(account, frozen);
        } catch (IllegalArgumentException | IllegalStateException exception) {
            ui.printFailure("Account freeze", exception);
        }
    }

    private void printFreezeStatus(
            BankAccount account, boolean frozen) {
        if (frozen) {
            System.out.printf(
                    "Account #%s has been frozen.%n",
                    account.getAccountNumber());
            System.out.println(
                    "All transactions on this account are now restricted.");
            System.out.println(BankAccount.FROZEN_ACCOUNT_REASON);
        } else {
            System.out.printf(
                    "Account #%s has been unfrozen successfully.%n",
                    account.getAccountNumber());
            System.out.println(
                    "All account transactions have been restored.");
        }
    }
}
