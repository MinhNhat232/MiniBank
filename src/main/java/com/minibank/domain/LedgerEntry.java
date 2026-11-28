package com.minibank.domain;

import java.util.Objects;

/**
 * One immutable debit or credit line on one account. The ledger is
 * append-only: entries are never updated or deleted; mistakes are corrected
 * with a reversing transaction.
 */
public record LedgerEntry(AccountNumber account, EntryType type, Money amount) {

    public LedgerEntry {
        Objects.requireNonNull(account, "account must not be null");
        Objects.requireNonNull(type, "type must not be null");
        Objects.requireNonNull(amount, "amount must not be null");
        if (!amount.isPositive()) {
            throw new IllegalArgumentException("Ledger entry amount must be positive, got " + amount);
        }
    }

    public static LedgerEntry debit(AccountNumber account, Money amount) {
        return new LedgerEntry(account, EntryType.DEBIT, amount);
    }

    public static LedgerEntry credit(AccountNumber account, Money amount) {
        return new LedgerEntry(account, EntryType.CREDIT, amount);
    }
}
