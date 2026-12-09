package test;

import main.Bank;
import main.BankAccount;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.Test;

public class BankTest {

    private static final String TEST_SSN = "123-45-6789";
    private static final String OTHER_SSN = "234-56-7890";

    @Test
    public void testNewBankHasOneAccount() {
        Bank bank = new Bank();
        assertEquals(1, bank.getNumberOfAccounts());
    }

    @Test
    public void testNewBankStartingAccountIsEmpty() {
        Bank bank = new Bank();
        assertEquals(0, bank.getAccount(0).getBalance(), 0.01);
    }

    @Test
    public void testNumberOfAccountsTracksOpenAndClose() {
        Bank bank = new Bank();
        bank.openAccount();
        bank.openAccount();

        assertEquals(3, bank.getNumberOfAccounts());

        bank.closeAccount(2);
        assertEquals(2, bank.getNumberOfAccounts());
    }

    @Test
    public void testOpenAccountReturnsNewAccount() {
        Bank bank = new Bank();
        BankAccount opened = bank.openAccount();

        assertNotNull(opened);
        assertEquals(0, opened.getBalance(), 0.01);
    }

    @Test
    public void testOpenAccountAddsAccount() {
        Bank bank = new Bank();
        bank.openAccount();
        assertEquals(2, bank.getNumberOfAccounts());
    }

    @Test
    public void testOpenedAccountIsStoredAtNextIndex() {
        Bank bank = new Bank();
        BankAccount opened = bank.openAccount();
        assertSame(opened, bank.getAccount(1));
    }

    @Test
    public void testOpenedAccountCanReceiveMoney() {
        Bank bank = new Bank();
        BankAccount opened = bank.openAccount();
        opened.deposit(40);

        assertEquals(40, bank.getAccount(1).getBalance(), 0.01);
    }

    @Test
    public void testOpenedAccountsAreSeparate() {
        Bank bank = new Bank();
        BankAccount first = bank.getAccount(0);
        BankAccount second = bank.openAccount();

        first.deposit(100);

        assertNotSame(first, second);
        assertEquals(0, second.getBalance(), 0.01);
    }

    @Test
    public void testGetAccountReturnsSameAccountEachTime() {
        Bank bank = new Bank();
        assertSame(bank.getAccount(0), bank.getAccount(0));
    }

    @Test
    public void testGetAccountNegativeIndexThrows() {
        Bank bank = new Bank();
        assertThrows(IllegalArgumentException.class,
                () -> bank.getAccount(-1));
    }

    @Test
    public void testGetAccountIndexTooLargeThrows() {
        Bank bank = new Bank();
        assertThrows(IllegalArgumentException.class,
                () -> bank.getAccount(1));
    }

    @Test
    public void testCloseAccountReturnsBalance() {
        Bank bank = new Bank();
        BankAccount second = bank.openAccount();
        second.deposit(75);

        assertEquals(75, bank.closeAccount(1), 0.01);
    }

    @Test
    public void testCloseEmptyAccountReturnsZero() {
        Bank bank = new Bank();
        bank.openAccount();

        assertEquals(0, bank.closeAccount(1), 0.01);
    }

    @Test
    public void testCloseAccountRemovesAccount() {
        Bank bank = new Bank();
        BankAccount second = bank.openAccount();
        bank.closeAccount(1);

        assertEquals(1, bank.getNumberOfAccounts());
        assertFalse(bank.getAccounts().contains(second));
    }

    @Test
    public void testCloseAccountShiftsLaterAccountsDown() {
        Bank bank = new Bank();
        bank.openAccount();
        BankAccount third = bank.openAccount();
        bank.closeAccount(1);

        assertSame(third, bank.getAccount(1));
    }

    @Test
    public void testCannotCloseOnlyAccount() {
        Bank bank = new Bank();

        assertThrows(IllegalStateException.class,
                () -> bank.closeAccount(0));

        assertEquals(1, bank.getNumberOfAccounts());
    }

