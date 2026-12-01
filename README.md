237 BANK APP
CSE 2307: Programming Tools and Techniques
ITERATION 2 SUBMISSION

PROJECT OVERVIEW

The 237 Bank App is a Java command-line banking application developed to simulate basic banking operations. Customers interact with a menu to manage accounts, perform transactions, and review account information. Administrators have a separate password-protected menu for collecting fees and applying interest payments.

The application separates account management, individual account operations, and user interaction into Bank.java, BankAccount.java, and MainMenu.java. JUnit 5 tests verify the banking functionality.

==================================================
1. COMPLETED USER STORIES
==================================================

FEATURES COMPLETED IN ITERATION 1 AND CARRIED FORWARD

The following user stories were implemented in the previous iteration and remain functional:

1. Customers can deposit funds into their bank accounts.
2. Customers can withdraw money and check their account balances.
3. Customers can view recorded transactions.
4. Customers can transfer funds between bank accounts.
5. Customers can open and close bank accounts.
6. Administrators can collect fees and apply interest payments.

These features were integrated into a unified command-line application.

FEATURES COMPLETED OR IMPROVED IN ITERATION 2

Account Management
- Each customer account has a unique account number and an associated SSN.
- Customers with multiple accounts can select which account to use for deposits, withdrawals, transfers, balance inquiries, and transaction history.
- Customers can open additional accounts and close eligible accounts.
- Customers cannot close their only remaining account, a frozen account, or an account with an unresolved overdraft.
- Customers can merge two accounts they own. The source account's positive balance transfers to the destination account, and the source account is removed.
- Account merging rejects invalid requests, including attempts to merge the same account, frozen accounts, and overdrawn source accounts.

Transfers and Transaction History
- Customers can transfer money between their own accounts.
- Customers can transfer money to another registered account using the recipient's account number.
- The application validates transfer amounts, available funds, destination accounts, and frozen-account restrictions.
- Transaction history now records deposits, withdrawals, incoming and outgoing transfers, fees, and interest payments.
- Each transaction records its type, amount, and resulting account balance.

Overdraft Handling
- Customers can withdraw more than their available balance.
- Each withdrawal that overdraws an account incurs a $10 overdraft fee.
- The withdrawal and overdraft fee appear as separate transaction history entries.
- Deposits can reduce or resolve negative balances.

Account Freezing
- Customers can freeze or unfreeze accounts through the menu.
- Frozen accounts reject deposits, withdrawals, transfers, fee collection, and interest payments.
- Frozen accounts cannot be closed or merged.
- Customers can still view balances and transaction history while an account is frozen.
- Unfreezing restores normal account operations.

Administrator Functions
- Administrators access a separate menu using the demonstration password abc123.
- Successful authentication enables fee collection and interest payments.
- Fee collection deducts the specified amount from an eligible account.
- Interest payments calculate a percentage of the account's current balance.
- Both operations update the account balance and transaction history.
- Administrator authorization ends when the user returns to the main menu.
- User testing identified an authentication mismatch. The password and session handling were corrected so administrator operations work after successful login.

Software Design and Testing
- Banking functionality was organized into Bank.java and BankAccount.java.
- MainMenu.java handles input, menu navigation, and output rather than implementing banking rules.
- Unit tests were consolidated into BankTest.java and BankAccountTest.java to correspond with the two classes implementing the banking functionality.
- The revised tests cover valid operations, invalid inputs, transaction history, account ownership, administrator access, merging, overdrafts, and frozen accounts.

==================================================
2. PROPOSED USER STORIES FOR ITERATION 3
==================================================

The following stories are proposed for the next iteration and remain subject to team planning:

1. Account Persistence
   Save customer accounts, balances, and transaction history so customers can retrieve their information after restarting the application.

2. Customer Authentication
   Implement a login system that verifies customer identity rather than relying solely on SSN entry.

3. Improved Administrator Authentication
   Replace the hardcoded demonstration password with a more secure administrator authentication process.

4. Frozen Account Recovery
   Implement a verified customer-support or administrator process for reviewing and unfreezing restricted accounts.

5. Improved Monetary Precision
   Replace double-based financial calculations with BigDecimal or integer-cent values to reduce floating-point rounding errors.

6. Persistent External Transfers
   Allow customers to transfer money to accounts belonging to other customers across separate application sessions.

7. Administrator Account Summaries
   Allow authorized administrators to review summaries of customer accounts and relevant banking activity.

The team will review these proposed stories and assign tasks through the GitHub Kanban board before implementation.

==================================================
3. KNOWN ISSUES AND LIMITATIONS
==================================================

The implemented command-line banking features have been tested, and no outstanding failures are currently known from the reviewed workflows following the administrator authentication fix.

The application still has the following limitations:

1. No Data Persistence
   All account information is stored in memory. Balances, accounts, and transaction history reset when the application closes.

2. Limited Customer Authentication
   Customers enter an SSN to begin a session, but the application does not verify account ownership.

3. Demonstration Administrator Password
   The password abc123 is stored in source code for testing purposes. This is not a secure production authentication mechanism.

4. Limited External Customer Transfers
   The application creates a sample account for another customer at startup. Transfers to external customers depend on registered in-memory accounts.

5. Simulated Account Security Review
   The account-freezing feature displays a security review message and placeholder support phone number, xxx-xxx-xxxx. Customers currently have access to the unfreeze option without a separate verification process.

