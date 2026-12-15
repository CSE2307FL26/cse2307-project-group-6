package test;

import main.BankAccount;
import main.BankAccount.Transaction;
import main.BankAccount.TransactionType;
import main.TransactionFilter;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.Test;

public class TransactionFilterTest {
    private static final LocalDate DEC_1 = LocalDate.of(2026, 12, 1);
    private static final LocalDate DEC_5 = LocalDate.of(2026, 12, 5);
    private static final LocalDate DEC_10 = LocalDate.of(2026, 12, 10);

    private final Transaction deposit =
            new Transaction(TransactionType.DEPOSIT, 100, 100, DEC_1);
    private final Transaction withdrawal =
            new Transaction(TransactionType.WITHDRAWAL, 30, 70, DEC_5);
    private final Transaction fee =
            new Transaction(TransactionType.FEE, 10, 60, DEC_10);
    private final List<Transaction> history =
            List.of(deposit, withdrawal, fee);

    @Test
    void mostRecentReturnsNewestFirst() {
        assertEquals(List.of(fee, withdrawal),
                TransactionFilter.mostRecent(history, 2));
    }

    @Test
    void mostRecentReturnsOnlyFiveOfSixTransactions() {
        BankAccount account = new BankAccount();
        for (int amount = 1; amount <= 6; amount++) {
            account.deposit(amount);
        }

        List<Transaction> recent = TransactionFilter.mostRecent(
                account.getTransactionHistory(), 5);

        assertEquals(5, recent.size());
        assertEquals(6, recent.get(0).getAmount());
        assertEquals(2, recent.get(4).getAmount());
    }

    @Test
    void mostRecentReturnsEverythingWhenHistoryIsShort() {
        assertEquals(List.of(fee, withdrawal, deposit),
                TransactionFilter.mostRecent(history, 5));
    }

    @Test
    void mostRecentOfEmptyHistoryIsEmpty() {
        assertTrue(TransactionFilter.mostRecent(List.of(), 5).isEmpty());
    }

    @Test
    void mostRecentRejectsNegativeCount() {
        assertThrows(IllegalArgumentException.class,
                () -> TransactionFilter.mostRecent(history, -1));
    }

    @Test
    void byTypeReturnsOnlyMatchingType() {
        assertEquals(List.of(withdrawal),
                TransactionFilter.byType(history, TransactionType.WITHDRAWAL));
    }

    @Test
    void byTypeReturnsEmptyWhenNothingMatches() {
        assertTrue(TransactionFilter.byType(
                history, TransactionType.INTEREST).isEmpty());
    }

    @Test
    void byAmountIncludesMinimumAndMaximum() {
        assertEquals(List.of(withdrawal, fee),
                TransactionFilter.byAmount(history, 10, 30));
    }

    @Test
    void byAmountRejectsMinimumAboveMaximum() {
        assertThrows(IllegalArgumentException.class,
                () -> TransactionFilter.byAmount(history, 50, 10));
    }

    @Test
    void byDateIncludesStartAndEndDates() {
        assertEquals(List.of(deposit, withdrawal),
                TransactionFilter.byDate(history, DEC_1, DEC_5));
    }

    @Test
    void byDateRejectsStartAfterEnd() {
        assertThrows(IllegalArgumentException.class,
                () -> TransactionFilter.byDate(history, DEC_10, DEC_1));
    }

    @Test
    void newTransactionsAreDatedToday() {
        LocalDate before = LocalDate.now();
        BankAccount account = new BankAccount();
        account.deposit(50);
        LocalDate date = account.getTransactionHistory().get(0).getDate();

        assertTrue(!date.isBefore(before) && !date.isAfter(LocalDate.now()));
    }
}