    @Test
    public void testCannotCloseNonexistentAccount() {
        Bank bank = new Bank();
        bank.openAccount();

        assertThrows(IllegalArgumentException.class,
                () -> bank.closeAccount(5));
        assertThrows(IllegalArgumentException.class,
                () -> bank.closeAccount(-1));

        assertEquals(2, bank.getNumberOfAccounts());
    }

    @Test
    public void testGetAccountsReturnsAllAccountsInOrder() {
        Bank bank = new Bank();
        BankAccount first = bank.getAccount(0);
        BankAccount second = bank.openAccount();

        List<BankAccount> accounts = bank.getAccounts();

        assertEquals(2, accounts.size());
        assertSame(first, accounts.get(0));
        assertSame(second, accounts.get(1));
    }

    @Test
    public void testGetAccountsIsUnmodifiable() {
        Bank bank = new Bank();
        List<BankAccount> accounts = bank.getAccounts();

        assertThrows(UnsupportedOperationException.class,
                () -> accounts.add(new BankAccount()));

        assertEquals(1, bank.getNumberOfAccounts());
    }

    @Test
    public void testGetAccountsReflectsNewlyOpenedAccount() {
        Bank bank = new Bank();
        BankAccount opened = bank.openAccount();

        assertTrue(bank.getAccounts().contains(opened));
    }

    @Test
    public void testBankStoresSsn() {
        Bank bank = new Bank(TEST_SSN);

        assertEquals(TEST_SSN, bank.getSsn());
        assertEquals("***-**-6789", bank.getMaskedSsn());
    }

    @Test
    public void testOpenedAccountHasBankSsn() {
        Bank bank = new Bank(TEST_SSN);
        BankAccount opened = bank.openAccount();

        assertEquals(TEST_SSN, opened.getSsn());
    }

    @Test
    public void testGetAccountByNumber() {
        Bank bank = new Bank(TEST_SSN);
        BankAccount opened = bank.openAccount();

        assertSame(
                opened,
                bank.getAccountByNumber(opened.getAccountNumber()));
    }

    @Test
    public void testGetAccountByUnknownNumberThrows() {
        Bank bank = new Bank(TEST_SSN);

        assertThrows(IllegalArgumentException.class,
                () -> bank.getAccountByNumber("00000000"));
    }

    // Account merging tests.

    @Test
    void mergeMovesBalanceAndRemovesSource() {
        Bank bank = new Bank(TEST_SSN);
        BankAccount target = bank.getAccount(0);
        BankAccount source = bank.openAccount();

        source.deposit(50);
        target.deposit(100);

        assertSame(
                target,
                bank.mergeAccounts(
                        source.getAccountNumber(),
                        target.getAccountNumber()));

        assertEquals(150, target.getBalance(), 0.01);
        assertEquals(1, bank.getNumberOfAccounts());

        assertThrows(IllegalArgumentException.class,
                () -> bank.findAccountByNumber(
                        source.getAccountNumber()));
    }

    @Test
    void mergeEmptyAccount() {
        Bank bank = new Bank(TEST_SSN);
        BankAccount target = bank.getAccount(0);
        BankAccount source = bank.openAccount();

        bank.mergeAccounts(
                source.getAccountNumber(),
                target.getAccountNumber());

        assertEquals(1, bank.getNumberOfAccounts());
    }

    @Test
    void mergeIntoSelfIsRejected() {
        Bank bank = new Bank();
        String number = bank.getAccount(0).getAccountNumber();

        assertThrows(IllegalArgumentException.class,
                () -> bank.mergeAccounts(number, number));
    }

    @Test
    void cannotMergeWithAnotherCustomersAccount() {
        Bank bank = new Bank(TEST_SSN);
        BankAccount other = bank.openAccountForOtherCustomer(OTHER_SSN);

        assertThrows(IllegalArgumentException.class,
                () -> bank.mergeAccounts(
                        other.getAccountNumber(),
                        bank.getAccount(0).getAccountNumber()));
    }

