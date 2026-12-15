package main;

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
}
