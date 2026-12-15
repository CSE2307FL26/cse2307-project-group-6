# 237 Bank App
## CSE 2307: Programming Tools and Techniques
### Iteration 3 Submission

## 1. Project Overview

The 237 Bank App is a Java command-line application that allows customers to manage bank accounts, perform transactions, and view their banking information. Administrators have access to a separate menu for collecting fees and applying interest payments.

The application uses three main classes:

- `Bank.java`: Manages accounts, transfers, account merging, and administrator authorization.
- `BankAccount.java`: Handles balances, transactions, fees, interest, and account restrictions.
- `MainMenu.java`: Controls the command-line interface and user interaction.

In Iteration 3, supporting classes were added for menu actions, account management, validation, and new features.

JUnit 5 tests verify the functionality in `Bank` and `BankAccount`. Additional test classes cover the supporting classes added in Iteration 3.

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

### Features Completed or Improved in Iteration 3

**Account Management**
- Allow customers to choose a checking or savings account when opening an account.
- Allow customers to add beneficiaries to an account by SSN.
- Display an alert for each account with a balance below $1,000.
- Display a demonstration credit score based on combined account balances.

**Transactions**
- Require customers to confirm or cancel deposits, withdrawals, and transfers.
- Warn customers before a withdrawal that would overdraw an account.
- Display up to five recent transactions per account on the main menu.
- Filter transaction history by date, amount, or transaction type.
- Export transaction history to a CSV file.

**ATM Finder**
- Find the closest sample ATM to a selected area.

**Code Organization**
- Split menu actions out of `MainMenu.java` into separate classes.
- Move account management, validation, SSN formatting, and administrator access into their own classes.
- Add test classes for the new features and extracted classes.

## 3. Proposed User Stories for Future Iterations

Our team is considering the following improvements for future iterations:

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
- **Account types:** Checking and savings accounts currently follow the same rules.
- **Beneficiaries:** Beneficiaries can be added but not viewed or removed from the menu.
- **ATM locations:** The ATM finder uses sample locations and a fixed list of areas.
- **CSV export:** Exported files do not include transaction dates.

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

The menu provides options for deposits, withdrawals, transfers, account management, balance inquiries, transaction history, and administrator functions. Iteration 3 added options for credit score, CSV export, beneficiaries, and the ATM finder. Select option `15` to exit.

To access administrator functions:

1. Select option `8` from the main menu.
2. Enter the demonstration password `ab123`.
3. Select fee collection or interest payment.
4. Select option `3` to return to the main menu.

## 6. Testing and Validation

The team used JUnit 5 and manual user testing to validate the banking application.

**Automated Testing**
- `BankTest.java`: 64 tests.
- `BankAccountTest.java`: 83 tests.
- `AccountDirectoryTest.java`: 18 tests.
- `TransactionFilterTest.java`: 12 tests.
- `AccountValidationTest.java`: 11 tests.
- `AccountTypeTest.java`: 10 tests.
- `SsnFormatterTest.java`: 9 tests.
- `AtmLocatorTest.java`: 8 tests.
- `AdministratorAccessTest.java`: 7 tests.
- `CreditScoreTest.java`: 7 tests.
- `TransactionReviewTest.java`: 5 tests.
- `TransactionCSVExporterTest.java`: 4 tests.
- Total: 238 tests.

All 123 Iteration 2 tests passed after correcting the administrator authentication issue. All 238 tests pass in Iteration 3.

**Manual Testing**

During Iteration 2, the team tested deposits, withdrawals, transfers, account creation, transaction history, account freezing, and administrator operations.

User testing identified an issue where the administrator menu appeared after login, but fee collection and interest payments failed. The issue was resolved by ensuring `MainMenu.java` calls `Bank.loginAdministrator()` and maintains the administrator session until the user exits the administrator menu.

## 7. Addressing Previous Instructor Feedback

Iteration 2 incorporated feedback received after Iteration 1:

- **Separation of responsibilities:** `Bank` manages accounts, `BankAccount` manages transactions, and `MainMenu` controls user interaction.
- **Complete transaction history:** All supported transaction types are recorded rather than deposits alone.
- **Multiple account selection:** Customers select the relevant account for banking operations.
- **Account management testing:** Tests cover opening, closing, retrieving, and merging accounts.
- **Test organization:** Unit tests correspond directly to the classes implementing banking functionality.

Iteration 3 incorporated feedback received after Iteration 2:

- **Class size:** Large classes were split by responsibility. No class now has more than 20 methods, excluding constructors.
- **Method size:** Long methods were shortened, including `mergeAccounts()`, `closeAccount()`, `addInterest()`, `normalizeSsn()`, and `withdraw()`.
- **Task definition:** Iteration 3 features describe what users can do. Error handling is treated as part of each feature.
- **Pull requests:** New features such as CSV export, beneficiaries, transaction filters, and the ATM finder were each merged through their own pull request.

## 8. Development Workflow

The team used GitHub feature branches, pull requests, and a Kanban board to coordinate development.

Team members developed features on separate branches and reviewed changes before integration into the `development` branch. The `main` branch serves as the completed-iteration submission branch.

In Iteration 2, the administrator authentication fix was completed on a separate branch following user testing.

## 9. Project Structure

```text
src/
├── main/
│   ├── AccountDirectory.java
│   ├── AccountMenuActions.java
│   ├── AccountNumbers.java
│   ├── AccountType.java
│   ├── AccountValidation.java
│   ├── AdminMenuActions.java
│   ├── AdministratorAccess.java
│   ├── Atm.java
│   ├── AtmLocator.java
│   ├── AtmMenuActions.java
│   ├── Bank.java
│   ├── BankAccount.java
│   ├── CreditScore.java
│   ├── HistoryMenuActions.java
│   ├── MainMenu.java
│   ├── MenuIO.java
│   ├── SsnFormatter.java
│   ├── TransactionCSVExporter.java
│   ├── TransactionFilter.java
│   ├── TransactionReview.java
│   └── TransferMenuActions.java
└── test/
    ├── AccountDirectoryTest.java
    ├── AccountTypeTest.java
    ├── AccountValidationTest.java
    ├── AdministratorAccessTest.java
    ├── AtmLocatorTest.java
    ├── BankAccountTest.java
    ├── BankTest.java
    ├── CreditScoreTest.java
    ├── SsnFormatterTest.java
    ├── TransactionCSVExporterTest.java
    ├── TransactionFilterTest.java
    └── TransactionReviewTest.java

test-lib/
    junit-platform-console-standalone-1.13.0-M3.jar

runApp.sh
README.md
```
