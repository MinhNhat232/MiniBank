package com.minibank.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class LedgerEntryTest {

    private static final AccountNumber ACCOUNT = new AccountNumber("0123456789");

    @Test
    void factoriesSetEntryType() {
        Money amount = Money.of("100000", "VND");

        assertEquals(EntryType.DEBIT, LedgerEntry.debit(ACCOUNT, amount).type());
        assertEquals(EntryType.CREDIT, LedgerEntry.credit(ACCOUNT, amount).type());
    }

    @ParameterizedTest
    @ValueSource(strings = {"0", "-1", "-100000"})
    void rejectsNonPositiveAmount(String amount) {
        assertThrows(IllegalArgumentException.class,
                () -> LedgerEntry.debit(ACCOUNT, Money.of(amount, "VND")));
    }

    @Test
    void rejectsNullArguments() {
        Money amount = Money.of("1", "VND");

        assertThrows(NullPointerException.class, () -> new LedgerEntry(null, EntryType.DEBIT, amount));
        assertThrows(NullPointerException.class, () -> new LedgerEntry(ACCOUNT, null, amount));
        assertThrows(NullPointerException.class, () -> new LedgerEntry(ACCOUNT, EntryType.DEBIT, null));
    }
}
