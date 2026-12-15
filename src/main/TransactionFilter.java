package main;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class TransactionFilter {
    private TransactionFilter() {}

    public static List<BankAccount.Transaction> mostRecent(
            List<BankAccount.Transaction> history, int count) {
        if (count < 0) {
            throw new IllegalArgumentException("Count cannot be negative.");
        }
        int firstIndex = Math.max(0, history.size() - count);
        List<BankAccount.Transaction> recent =
                new ArrayList<>(history.subList(firstIndex, history.size()));
        Collections.reverse(recent);
        return recent;
    }

    public static List<BankAccount.Transaction> byType(
            List<BankAccount.Transaction> history,
            BankAccount.TransactionType type) {
        return history.stream()
                .filter(transaction -> transaction.getType() == type)
                .toList();
    }

    public static List<BankAccount.Transaction> byAmount(
            List<BankAccount.Transaction> history,
            double minimum, double maximum) {
        if (minimum > maximum) {
            throw new IllegalArgumentException(
                    "Minimum amount cannot be greater than maximum amount.");
        }
        return history.stream()
                .filter(transaction -> transaction.getAmount() >= minimum
                        && transaction.getAmount() <= maximum)
                .toList();
    }

    public static List<BankAccount.Transaction> byDate(
            List<BankAccount.Transaction> history,
            LocalDate start, LocalDate end) {
        if (start.isAfter(end)) {
            throw new IllegalArgumentException(
                    "Start date cannot be after end date.");
        }
        return history.stream()
                .filter(transaction -> !transaction.getDate().isBefore(start)
                        && !transaction.getDate().isAfter(end))
                .toList();
    }
}
