
package test;

import main.Bank;
import main.BankAccount;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

public class AdministratorAccessTest {

    private static final String ADMIN_PASSWORD = "ab123";

    @Test
    void administratorMustLogInFirst() {
        Bank bank = new Bank();
        BankAccount account = bank.getAccount(0);
        account.deposit(100);

        assertThrows(IllegalStateException.class,
            () -> bank.collectFee(account, 5));

        assertThrows(IllegalStateException.class,
            () -> bank.addInterest(account, 5));
    }

    @Test
    void correctPasswordGrantsAccess() {
        Bank bank = new Bank();
        BankAccount account = bank.getAccount(0);
        account.deposit(100);

        assertTrue(bank.loginAdministrator(ADMIN_PASSWORD));

        assertDoesNotThrow(
            () -> bank.collectFee(account, 5));

        assertEquals(95, account.getBalance(), 0.001);
    }

    @Test
    void incorrectPasswordDeniesAccess() {
        Bank bank = new Bank();

        assertFalse(bank.loginAdministrator("wrong"));

        assertThrows(IllegalStateException.class,
            () -> bank.collectFee(bank.getAccount(0), 5));
    }

    @Test
    void nullPasswordDeniesAccess() {
        Bank bank = new Bank();

        assertFalse(bank.loginAdministrator(null));

        assertThrows(IllegalStateException.class,
            () -> bank.addInterest(bank.getAccount(0), 5));
    }

    @Test
    void failedLoginClearsEarlierSuccessfulLogin() {
        Bank bank = new Bank();

        assertTrue(bank.loginAdministrator(ADMIN_PASSWORD));
        assertFalse(bank.loginAdministrator("wrong"));

        assertThrows(IllegalStateException.class,
            () -> bank.addInterest(bank.getAccount(0), 5));
    }

    @Test
    void loggingOutRevokesAccess() {
        Bank bank = new Bank();
        BankAccount account = bank.getAccount(0);
        account.deposit(100);

        assertTrue(bank.loginAdministrator(ADMIN_PASSWORD));
        bank.logoutAdministrator();

        assertThrows(IllegalStateException.class,
            () -> bank.collectFee(account, 5));
    }

    @Test
    void authenticationDoesNotCarryAcrossSessions() {
        Bank first = new Bank();
        Bank second = new Bank();

        assertTrue(first.loginAdministrator(ADMIN_PASSWORD));

        first.getAccount(0).deposit(100);

        assertDoesNotThrow(
            () -> first.collectFee(first.getAccount(0), 5));

        assertThrows(IllegalStateException.class,
            () -> second.collectFee(second.getAccount(0), 5));
    }
}
