# 237 Bank App
## CSE 2307: Programming Tools and Techniques
### Iteration 2 Submission

## 1. Project Overview

The 237 Bank App is a Java command-line application that allows customers to manage bank accounts, perform transactions, and view their banking information. Administrators have access to a separate menu for collecting fees and applying interest payments.

The application uses three main classes:

- `Bank.java`: Manages accounts, transfers, account merging, and administrator authorization.
- `BankAccount.java`: Handles balances, transactions, fees, interest, and account restrictions.
- `MainMenu.java`: Controls the command-line interface and user interaction.

JUnit 5 tests verify the functionality in `Bank` and `BankAccount`.

## 2. Completed User Stories

### Features Carried Forward from Iteration 1

- Deposit and withdraw money.
- Check account balances and view transaction history.
- Transfer money between accounts.
- Open and close bank accounts.
- Collect administrator fees and add interest payments.

### Features Completed or Improved in Iteration 2

**Account Management**
- Assign unique account numbers and associate accounts with customer SSNs.
- Allow customers to select among multiple accounts when performing transactions.
- Merge two accounts owned by the same customer, transferring the source account's balance and removing the source account.
- Prevent invalid account closures and merges involving frozen or overdrawn accounts.

**Transactions and Overdrafts**
- Support transfers between a customer's accounts and transfers to another registered account number.
- Record deposits, withdrawals, transfers, fees, and interest payments in transaction history.
- Apply a $10 overdraft fee for each withdrawal that overdraws an account.
- Record overdraft fees separately from withdrawals.

**Account Freezing**
- Allow customers to freeze and unfreeze accounts.
- Restrict deposits, withdrawals, transfers, fees, interest payments, closures, and merges on frozen accounts.
- Allow customers to view balances and transaction history while an account is frozen.

**Administrator Functions**
- Provide a separate administrator menu for fee collection and interest payments.
- Require successful password authentication before performing administrator operations.
- Correct the administrator authentication issue identified during user testing.
- End administrator authorization when returning to the main menu.

**Code Organization**
- Move banking functionality into `Bank.java` and `BankAccount.java`.
- Keep `MainMenu.java` responsible for user input, menu navigation, and displaying results.
- Consolidate unit tests into `BankTest.java` and `BankAccountTest.java`.

## 3. Proposed User Stories for Iteration 3

Our team is considering the following improvements for the next iteration:

1. **Data Persistence:** Save account information, balances, and transaction history between application sessions.
2. **Customer Authentication:** Introduce a secure login system rather than relying solely on SSN entry.
3. **Administrator Security:** Replace the hardcoded demonstration password with a more secure authentication system.
4. **Account Recovery:** Implement a verified process for reviewing frozen accounts and restoring access.
5. **Monetary Precision:** Replace `double` with `BigDecimal` or integer cents to improve financial calculation accuracy.
6. **External Transfers:** Support transfers to other customer accounts stored across sessions.
7. **Administrator Reporting:** Allow administrators to view account summaries and banking activity.

These stories will be reviewed and assigned through our GitHub Kanban board.

## 4. Known Issues and Limitations

Following the administrator authentication fix, no remaining failures are known in the tested banking workflows.

The application still has several limitations:

- **No persistence:** Account balances and transaction history reset when the application closes.
- **Limited authentication:** Entering an SSN identifies a customer but does not verify ownership.
- **Demonstration administrator password:** The password `ab123` is hardcoded for testing purposes.
- **External transfers:** Transfers to another customer rely on a sample account created at startup.
- **Account security:** Frozen accounts display a placeholder support number, `xxx-xxx-xxxx`. Customers currently have access to the unfreeze option without separate verification.
- **Financial precision:** Monetary calculations use `double`, which introduces potential floating-point rounding errors.
- **Account closure:** The application reports the remaining account balance as a payout but does not simulate a physical cash disbursement.

These limitations are candidates for future improvements.

## 5. Compilation and Execution

### Requirements

- Java Development Kit (JDK) 17 or newer.
- Bash or Git Bash.
- Terminal opened in the project's root directory.

The application was successfully run using Java 22.0.1.

### Recommended Method

Execute the provided script:

```bash
bash runApp.sh
```

The script compiles the Java source files and launches the application.

### Manual Method

Alternatively, compile and run the application using:

```bash
mkdir -p out
javac -d out src/main/*.java
java -cp out main.MainMenu
```

### Application Instructions

Enter a valid demonstration SSN, such as `123-45-6789`, to access the main banking menu.

The menu provides options for deposits, withdrawals, transfers, account management, balance inquiries, transaction history, and administrator functions.

To access administrator functions:

1. Select option `8` from the main menu.
2. Enter the demonstration password `ab123`.
3. Select fee collection or interest payment.
4. Select option `3` to return to the main menu.

## 6. Testing and Validation

The team used JUnit 5 and manual user testing to validate the banking application.

**Automated Testing**
- `BankTest.java`: 56 tests.
- `BankAccountTest.java`: 67 tests.
- Total: 123 tests.

All 123 tests passed after correcting the administrator authentication issue.

**Manual Testing**

The team tested deposits, withdrawals, transfers, account creation, transaction history, account freezing, and administrator operations.

User testing identified an issue where the administrator menu appeared after login, but fee collection and interest payments failed. The issue was resolved by ensuring `MainMenu.java` calls `Bank.loginAdministrator()` and maintains the administrator session until the user exits the administrator menu.

## 7. Addressing Previous Instructor Feedback

Iteration 2 incorporated feedback received after Iteration 1:

- **Separation of responsibilities:** `Bank` manages accounts, `BankAccount` manages transactions, and `MainMenu` controls user interaction.
- **Complete transaction history:** All supported transaction types are recorded rather than deposits alone.
- **Multiple account selection:** Customers select the relevant account for banking operations.
- **Account management testing:** Tests cover opening, closing, retrieving, and merging accounts.
- **Test organization:** Unit tests correspond directly to the classes implementing banking functionality.

## 8. Development Workflow

The team used GitHub feature branches, pull requests, and a Kanban board to coordinate development.

Team members developed features on separate branches and reviewed changes before integration into the `development` branch. The `main` branch serves as the completed-iteration submission branch.

The administrator authentication fix was completed on a separate branch following user testing.

## 9. Project Structure

```text
src/
├── main/
│   ├── Bank.java
│   ├── BankAccount.java
│   └── MainMenu.java
└── test/
    ├── BankTest.java
    └── BankAccountTest.java

test-lib/
    junit-platform-console-standalone-1.13.0-M3.jar

runApp.sh
README.md
README.txt
```
