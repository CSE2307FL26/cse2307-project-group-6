package test;

import main.BankAccount;
import main.TransactionCSVExporter;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

public class TransactionCSVExporterTest {

    @TempDir
    Path tempDir;

    @Test
    void exportsTransactionsInOrderWithSignedAmounts()
            throws IOException {
        BankAccount account = new BankAccount();
        account.deposit(100);
        account.withdraw(25);
        account.collectFee(5);
        account.addInterest(10);

        Path output = tempDir.resolve("history.csv");
        TransactionCSVExporter.export(account, output);

        List<String> lines =
            Files.readAllLines(output, StandardCharsets.UTF_8);

        assertEquals(List.of(
            "Type,Amount,BalanceAfter",
            "Deposit,100.00,100.00",
            "Withdrawal,-25.00,75.00",
            "Fee,-5.00,70.00",
            "Interest,7.00,77.00"
        ), lines);
    }

    @Test
    void exportsEmptyAccountAsHeaderOnly() throws IOException {
        BankAccount account = new BankAccount();
        Path output = tempDir.resolve("empty.csv");

        TransactionCSVExporter.export(account, output);

        assertEquals(
            List.of("Type,Amount,BalanceAfter"),
            Files.readAllLines(output, StandardCharsets.UTF_8)
        );
    }

    @Test
    void exportDoesNotOverwriteAnExistingFile()
            throws IOException {
        BankAccount account = new BankAccount();
        Path output = tempDir.resolve("history.csv");

        Files.writeString(
            output, "existing data", StandardCharsets.UTF_8
        );

        assertThrows(IOException.class,
            () -> TransactionCSVExporter.export(account, output));

        assertEquals(
            "existing data",
            Files.readString(output, StandardCharsets.UTF_8)
        );
    }

    @Test
    void frozenAccountHistoryCanStillBeExported()
            throws IOException {
        BankAccount account = new BankAccount();
        account.deposit(42);
        account.freeze();

        Path output = tempDir.resolve("frozen.csv");
        TransactionCSVExporter.export(account, output);

        assertTrue(
            Files.readString(output, StandardCharsets.UTF_8)
                .contains("Deposit,42.00,42.00")
        );
    }
}