    @Test
    void cannotMergeFrozenSourceOrDestination() {
        Bank bank = new Bank();
        BankAccount target = bank.getAccount(0);
        BankAccount source = bank.openAccount();

        source.freeze();

        assertThrows(IllegalStateException.class,
                () -> bank.mergeAccounts(
                        source.getAccountNumber(),
                        target.getAccountNumber()));

        source.unfreeze();
        target.freeze();

        assertThrows(IllegalStateException.class,
                () -> bank.mergeAccounts(
                        source.getAccountNumber(),
                        target.getAccountNumber()));

        assertEquals(2, bank.getNumberOfAccounts());
    }

    @Test
    void cannotMergeNegativeBalanceAccount() {
        Bank bank = new Bank();
        BankAccount target = bank.getAccount(0);
        BankAccount source = bank.openAccount();

        source.withdraw(10);

        assertThrows(IllegalStateException.class,
                () -> bank.mergeAccounts(
                        source.getAccountNumber(),
                        target.getAccountNumber()));
    }

    @Test
    void cannotCloseOverdrawnAccount() {
        Bank bank = new Bank();
        BankAccount account = bank.openAccount();
        account.withdraw(10);

        assertThrows(IllegalStateException.class,
                () -> bank.closeAccount(1));
    }

    // Transfers to other customers.

    @Test
    public void testTransferToOtherCustomerMovesMoney() {
        Bank bank = new Bank();
        BankAccount myAccount = bank.getAccount(0);
        BankAccount otherAccount = bank.openAccountForOtherCustomer(OTHER_SSN);

        myAccount.deposit(100);

        bank.transferToAccountNumber(
                myAccount,
                otherAccount.getAccountNumber(),
                40);

        assertEquals(60, myAccount.getBalance(), 0.01);
        assertEquals(40, otherAccount.getBalance(), 0.01);
    }

    @Test
    public void testTransferToOtherCustomerRecordsBothSides() {
        Bank bank = new Bank();
        BankAccount myAccount = bank.getAccount(0);
        BankAccount otherAccount = bank.openAccountForOtherCustomer(OTHER_SSN);

        myAccount.deposit(100);

        bank.transferToAccountNumber(
                myAccount,
                otherAccount.getAccountNumber(),
                40);

        assertEquals(
                BankAccount.TransactionType.TRANSFER_OUT,
                myAccount.getTransactionHistory().get(1).getType());

        assertEquals(
                BankAccount.TransactionType.TRANSFER_IN,
                otherAccount.getTransactionHistory().get(0).getType());
    }

    @Test
    public void testOtherCustomerAccountIsNotListedAsMine() {
        Bank bank = new Bank();
        bank.openAccountForOtherCustomer(OTHER_SSN);

        assertEquals(1, bank.getNumberOfAccounts());
    }

    @Test
    public void testFindAccountByNumberFindsMyAccount() {
        Bank bank = new Bank();
        BankAccount myAccount = bank.getAccount(0);

        assertSame(
                myAccount,
                bank.findAccountByNumber(myAccount.getAccountNumber()));
    }

    @Test
    public void testTransferToNonexistentAccountFails() {
        Bank bank = new Bank();
        BankAccount myAccount = bank.getAccount(0);
        myAccount.deposit(100);

        assertThrows(IllegalArgumentException.class,
                () -> bank.transferToAccountNumber(
                        myAccount, "99999999", 40));

        assertEquals(100, myAccount.getBalance(), 0.01);
    }

    @Test
    public void testTransferToClosedAccountFails() {
        Bank bank = new Bank();
        BankAccount myAccount = bank.getAccount(0);
        BankAccount closedAccount = bank.openAccount();
        String closedNumber = closedAccount.getAccountNumber();

        myAccount.deposit(100);
        bank.closeAccount(1);

        assertThrows(IllegalArgumentException.class,
                () -> bank.transferToAccountNumber(
                        myAccount, closedNumber, 40));

        assertEquals(100, myAccount.getBalance(), 0.01);
    }

