
package test;

import main.AccountType;
import main.Bank;
import main.BankAccount;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;

public class AccountTypeTest {

    @Test
    void existingConstructorsDefaultToChecking() {
        assertEquals(AccountType.CHECKING,
            new BankAccount().getAccountType());

        assertEquals(AccountType.CHECKING,
            new BankAccount("123-45-6789").getAccountType());

        assertEquals(AccountType.CHECKING,
            new Bank().getAccount(0).getAccountType());
    }

    @Test
    void typedConstructorsSetType() {
        assertEquals(AccountType.SAVINGS,
            new BankAccount(AccountType.SAVINGS).getAccountType());

        assertEquals(AccountType.SAVINGS,
            new BankAccount("123-45-6789",
                AccountType.SAVINGS).getAccountType());
    }

    @Test
    void bankOpensBothAccountTypes() {
        Bank bank = new Bank("123-45-6789");
        BankAccount savings = bank.openAccount(AccountType.SAVINGS);
        BankAccount checking = bank.openAccount(AccountType.CHECKING);

        assertEquals(AccountType.SAVINGS, savings.getAccountType());
        assertEquals(AccountType.CHECKING, checking.getAccountType());
        assertEquals("123-45-6789", savings.getSsn());
        assertEquals(3, bank.getNumberOfAccounts());
    }

    @Test
    void noArgumentBankOpenAccountStillCreatesChecking() {
        Bank bank = new Bank();

        assertEquals(AccountType.CHECKING,
            bank.openAccount().getAccountType());
    }

    @Test
    void rejectsNullType() {
        assertThrows(IllegalArgumentException.class,
            () -> new BankAccount((AccountType) null));

        assertThrows(IllegalArgumentException.class,
            () -> new BankAccount("123-45-6789", null));

        assertThrows(IllegalArgumentException.class,
            () -> new Bank().openAccount((AccountType) null));
    }

    @Test
    void oldSsnConstructorStillRejectsNull() {
        assertThrows(IllegalArgumentException.class,
            () -> new BankAccount((String) null));
    }

    @Test
    void transfersBetweenTypesPreserveTypes() {
        Bank bank = new Bank();
        BankAccount checking = bank.getAccount(0);
        BankAccount savings = bank.openAccount(AccountType.SAVINGS);

        checking.deposit(100);
        bank.transferBetweenOwnAccounts(checking, savings, 25);

        assertEquals(75, checking.getBalance(), 0.001);
        assertEquals(25, savings.getBalance(), 0.001);
        assertEquals(AccountType.CHECKING, checking.getAccountType());
        assertEquals(AccountType.SAVINGS, savings.getAccountType());
    }

    @Test
    void mergePreservesTargetTypeAndBeneficiaries() {
        Bank bank = new Bank("123-45-6789");
        BankAccount checking = bank.getAccount(0);
        BankAccount savings = bank.openAccount(AccountType.SAVINGS);

        checking.addBeneficiary("345-67-8901");
        checking.deposit(50);

        bank.mergeAccounts(
            checking.getAccountNumber(),
            savings.getAccountNumber());

        assertEquals(AccountType.SAVINGS, savings.getAccountType());
        assertEquals(50, savings.getBalance(), 0.001);
        assertEquals(1, savings.getBeneficiarySsns().size());
    }

    @Test
    void creditScoreTotalIncludesSavings() {
        Bank bank = new Bank();
        bank.getAccount(0).deposit(800);
        bank.openAccount(AccountType.SAVINGS).deposit(400);

        assertEquals(1200, bank.getTotalBalance(), 0.001);
    }

    @Test
    void savingsAccountsRetainFrozenBehavior() {
        BankAccount savings = new BankAccount(AccountType.SAVINGS);
        savings.freeze();

        assertThrows(IllegalStateException.class,
            () -> savings.deposit(10));
    }
}
