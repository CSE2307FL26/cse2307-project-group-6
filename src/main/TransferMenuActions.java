
package main;

final class TransferMenuActions {
    private final Bank bank;
    private final MenuIO ui;

    TransferMenuActions(Bank bank, MenuIO ui) {
        this.bank = bank;
        this.ui = ui;
    }

    void performTransfer() {
        System.out.println("Where would you like to transfer to?");
        System.out.println("1. Another one of your accounts");
        System.out.println("2. Someone else's account");
        int choice = ui.readSelection(2, "Please make a selection: ");
        if (choice == 1) {
            transferBetweenOwnAccounts();
        } else {
            transferToSomeoneElse();
        }
    }

    private void transferBetweenOwnAccounts() {
        if (bank.getNumberOfAccounts() < 2) {
            System.out.println("You need at least two accounts to make a transfer.");
            return;
        }
        BankAccount source = ui.selectAccount("Which account would you like to transfer from?");
        BankAccount target = ui.selectAccount("Which account would you like to transfer to?");
        Double amount = ui.readNumber("How much would you like to transfer: ");
        if (amount == null) return;
        if (!ui.confirmTransaction(TransactionReview.transfer(
            source.getAccountNumber(), target.getAccountNumber(), amount))) {
        return;
        }
        try {
            bank.transferBetweenOwnAccounts(source, target, amount);
            System.out.println("Transfer complete.");
        } catch (IllegalArgumentException | IllegalStateException exception) {
            ui.printFailure("Transfer", exception);
        }
        printTransferBalances(source, target);
    }

    private void transferToSomeoneElse() {
        BankAccount source = ui.selectAccount("Which account would you like to transfer from?");
        String number = ui.readLine("Enter the recipient's account number: ");
        Double amount = ui.readNumber("How much would you like to transfer: ");
        if (amount == null) return;
        if (!ui.confirmTransaction(TransactionReview.transfer(
            source.getAccountNumber(), number, amount))) {
        return;
        }   
        try {
            bank.transferToAccountNumber(source, number, amount);
            System.out.printf("Transfer to account #%s complete.%n", number);
        } catch (IllegalArgumentException | IllegalStateException exception) {
            ui.printFailure("Transfer", exception);
        }
        ui.printBalance(source);
    }

    private void printTransferBalances(BankAccount source, BankAccount target) {
        System.out.printf("From account balance: $%.2f%n", source.getBalance());
        System.out.printf("To account balance: $%.2f%n", target.getBalance());
    }
}