    @Test
    public void testTransferToOtherCustomerWithInsufficientFundsFails() {
        Bank bank = new Bank();
        BankAccount myAccount = bank.getAccount(0);
        BankAccount otherAccount = bank.openAccountForOtherCustomer(OTHER_SSN);

        myAccount.deposit(10);

        assertThrows(IllegalArgumentException.class,
                () -> bank.transferToAccountNumber(
                        myAccount,
                        otherAccount.getAccountNumber(),
                        40));

        assertEquals(10, myAccount.getBalance(), 0.01);
        assertEquals(0, otherAccount.getBalance(), 0.01);
    }

    @Test
    public void testTransferToOtherCustomerWithNegativeAmountFails() {
        Bank bank = new Bank();
        BankAccount myAccount = bank.getAccount(0);
        BankAccount otherAccount = bank.openAccountForOtherCustomer(OTHER_SSN);

        myAccount.deposit(100);

        assertThrows(IllegalArgumentException.class,
                () -> bank.transferToAccountNumber(
                        myAccount,
                        otherAccount.getAccountNumber(),
                        -5));
    }

    @Test
    public void testTransferToOwnAccountByNumberFails() {
        Bank bank = new Bank();
        BankAccount myAccount = bank.getAccount(0);
        myAccount.deposit(100);

        assertThrows(IllegalArgumentException.class,
                () -> bank.transferToAccountNumber(
                        myAccount,
                        myAccount.getAccountNumber(),
                        40));
    }

    // Administrator tests.

    @Test
    void correctAdminPasswordAllowsAccess() {
        Bank bank = new Bank();

        assertTrue(bank.loginAdministrator("ab123"));

        bank.getAccount(0).deposit(100);
        bank.collectFee(bank.getAccount(0), 5);

        assertEquals(95,
                bank.getAccount(0).getBalance(), 0.01);
    }

    @Test
    void wrongAdminPasswordDeniesAccess() {
        Bank bank = new Bank();

        assertFalse(bank.loginAdministrator("wrong"));

        assertThrows(IllegalStateException.class,
                () -> bank.collectFee(bank.getAccount(0), 5));
    }

    @Test
    void wrongPasswordClearsPreviousAdminSession() {
        Bank bank = new Bank();

        assertTrue(bank.loginAdministrator("ab123"));
        assertFalse(bank.loginAdministrator("wrong"));

        assertThrows(IllegalStateException.class,
                () -> bank.addInterest(bank.getAccount(0), 5));
    }

    @Test
    void adminFeeUpdatesBalanceAndTransactionHistory() {
        Bank bank = new Bank();
        BankAccount account = bank.getAccount(0);
        account.deposit(100);

        bank.loginAdministrator("ab123");
        bank.collectFee(account, 5);

        assertEquals(95, account.getBalance(), 0.01);
        assertEquals(
                BankAccount.TransactionType.FEE,
                account.getTransactionHistory().get(1).getType());
    }

    @Test
    void adminInterestUpdatesBalanceAndTransactionHistory() {
        Bank bank = new Bank();
        BankAccount account = bank.getAccount(0);
        account.deposit(100);

        bank.loginAdministrator("ab123");
        bank.addInterest(account, 10);

        assertEquals(110, account.getBalance(), 0.01);
        assertEquals(
                BankAccount.TransactionType.INTEREST,
                account.getTransactionHistory().get(1).getType());
    }

    @Test
    void adminActionsRequireLoginAndLogoutEndsSession() {
        Bank bank = new Bank();
        BankAccount account = bank.getAccount(0);
        account.deposit(100);

        assertThrows(IllegalStateException.class,
                () -> bank.collectFee(account, 5));

        assertThrows(IllegalStateException.class,
                () -> bank.addInterest(account, 10));

        bank.loginAdministrator("ab123");
        bank.logoutAdministrator();

        assertThrows(IllegalStateException.class,
                () -> bank.collectFee(account, 5));

        assertEquals(100, account.getBalance(), 0.01);
    }

