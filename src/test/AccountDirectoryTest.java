
package test;

import main.Bank;
import main.BankAccount;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;
import org.junit.jupiter.api.Test;

public class AccountDirectoryTest {

    private static final String CUSTOMER_SSN = "123-45-6789";
    private static final String OTHER_SSN = "234-56-7890";

    @Test
    void newBankStartsWithOneOwnedAccount() {
        Bank bank = new Bank(CUSTOMER_SSN);

        assertEquals(1, bank.getNumberOfAccounts());
        assertEquals(CUSTOMER_SSN, bank.getAccount(0).getSsn());
    }

    @Test
    void openingAccountRegistersItForLookup() {
        Bank bank = new Bank(CUSTOMER_SSN);
        BankAccount account = bank.openAccount();

        assertEquals(2, bank.getNumberOfAccounts());
        assertSame(account, bank.getAccount(1));
        assertSame(account,
            bank.getAccountByNumber(account.getAccountNumber()));
        assertSame(account,
            bank.findAccountByNumber(account.getAccountNumber()));
    }

    @Test
    void otherCustomerAccountIsRegisteredButNotOwned() {
        Bank bank = new Bank(CUSTOMER_SSN);
        BankAccount other =
            bank.openAccountForOtherCustomer(OTHER_SSN);

        assertEquals(1, bank.getNumberOfAccounts());
        assertFalse(bank.getAccounts().contains(other));
        assertSame(other,
            bank.findAccountByNumber(other.getAccountNumber()));
    }

    @Test
    void ownedAccountListCannotBeModifiedExternally() {
        Bank bank = new Bank(CUSTOMER_SSN);
        List<BankAccount> accounts = bank.getAccounts();

        assertThrows(UnsupportedOperationException.class,
            () -> accounts.add(new BankAccount()));

        assertEquals(1, bank.getNumberOfAccounts());
    }

    @Test
    void invalidAccountIndicesAreRejected() {
        Bank bank = new Bank(CUSTOMER_SSN);

        assertThrows(IllegalArgumentException.class,
            () -> bank.getAccount(-1));

        assertThrows(IllegalArgumentException.class,
            () -> bank.getAccount(1));
    }

    @Test
    void unknownAccountNumbersAreRejected() {
        Bank bank = new Bank(CUSTOMER_SSN);

        assertThrows(IllegalArgumentException.class,
            () -> bank.getAccountByNumber("00000000"));

        assertThrows(IllegalArgumentException.class,
            () -> bank.findAccountByNumber("00000000"));
    }

    @Test
    void transferBetweenOwnedAccountsMovesMoney() {
        Bank bank = new Bank(CUSTOMER_SSN);
        BankAccount source = bank.getAccount(0);
        BankAccount target = bank.openAccount();

        source.deposit(100);
        bank.transferBetweenOwnAccounts(source, target, 40);

        assertEquals(60, source.getBalance(), 0.001);
        assertEquals(40, target.getBalance(), 0.001);
    }

    @Test
    void ownedTransfersRejectOutsideAccounts() {
        Bank bank = new Bank(CUSTOMER_SSN);
        BankAccount external =
            bank.openAccountForOtherCustomer(OTHER_SSN);

        assertThrows(IllegalArgumentException.class,
            () -> bank.transferBetweenOwnAccounts(
                bank.getAccount(0), external, 10));
    }

    @Test
    void transferToRegisteredOtherCustomerWorks() {
        Bank bank = new Bank(CUSTOMER_SSN);
        BankAccount source = bank.getAccount(0);
        BankAccount recipient =
            bank.openAccountForOtherCustomer(OTHER_SSN);

        source.deposit(75);
        bank.transferToAccountNumber(
            source, recipient.getAccountNumber(), 25);

        assertEquals(50, source.getBalance(), 0.001);
        assertEquals(25, recipient.getBalance(), 0.001);
    }

