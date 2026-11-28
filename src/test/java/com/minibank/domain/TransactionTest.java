package com.minibank.domain;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class TransactionTest {

    private static final Instant NOW = Instant.parse("2026-11-28T03:00:00Z");

    private static final AccountNumber CASH_VAULT = new AccountNumber("9000000001");
    private static final AccountNumber FEE_INCOME = new AccountNumber("9000000002");
    private static final AccountNumber ALICE = new AccountNumber("0000000001");
    private static final AccountNumber BOB = new AccountNumber("0000000002");

    private static Money vnd(String amount) {
        return Money.of(amount, "VND");
    }

    private static Transaction transaction(String description, List<LedgerEntry> entries) {
        return new Transaction(UUID.randomUUID(), NOW, description, entries);
    }

    @Test
    void cashDepositIsBalanced() {
        assertDoesNotThrow(() -> transaction("Cash deposit", List.of(
                LedgerEntry.debit(CASH_VAULT, vnd("100000")),
                LedgerEntry.credit(ALICE, vnd("100000")))));
    }

    @Test
    void transferWithFeeIsBalanced() {
        Transaction tx = transaction("Transfer with fee", List.of(
                LedgerEntry.debit(ALICE, vnd("51000")),
                LedgerEntry.credit(BOB, vnd("50000")),
                LedgerEntry.credit(FEE_INCOME, vnd("1000"))));

        assertEquals(3, tx.entries().size());
    }

    @Test
    void rejectsSingleEntry() {
        assertThrows(IllegalArgumentException.class, () -> transaction("Single", List.of(
                LedgerEntry.credit(ALICE, vnd("100000")))));
    }

    @Test
    void rejectsUnbalancedEntries() {
        assertThrows(IllegalArgumentException.class, () -> transaction("Unbalanced", List.of(
                LedgerEntry.debit(ALICE, vnd("50000")),
                LedgerEntry.credit(BOB, vnd("49999")))));
    }

    @Test
    void rejectsOneSidedEntries() {
        assertThrows(IllegalArgumentException.class, () -> transaction("Credits only", List.of(
                LedgerEntry.credit(ALICE, vnd("100")),
                LedgerEntry.credit(BOB, vnd("100")))));
    }

    @Test
    void rejectsMixedCurrencies() {
        assertThrows(IllegalArgumentException.class, () -> transaction("Mixed", List.of(
                LedgerEntry.debit(ALICE, vnd("100")),
                LedgerEntry.credit(BOB, Money.of("100", "USD")))));
    }

    @Test
    void rejectsBlankDescription() {
        List<LedgerEntry> entries = List.of(
                LedgerEntry.debit(ALICE, vnd("100")),
                LedgerEntry.credit(BOB, vnd("100")));

        assertThrows(IllegalArgumentException.class, () -> transaction("  ", entries));
    }

    @Test
    void rejectsNullEntryElement() {
        List<LedgerEntry> entries = new ArrayList<>();
        entries.add(LedgerEntry.debit(ALICE, vnd("100")));
        entries.add(null);

        assertThrows(NullPointerException.class, () -> transaction("Null entry", entries));
    }

    @Test
    void entriesAreDefensivelyCopied() {
        List<LedgerEntry> source = new ArrayList<>(List.of(
                LedgerEntry.debit(ALICE, vnd("100")),
                LedgerEntry.credit(BOB, vnd("100"))));
        Transaction tx = transaction("Copy", source);

        source.add(LedgerEntry.credit(BOB, vnd("999")));

        assertEquals(2, tx.entries().size());
    }

    @Test
    void entriesCannotBeModifiedThroughAccessor() {
        Transaction tx = transaction("Read only", List.of(
                LedgerEntry.debit(ALICE, vnd("100")),
                LedgerEntry.credit(BOB, vnd("100"))));

        assertThrows(UnsupportedOperationException.class,
                () -> tx.entries().add(LedgerEntry.credit(BOB, vnd("1"))));
    }
}