    @Test
    void adminCannotOperateOnExternalCustomerAccount() {
        Bank bank = new Bank();
        BankAccount other = bank.openAccountForOtherCustomer(OTHER_SSN);

        bank.loginAdministrator("ab123");

        assertThrows(IllegalArgumentException.class,
                () -> bank.collectFee(other, 5));

        assertThrows(IllegalArgumentException.class,
                () -> bank.addInterest(other, 10));
    }

    @Test
    void adminCannotOperateOnNullAccount() {
        Bank bank = new Bank();
        bank.loginAdministrator("ab123");

        assertThrows(IllegalArgumentException.class,
                () -> bank.collectFee(null, 5));
    }

    // Transfers between owned accounts.

    @Test
    void ownAccountTransferIsCoordinatedByBank() {
        Bank bank = new Bank();
        BankAccount source = bank.getAccount(0);
        BankAccount target = bank.openAccount();

        source.deposit(100);

        bank.transferBetweenOwnAccounts(source, target, 40);

        assertEquals(60, source.getBalance(), 0.01);
        assertEquals(40, target.getBalance(), 0.01);
    }

    @Test
    void ownAccountTransferRejectsUnknownDestination() {
        Bank bank = new Bank();
        BankAccount source = bank.getAccount(0);
        BankAccount external = bank.openAccountForOtherCustomer(OTHER_SSN);

        source.deposit(100);

        assertThrows(IllegalArgumentException.class,
                () -> bank.transferBetweenOwnAccounts(
                        source, external, 10));

        assertEquals(100, source.getBalance(), 0.01);
    }

    @Test
    void transferToAccountNumberRejectsUnknownSource() {
        Bank bank = new Bank();
        BankAccount foreignSource = new BankAccount();
        BankAccount recipient = bank.getAccount(0);

        foreignSource.deposit(100);

        assertThrows(IllegalArgumentException.class,
                () -> bank.transferToAccountNumber(
                        foreignSource,
                        recipient.getAccountNumber(),
                        40));

        assertEquals(100, foreignSource.getBalance(), 0.01);
        assertEquals(0, recipient.getBalance(), 0.01);
    }

    // Bank-level freezing tests.

    @Test
    void bankToggleFreezeRejectsTransactionsAndRestoresAccess() {
        Bank bank = new Bank();
        BankAccount account = bank.getAccount(0);
        account.deposit(100);

        assertTrue(bank.toggleAccountFreeze(account));

        assertThrows(IllegalStateException.class,
                () -> account.withdraw(20));

        assertFalse(bank.toggleAccountFreeze(account));

        account.withdraw(20);
        assertEquals(80, account.getBalance(), 0.01);
    }

    @Test
    void bankCannotFreezeAnotherCustomersAccount() {
        Bank bank = new Bank();
        BankAccount external = bank.openAccountForOtherCustomer(OTHER_SSN);

        assertThrows(IllegalArgumentException.class,
                () -> bank.toggleAccountFreeze(external));

        assertFalse(external.isFrozen());
    }

    @Test
    void bankCannotFreezeNullAccount() {
        Bank bank = new Bank();

        assertThrows(IllegalArgumentException.class,
                () -> bank.toggleAccountFreeze(null));
    }

    @Test
    public void frozenAccountDoesNotAffectOtherAccounts() {
        Bank bank = new Bank();
        BankAccount frozen = bank.getAccount(0);
        BankAccount active = bank.openAccount();

        frozen.freeze();
        active.deposit(100);

        assertEquals(100, active.getBalance(), 0.01);
        assertTrue(frozen.isFrozen());
        assertFalse(active.isFrozen());
    }

