package main;

final class AccountNumbers {
    private static int nextAccountNumber = 10000001;

    private AccountNumbers() {}

    static synchronized String next() {
        return String.valueOf(nextAccountNumber++);
    }
}