    @Test
    void transferFromOutsideAccountIsRejected() {
        Bank bank = new Bank(CUSTOMER_SSN);
        BankAccount outside =
            bank.openAccountForOtherCustomer(OTHER_SSN);

        String ownNumber = bank.getAccount(0).getAccountNumber();

        assertThrows(IllegalArgumentException.class,
            () -> bank.transferToAccountNumber(
                outside, ownNumber, 10));
    }

    @Test
    void mergeTransfersFundsAndRemovesSource() {
        Bank bank = new Bank(CUSTOMER_SSN);
        BankAccount target = bank.getAccount(0);
        BankAccount source = bank.openAccount();

        target.deposit(25);
        source.deposit(50);

        assertSame(target, bank.mergeAccounts(
            source.getAccountNumber(), target.getAccountNumber()));

        assertEquals(75, target.getBalance(), 0.001);
        assertEquals(1, bank.getNumberOfAccounts());

        assertThrows(IllegalArgumentException.class,
            () -> bank.findAccountByNumber(source.getAccountNumber()));
    }

    @Test
    void mergingAnAccountIntoItselfIsRejected() {
        Bank bank = new Bank(CUSTOMER_SSN);
        String number = bank.getAccount(0).getAccountNumber();

        assertThrows(IllegalArgumentException.class,
            () -> bank.mergeAccounts(number, number));
    }

    @Test
    void mergeRejectsFrozenSourceOrTarget() {
        Bank bank = new Bank(CUSTOMER_SSN);
        BankAccount target = bank.getAccount(0);
        BankAccount source = bank.openAccount();

        source.freeze();

        assertThrows(IllegalStateException.class,
            () -> bank.mergeAccounts(
                source.getAccountNumber(), target.getAccountNumber()));

        source.unfreeze();
        target.freeze();

        assertThrows(IllegalStateException.class,
            () -> bank.mergeAccounts(
                source.getAccountNumber(), target.getAccountNumber()));
    }

    @Test
    void mergeRejectsAnOverdrawnSource() {
        Bank bank = new Bank(CUSTOMER_SSN);
        BankAccount source = bank.openAccount();

        source.withdraw(10);
        String target = bank.getAccount(0).getAccountNumber();

        assertThrows(IllegalStateException.class,
            () -> bank.mergeAccounts(source.getAccountNumber(), target));
    }

    @Test
    void closingAccountReturnsPayoutAndRemovesRegistration() {
        Bank bank = new Bank(CUSTOMER_SSN);
        BankAccount second = bank.openAccount();

        second.deposit(40);

        assertEquals(40, bank.closeAccount(1), 0.001);
        assertEquals(1, bank.getNumberOfAccounts());

        assertThrows(IllegalArgumentException.class,
            () -> bank.findAccountByNumber(second.getAccountNumber()));
    }

    @Test
    void cannotCloseLastAccount() {
        Bank bank = new Bank(CUSTOMER_SSN);

        assertThrows(IllegalStateException.class,
            () -> bank.closeAccount(0));
    }

    @Test
    void cannotCloseFrozenOrOverdrawnAccount() {
        Bank bank = new Bank(CUSTOMER_SSN);
        BankAccount second = bank.openAccount();

        second.freeze();

        assertThrows(IllegalStateException.class,
            () -> bank.closeAccount(1));

        second.unfreeze();
        second.withdraw(10);

        assertThrows(IllegalStateException.class,
            () -> bank.closeAccount(1));
    }

    @Test
    void freezeToggleWorksOnlyForOwnedAccounts() {
        Bank bank = new Bank(CUSTOMER_SSN);
        BankAccount owned = bank.getAccount(0);
        BankAccount outside =
            bank.openAccountForOtherCustomer(OTHER_SSN);

        assertTrue(bank.toggleAccountFreeze(owned));
        assertFalse(bank.toggleAccountFreeze(owned));

        assertThrows(IllegalArgumentException.class,
            () -> bank.toggleAccountFreeze(outside));
    }
}