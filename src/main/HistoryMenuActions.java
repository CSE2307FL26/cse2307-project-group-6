package main;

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
        System.out.println("Transaction history:");
        printTransactions(history);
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