    @Test
    public void cannotCloseFrozenAccount() {
        Bank bank = new Bank();
        BankAccount frozen = bank.openAccount();
        frozen.freeze();

        assertThrows(IllegalStateException.class,
                () -> bank.closeAccount(1));

        assertEquals(2, bank.getNumberOfAccounts());
    }

    // Bank-level beneficiary tests.

    private static final String BENEFICIARY_SSN = "345-67-8901";
    private static final String SECOND_BENEFICIARY_SSN = "456-78-9012";

    @Test
    void bankAddsBeneficiaryToOwnedAccount() {
        Bank bank = new Bank(TEST_SSN);
        BankAccount account = bank.getAccount(0);

        bank.addBeneficiary(account, BENEFICIARY_SSN);

        assertEquals(List.of(BENEFICIARY_SSN),
                account.getBeneficiarySsns());
    }

    @Test
    void beneficiariesAreTrackedPerAccount() {
        Bank bank = new Bank(TEST_SSN);
        BankAccount first = bank.getAccount(0);
        BankAccount second = bank.openAccount();

        bank.addBeneficiary(first, BENEFICIARY_SSN);

        assertEquals(1, first.getBeneficiarySsns().size());
        assertTrue(second.getBeneficiarySsns().isEmpty());
    }

    @Test
    void sameBeneficiaryCanBeAddedToDifferentAccounts() {
        Bank bank = new Bank(TEST_SSN);
        BankAccount first = bank.getAccount(0);
        BankAccount second = bank.openAccount();

        bank.addBeneficiary(first, BENEFICIARY_SSN);
        bank.addBeneficiary(second, BENEFICIARY_SSN);

        assertEquals(List.of(BENEFICIARY_SSN), first.getBeneficiarySsns());
        assertEquals(List.of(BENEFICIARY_SSN), second.getBeneficiarySsns());
    }

    @Test
    void bankCannotAddBeneficiaryToAnotherCustomersAccount() {
        Bank bank = new Bank(TEST_SSN);
        BankAccount external = bank.openAccountForOtherCustomer(OTHER_SSN);

        assertThrows(IllegalArgumentException.class,
                () -> bank.addBeneficiary(external, BENEFICIARY_SSN));

        assertTrue(external.getBeneficiarySsns().isEmpty());
    }

    @Test
    void bankCannotAddBeneficiaryToNullAccount() {
        Bank bank = new Bank(TEST_SSN);

        assertThrows(IllegalArgumentException.class,
                () -> bank.addBeneficiary(null, BENEFICIARY_SSN));
    }

    @Test
    void bankRejectsInvalidBeneficiarySsn() {
        Bank bank = new Bank(TEST_SSN);
        BankAccount account = bank.getAccount(0);

        assertThrows(IllegalArgumentException.class,
                () -> bank.addBeneficiary(account, "not-an-ssn"));

        assertTrue(account.getBeneficiarySsns().isEmpty());
    }

    @Test
    void bankRejectsBeneficiaryOnFrozenAccount() {
        Bank bank = new Bank(TEST_SSN);
        BankAccount account = bank.getAccount(0);
        bank.toggleAccountFreeze(account);

        assertThrows(IllegalStateException.class,
                () -> bank.addBeneficiary(account, BENEFICIARY_SSN));

        assertTrue(account.getBeneficiarySsns().isEmpty());
    }

    @Test
    void mergeCarriesBeneficiariesToTargetWithoutDuplicates() {
        Bank bank = new Bank(TEST_SSN);
        BankAccount source = bank.getAccount(0);
        BankAccount target = bank.openAccount();
        source.addBeneficiary(BENEFICIARY_SSN);
        source.addBeneficiary(SECOND_BENEFICIARY_SSN);
        target.addBeneficiary(BENEFICIARY_SSN);

        bank.mergeAccounts(
                source.getAccountNumber(), target.getAccountNumber());

        assertEquals(List.of(BENEFICIARY_SSN, SECOND_BENEFICIARY_SSN),
                target.getBeneficiarySsns());
    }
}