6. Floating-Point Monetary Calculations
   Account balances and transaction amounts use double. Future iterations should use an exact monetary representation.

7. Account Closure
   Closing an account returns its remaining balance as a payout value. The application does not simulate a real cash-disbursement or settlement process.

These limitations do not prevent the supported banking workflows from running, but they remain opportunities for future development.

==================================================
4. COMPILATION AND EXECUTION INSTRUCTIONS
==================================================

REQUIREMENTS

- Java Development Kit (JDK) 17 or newer.
- Bash, Git Bash, or a compatible shell.
- A terminal opened in the project's root directory.

The application was run successfully using Java 22.0.1.

RECOMMENDED METHOD

From the repository root, execute:

    bash runApp.sh

The runApp.sh script compiles the Java files in src/main and launches the command-line banking application.

On Windows, open a Bash terminal or use Git Bash. Save the shell script using LF line endings.

MANUAL COMPILATION AND EXECUTION

Alternatively, execute the following commands from the repository root:

    mkdir -p out
    javac -d out src/main/*.java
    java -cp out main.MainMenu

APPLICATION USAGE

When the application launches, enter a valid demonstration SSN, such as:

    123-45-6789

The main menu provides the following options:

    1. Make a deposit
    2. View transaction history
    3. Transfer to another account
    4. Check account balance
    5. Make a withdrawal
    6. Open a new account
    7. Close an account
    8. Admin
    9. Merge accounts
    10. Freeze or unfreeze an account
    11. Exit the app

To access administrator operations, select option 8 and enter the demonstration password:

    abc123

The administrator submenu provides:

    1. Collect a fee
    2. Add interest payment
    3. Back to main menu

==================================================
5. PROJECT STRUCTURE
==================================================

src/main/
    Bank.java
    BankAccount.java
    MainMenu.java

src/test/
    BankTest.java
    BankAccountTest.java

test-lib/
    junit-platform-console-standalone-1.13.0-M3.jar

runApp.sh
README.md
README.txt

CLASS RESPONSIBILITIES

Bank.java
- Manages customer accounts and account ownership.
- Opens, closes, and merges accounts.
- Coordinates transfers between accounts.
- Maintains the account-number registry.
- Handles administrator authentication and authorization.
- Coordinates account freezing and unfreezing.

BankAccount.java
- Manages individual account balances.
- Implements deposits, withdrawals, and transfers.
- Calculates interest and applies fees.
- Tracks transaction history and transaction types.
- Enforces frozen-account restrictions and validates amounts.

MainMenu.java
- Displays the main and administrator menus.
- Collects and validates user input.
- Allows customers to select accounts.
- Calls the appropriate Bank and BankAccount methods.
- Displays operation results and error messages.

BankTest.java
- Tests account management, transfers, merging, ownership restrictions, administrator authentication, and bank-level account freezing.

BankAccountTest.java
- Tests deposits, withdrawals, overdrafts, fees, interest, transaction history, input validation, transfers, and frozen-account behavior.

==================================================
6. TESTING AND VALIDATION
==================================================

The team used JUnit 5 and manual user testing to validate the application's functionality.

The consolidated test suite includes:

- 56 tests in BankTest.java.
- 67 tests in BankAccountTest.java.
- 123 tests total.

The reviewed version passed all 123 tests after correcting the administrator password mismatch.

Manual testing also covered:

- Depositing and withdrawing funds.
- Viewing balances and transaction histories.
- Opening additional accounts.
- Transferring money between accounts.
- Handling invalid transfer requests.
- Freezing accounts and rejecting restricted transactions.
- Unfreezing accounts and restoring account access.
- Logging in as an administrator.
- Collecting fees and applying interest payments.

The administrator login issue identified during user testing was addressed by ensuring MainMenu.java calls the authentication method in Bank.java and maintains the authorized session while the administrator submenu is active.

==================================================
7. ADDRESSING PREVIOUS INSTRUCTOR FEEDBACK
==================================================

The Iteration 2 implementation addresses feedback received after the previous iteration:

1. Separation of Responsibilities
   Bank.java manages accounts and coordinates banking operations. BankAccount.java manages individual account behavior. MainMenu.java serves as the controlling interface.

2. Complete Transaction History
   Transaction history now includes withdrawals, transfers, fees, and interest payments rather than recording deposits alone.

3. Multiple Account Selection
   Customers can select among their accounts when performing supported banking operations.

4. Account Management Testing
   Unit tests verify account creation, closure, retrieval, merging, invalid operations, and account restrictions.

5. Test Organization
   Tests correspond to the classes responsible for business logic, using BankTest.java and BankAccountTest.java rather than testing MainMenu.java directly.

==================================================
8. TEAM DEVELOPMENT WORKFLOW
==================================================

The team used GitHub branches, pull requests, and a Kanban board to coordinate implementation.

- Team members developed assigned features on separate branches.
- Changes were reviewed through pull requests before integration.
- The development branch served as the integration branch for completed work.
- The main branch served as the completed-iteration submission branch.
- The team used automated tests and manual application testing to identify and fix issues before submission.

The administrator authentication fix was implemented and tested on a separate branch.

==================================================
9. FUTURE IMPROVEMENTS
==================================================

Future development will focus on persistent storage, secure authentication, more accurate monetary calculations, improved account security, and additional administrative capabilities.

The current implementation provides a functional command-line foundation for these improvements.
