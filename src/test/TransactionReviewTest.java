package test;

import main.TransactionReview;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

public class TransactionReviewTest {
    private static final String OVERDRAFT_WARNING =
            "\nWarning: this will overdraw the account, "
                    + "and an overdraft fee will apply.";

    @Test
    void depositShowsAmountAndAccount() {
        assertEquals("Deposit $50.00 into account #10000001",
                TransactionReview.deposit("10000001", 50));
    }

    @Test
    void withdrawalShowsAmountAndAccount() {
        assertEquals("Withdraw $20.50 from account #10000001",
                TransactionReview.withdrawal("10000001", 20.5, 100));
    }

    @Test
    void withdrawalOfFullBalanceHasNoWarning() {
        assertEquals("Withdraw $100.00 from account #10000001",
                TransactionReview.withdrawal("10000001", 100, 100));
    }

    @Test
    void withdrawalAboveBalanceWarnsAboutOverdraft() {
        assertEquals("Withdraw $100.01 from account #10000001"
                        + OVERDRAFT_WARNING,
                TransactionReview.withdrawal("10000001", 100.01, 100));
    }

    @Test
    void transferShowsAmountAndBothAccounts() {
        assertEquals(
                "Transfer $75.00 from account #10000001 to account #10000002",
                TransactionReview.transfer("10000001", "10000002", 75));
    }
}