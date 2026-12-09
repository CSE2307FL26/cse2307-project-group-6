
package test;

import main.BankAccount;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

public class AccountValidationTest {

    @Test
    void activeAccountAcceptsValidDeposits() {
        BankAccount account = new BankAccount();

        assertDoesNotThrow(() -> account.deposit(0.01));
        assertDoesNotThrow(() -> account.deposit(100));

        assertEquals(100.01, account.getBalance(), 0.001);
    }

    @Test
    void frozenAccountRejectsTransactions() {
        BankAccount account = new BankAccount();
        account.deposit(100);
        account.freeze();

        assertThrows(IllegalStateException.class,
            () -> account.deposit(10));

        assertThrows(IllegalStateException.class,
            () -> account.withdraw(10));

        assertThrows(IllegalStateException.class,
            () -> account.addInterest(5));
    }

    @Test
    void invalidTransactionAmountsAreRejected() {
        BankAccount account = new BankAccount();

        double[] amounts = {
            0, -1, Double.NaN,
            Double.POSITIVE_INFINITY,
            Double.NEGATIVE_INFINITY
        };

        for (double amount : amounts) {
            assertThrows(IllegalArgumentException.class,
                () -> account.deposit(amount));
        }

        assertEquals(0, account.getBalance(), 0.001);
    }

    @Test
    void transferOfFullBalanceIsAllowed() {
        BankAccount source = new BankAccount();
        BankAccount target = new BankAccount();

        source.deposit(50);
        source.transfer(target, 50);

        assertEquals(0, source.getBalance(), 0.001);
        assertEquals(50, target.getBalance(), 0.001);
    }

    @Test
    void transferWithInsufficientFundsIsRejected() {
        BankAccount source = new BankAccount();
        BankAccount target = new BankAccount();

        source.deposit(50);

        assertThrows(IllegalArgumentException.class,
            () -> source.transfer(target, 51));

        assertEquals(50, source.getBalance(), 0.001);
        assertEquals(0, target.getBalance(), 0.001);
    }

    @Test
    void zeroAndPositiveInterestRatesAreAccepted() {
        BankAccount account = new BankAccount();
        account.deposit(100);

        assertDoesNotThrow(() -> account.addInterest(0));
        assertDoesNotThrow(() -> account.addInterest(5));

        assertEquals(105, account.getBalance(), 0.001);
    }

    @Test
    void invalidInterestRatesAreRejected() {
        BankAccount account = new BankAccount();
        account.deposit(100);

        double[] rates = {
            -1, Double.NaN,
            Double.POSITIVE_INFINITY,
            Double.NEGATIVE_INFINITY
        };

        for (double rate : rates) {
            assertThrows(IllegalArgumentException.class,
                () -> account.addInterest(rate));
        }

        assertEquals(100, account.getBalance(), 0.001);
    }

    @Test
    void nullOrSameTransferDestinationIsRejected() {
        BankAccount source = new BankAccount();
        source.deposit(100);

        assertThrows(IllegalArgumentException.class,
            () -> source.transfer(null, 10));

        assertThrows(IllegalArgumentException.class,
            () -> source.transfer(source, 10));

        assertEquals(100, source.getBalance(), 0.001);
    }

    @Test
    void validDestinationAcceptsTransfer() {
        BankAccount source = new BankAccount();
        BankAccount target = new BankAccount();

        source.deposit(100);
        target.deposit(20);

        assertDoesNotThrow(() -> source.transfer(target, 10));

        assertEquals(90, source.getBalance(), 0.001);
        assertEquals(30, target.getBalance(), 0.001);
    }

    @Test
    void destinationBalanceOverflowIsRejected() {
        BankAccount source = new BankAccount();
        BankAccount target = new BankAccount();

        source.deposit(Double.MAX_VALUE);
        target.deposit(Double.MAX_VALUE);

        assertThrows(IllegalArgumentException.class,
            () -> source.transfer(target, Double.MAX_VALUE));

        assertEquals(Double.MAX_VALUE, source.getBalance());
        assertEquals(Double.MAX_VALUE, target.getBalance());
    }

    @Test
    void frozenDestinationRejectsTransfer() {
        BankAccount source = new BankAccount();
        BankAccount target = new BankAccount();

        source.deposit(100);
        target.freeze();

        assertThrows(IllegalStateException.class,
            () -> source.transfer(target, 10));

        assertEquals(100, source.getBalance(), 0.001);
        assertEquals(0, target.getBalance(), 0.001);
    }
}
