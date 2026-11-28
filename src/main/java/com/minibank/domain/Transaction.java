package com.minibank.domain;

import java.time.Instant;
import java.util.Currency;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

/**
 * A balanced double-entry posting: at least two entries, one currency, and
 * total debits equal to total credits.
 *
 * <p>All rules are checked in the constructor, so an unbalanced transaction
 * cannot exist ("make illegal states unrepresentable"). The entry list is
 * copied into an unmodifiable list, so callers cannot change it afterwards.
 *
 * <p>{@code createdAt} is passed in rather than read from the system clock,
 * which keeps tests deterministic.
 */
public record Transaction(UUID id, Instant createdAt, String description, List<LedgerEntry> entries) {

    public Transaction {
        Objects.requireNonNull(id, "id must not be null");
        Objects.requireNonNull(createdAt, "createdAt must not be null");
        Objects.requireNonNull(description, "description must not be null");
        Objects.requireNonNull(entries, "entries must not be null");
        if (description.isBlank()) {
            throw new IllegalArgumentException("description must not be blank");
        }

        entries = List.copyOf(entries); // defensive, unmodifiable copy; rejects null elements
        if (entries.size() < 2) {
            throw new IllegalArgumentException("A transaction needs at least 2 entries, got " + entries.size());
        }

        Currency currency = entries.getFirst().amount().currency();
        boolean mixedCurrencies = entries.stream()
                .anyMatch(e -> !e.amount().currency().equals(currency));
        if (mixedCurrencies) {
            throw new IllegalArgumentException("All entries of a transaction must use the same currency");
        }

        Money debits = total(entries, EntryType.DEBIT, currency);
        Money credits = total(entries, EntryType.CREDIT, currency);
        if (!debits.equals(credits)) {
            throw new IllegalArgumentException(
                    "Unbalanced transaction: debits %s, credits %s".formatted(debits, credits));
        }
    }

    private static Money total(List<LedgerEntry> entries, EntryType type, Currency currency) {
        return entries.stream()
                .filter(e -> e.type() == type)
                .map(LedgerEntry::amount)
                .reduce(Money.zero(currency), Money::plus);
    }
}
