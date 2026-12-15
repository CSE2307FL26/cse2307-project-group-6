
package main;

import java.util.Scanner;

final class MenuIO {
    private final Bank bank;
    private final Scanner input;

    MenuIO(Bank bank, Scanner input) {
        this.bank = bank;
        this.input = input;
    }

    static String readSsn(Scanner input) {
        while (true) {
            System.out.print("Enter your SSN (123-45-6789): ");
            String ssn = input.nextLine();
            if (BankAccount.isValidSsn(ssn)) {
                return ssn;
            }
            System.out.println("Invalid SSN. Please try again.");
        }
    }

    int readSelection(int maximum, String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                int selection = Integer.parseInt(input.nextLine().trim());
                if (selection >= 1 && selection <= maximum) {
                    return selection;
                }
            } catch (NumberFormatException exception) {
                // Report invalid input below.
            }
            System.out.println("Invalid selection. Please try again.");
        }
    }

    Double readNumber(String prompt) {
        System.out.print(prompt);
        try {
            double number = Double.parseDouble(input.nextLine().trim());
            if (Double.isFinite(number)) {
                return number;
            }
        } catch (NumberFormatException exception) {
            // Report invalid input below.
        }
        System.out.println("Please enter a valid number.");
        return null;
    }

    String readLine(String prompt) {
        System.out.print(prompt);
        return input.nextLine().trim();
    }

    boolean confirmTransaction(String details) {
        System.out.println("\nPlease review your transaction:");
        System.out.println(details);
        System.out.println("1. Confirm");
        System.out.println("2. Cancel");
        if (readSelection(2, "Please make a selection: ") == 1) {
            return true;
        }
        System.out.println("Transaction cancelled.");
        return false;
    }

    BankAccount selectAccount(String prompt) {
        int count = bank.getNumberOfAccounts();
        if (count == 1) {
            return bank.getAccount(0);
        }
        System.out.println(prompt);
        displayAccounts();
        return bank.getAccount(
            readSelection(count, "Select an account number: ") - 1);
    }

    AccountType selectAccountType() {
        System.out.println(
            "Which type of account would you like to open?");
        System.out.println("1. Checking");
        System.out.println("2. Savings");

        int choice = readSelection(2, "Please make a selection: ");

        return choice == 1
            ? AccountType.CHECKING : AccountType.SAVINGS;
    }


    void displayAccounts() {
        for (int index = 0; index < bank.getNumberOfAccounts(); index++) {
            BankAccount account = bank.getAccount(index);
            String status = account.isFrozen() ? "Frozen" : "Active";

            System.out.printf(
                "%d. %s Account #%s  Balance: $%.2f  Status: %s%n",
                index + 1,
                account.getAccountType().getLabel(),
                account.getAccountNumber(),
                account.getBalance(),
                status);
        }
    }


    void printBalance(BankAccount account) {
        System.out.printf("Account #%s balance: $%.2f%n",
            account.getAccountNumber(), account.getBalance());
    }

    void printFailure(String operation, Exception exception) {
        System.out.println(
            operation + " failed: " + exception.getMessage());
    }
}
