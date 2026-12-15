
package main;

import java.util.Scanner;

public class MainMenu {
    private static final String SAMPLE_CUSTOMER_SSN = "234-56-7890";
    private static final int EXIT_SELECTION = 15;

    private final Bank bank;
    private final MenuIO ui;
    private final AccountMenuActions accounts;
    private final TransferMenuActions transfers;
    private final AdminMenuActions admin;
    private final HistoryMenuActions history;
    private final AtmMenuActions atms;

    public MainMenu() {
        Scanner scanner = new Scanner(System.in);
        this.bank = new Bank(MenuIO.readSsn(scanner));
        ui = new MenuIO(bank, scanner);
        accounts = new AccountMenuActions(bank, ui);
        transfers = new TransferMenuActions(bank, ui);
        admin = new AdminMenuActions(bank, ui);
        history = new HistoryMenuActions(bank, ui);
        atms = new AtmMenuActions(ui);
        BankAccount sample = bank.openAccountForOtherCustomer(SAMPLE_CUSTOMER_SSN);
        System.out.printf(
                "(Sample customer account for testing transfers: #%s)%n",
                sample.getAccountNumber());
    }

    public void displayOptions() {
        System.out.println("\nWelcome to the 237 Bank App!");
        for (BankAccount account : bank.getAccounts()) {
            if (account.isLowBalance()) {
                System.out.printf(
                        "ALERT: Account #%s balance is below $1,000.00!%n",
                        account.getAccountNumber());
            }
        }
        history.displayRecentTransactions();
        System.out.println("1. Make a deposit");
        System.out.println("2. View transaction history");
        System.out.println("3. Transfer to another account");
        System.out.println("4. Check account balance");
        System.out.println("5. Make a withdrawal");
        System.out.println("6. Open a new account");
        System.out.println("7. Close an account");
        System.out.println("8. Admin");
        System.out.println("9. Merge accounts");
        System.out.println("10. Freeze or unfreeze an account");
        System.out.println("11. Credit Score");
        System.out.println("12. Export transaction history to CSV");
        System.out.println("13. Add beneficiary");
        System.out.println("14. Find closest ATM");
        System.out.println("15. Exit the app");
    }

    public int getUserSelection(int maximum) {
        return ui.readSelection(
                maximum, "Please make a selection: ");
    }

    public void processInput(int selection) {
        switch (selection) {
            case 1 -> accounts.performDeposit();
            case 2 -> history.viewTransactionHistory();
            case 3 -> transfers.performTransfer();
            case 4 -> accounts.displayBalance();
            case 5 -> accounts.performWithdraw();
            case 6 -> accounts.openNewAccount();
            case 7 -> accounts.closeExistingAccount();
            case 8 -> admin.performAdminLogin();
            case 9 -> accounts.mergeTwoAccounts();
            case 10 -> accounts.performFreezeAccount();
            case 11 -> accounts.creditScore();
            case 12 -> accounts.exportTransactionHistory();
            case 13 -> accounts.addBeneficiary();
            case 14 -> atms.findClosestAtm();
            case 15 -> System.out.println(
                    "Thank you for using the 237 Bank App!");
            default -> System.out.println("Invalid selection.");
        }
    }

    public void run() {
        int selection;
        do {
            displayOptions();
            selection = getUserSelection(EXIT_SELECTION);
            processInput(selection);
        } while (selection != EXIT_SELECTION);
    }

    public static void main(String[] args) {
        new MainMenu().run();
    }
}
