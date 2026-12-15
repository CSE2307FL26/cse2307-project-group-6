package main;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;

final class HistoryMenuActions {
    private static final int RECENT_TRANSACTION_COUNT = 5;

    private final Bank bank;
    private final MenuIO ui;

    HistoryMenuActions(Bank bank, MenuIO ui) {
        this.bank = bank;
        this.ui = ui;
    }

    void displayRecentTransactions() {
        for (BankAccount account : bank.getAccounts()) {
            List<BankAccount.Transaction> recent = TransactionFilter.mostRecent(
                    account.getTransactionHistory(), RECENT_TRANSACTION_COUNT);
            if (!recent.isEmpty()) {
                System.out.printf("Recent transactions for account #%s:%n",
                        account.getAccountNumber());
                printTransactions(recent);
                System.out.println();
            }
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
        displayFilterOptions();
        int selection = ui.readSelection(4, "Please make a selection: ");
        try {
            printResults(applyFilter(selection, history));
        } catch (DateTimeParseException exception) {
            System.out.println("Please enter dates as YYYY-MM-DD.");
        } catch (IllegalArgumentException exception) {
            ui.printFailure("Filter", exception);
        }
    }

    private void displayFilterOptions() {
        System.out.println("Which transactions would you like to see?");
        System.out.println("1. All transactions");
        System.out.println("2. Filter by date");
        System.out.println("3. Filter by amount");
        System.out.println("4. Filter by transaction type");
    }

    private List<BankAccount.Transaction> applyFilter(
            int selection, List<BankAccount.Transaction> history) {
        return switch (selection) {
            case 2 -> filterByDate(history);
            case 3 -> filterByAmount(history);
            case 4 -> filterByType(history);
            default -> history;
        };
    }

    private List<BankAccount.Transaction> filterByDate(
            List<BankAccount.Transaction> history) {
        LocalDate start = LocalDate.parse(
                ui.readLine("Start date (YYYY-MM-DD): "));
        LocalDate end = LocalDate.parse(
                ui.readLine("End date (YYYY-MM-DD): "));
        return TransactionFilter.byDate(history, start, end);
    }

    private List<BankAccount.Transaction> filterByAmount(
            List<BankAccount.Transaction> history) {
        double minimum = readAmount("Minimum amount: ");
        double maximum = readAmount("Maximum amount: ");
        return TransactionFilter.byAmount(history, minimum, maximum);
    }

    private double readAmount(String prompt) {
        Double amount = ui.readNumber(prompt);
        while (amount == null) {
            amount = ui.readNumber(prompt);
        }
        return amount;
    }

    private List<BankAccount.Transaction> filterByType(
            List<BankAccount.Transaction> history) {
        BankAccount.TransactionType[] types =
                BankAccount.TransactionType.values();
        for (int index = 0; index < types.length; index++) {
            System.out.printf("%d. %s%n", index + 1, types[index].getLabel());
        }
        int selection = ui.readSelection(
                types.length, "Select a transaction type: ");
        return TransactionFilter.byType(history, types[selection - 1]);
    }

    private void printResults(List<BankAccount.Transaction> transactions) {
        if (transactions.isEmpty()) {
            System.out.println("No transactions match your filter.");
            return;
        }
        System.out.println("Transaction history:");
        printTransactions(transactions);
    }

    private void printTransactions(
            List<BankAccount.Transaction> transactions) {
        System.out.printf("%-12s %-14s %12s %14s%n",
                "Date", "Type", "Amount", "Balance");
        for (BankAccount.Transaction transaction : transactions) {
            printTransaction(transaction);
        }
    }

    private void printTransaction(BankAccount.Transaction transaction) {
        String sign = transaction.getType().isCredit() ? "+" : "-";
        System.out.printf("%-12s %-14s %12s %14s%n",
                transaction.getDate(),
                transaction.getType().getLabel(),
                String.format("%s$%.2f", sign, transaction.getAmount()),
                String.format("$%.2f", transaction.getBalanceAfter()));
    }
}