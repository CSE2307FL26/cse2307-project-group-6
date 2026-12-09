
package main;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.Locale;
import java.util.Objects;

public final class TransactionCSVExporter {
    private TransactionCSVExporter() {}

    public static void export(BankAccount account, Path filePath)
            throws IOException {
        Objects.requireNonNull(account, "Account is required.");
        Objects.requireNonNull(filePath, "CSV file path is required.");

        try (BufferedWriter writer = Files.newBufferedWriter(
                filePath, StandardCharsets.UTF_8,
                StandardOpenOption.CREATE_NEW,
                StandardOpenOption.WRITE)) {
            writer.write("Type,Amount,BalanceAfter");
            writer.newLine();

            for (BankAccount.Transaction transaction
                    : account.getTransactionHistory()) {
                writeTransaction(writer, transaction);
            }
        }
    }

    private static void writeTransaction(
            BufferedWriter writer,
            BankAccount.Transaction transaction) throws IOException {
        writer.write(String.format(Locale.US, "%s,%.2f,%.2f",
            transaction.getType().getLabel(),
            transaction.getSignedAmount(),
            transaction.getBalanceAfter()));
        writer.newLine();
    }
}
