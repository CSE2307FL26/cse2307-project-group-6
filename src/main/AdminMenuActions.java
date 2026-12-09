
package main;

final class AdminMenuActions {
    private static final int BACK_SELECTION = 3;
    private final Bank bank;
    private final MenuIO ui;

    AdminMenuActions(Bank bank, MenuIO ui) {
        this.bank = bank;
        this.ui = ui;
    }

    void performAdminLogin() {
        String password = ui.readLine("Enter admin password (ab123): ");
        if (!bank.loginAdministrator(password)) {
            System.out.println("Incorrect password.");
            return;
        }
        System.out.println("Admin access granted.");
        try {
            runAdminMenu();
        } finally {
            bank.logoutAdministrator();
        }
    }

    void displayAdminOptions() {
        System.out.println("\nAdministrator tasks");
        System.out.println("1. Collect a fee");
        System.out.println("2. Add interest payment");
        System.out.println("3. Back to main menu");
    }

    void processAdminInput(int selection) {
        switch (selection) {
            case 1 -> performCollectFee();
            case 2 -> performAddInterest();
            case 3 -> System.out.println("Returning to main menu.");
            default -> System.out.println("Invalid selection.");
        }
    }

    private void runAdminMenu() {
        int selection;
        do {
            displayAdminOptions();
            selection = ui.readSelection(BACK_SELECTION, "Please make a selection: ");
            processAdminInput(selection);
        } while (selection != BACK_SELECTION);
    }

    void performCollectFee() {
        BankAccount account = ui.selectAccount("Which account should the fee be collected from?");
        Double amount = ui.readNumber("Enter fee amount to collect: ");
        if (amount == null) return;
        try {
            bank.collectFee(account, amount);
            ui.printBalance(account);
        } catch (IllegalArgumentException | IllegalStateException exception) {
            ui.printFailure("Fee collection", exception);
        }
    }

    void performAddInterest() {
        BankAccount account = ui.selectAccount("Which account should receive the interest payment?");
        Double rate = ui.readNumber("Enter interest rate (%): ");
        if (rate == null) return;
        try {
            bank.addInterest(account, rate);
            ui.printBalance(account);
        } catch (IllegalArgumentException | IllegalStateException exception) {
            ui.printFailure("Interest payment", exception);
        }
    }
}
