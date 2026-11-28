package com.minibank.domain;

import java.util.Currency;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

/**
 * Account entity: identified by its number, with a lifecycle (status).
 *
 * <p>Only {@code status} is mutable, and only through business methods that
 * enforce {@link AccountStatus#canTransitionTo}. There are no setters.
 * Equality is based on the account number alone, so it stays stable when the
 * status changes.
 *
 * <p>Balance is intentionally not stored here yet (decided in M2).
 * This class is not thread-safe; concurrency is addressed in M6.
 */
public final class Account {

    private final AccountNumber number;
    private final AccountType type;
    private final UUID ownerId; // null for INTERNAL accounts
    private final Currency currency;
    private AccountStatus status;

    private Account(AccountNumber number, AccountType type, UUID ownerId, Currency currency) {
        this.number = Objects.requireNonNull(number, "number must not be null");
        this.type = type;
        this.ownerId = ownerId;
        this.currency = Objects.requireNonNull(currency, "currency must not be null");
        if (currency.getDefaultFractionDigits() < 0) {
            throw new IllegalArgumentException("Unsupported currency: " + currency);
        }
        this.status = AccountStatus.ACTIVE;
    }

    public static Account openCustomerAccount(AccountNumber number, UUID ownerId, Currency currency) {
        Objects.requireNonNull(ownerId, "Customer account must have an owner");
        return new Account(number, AccountType.CUSTOMER, ownerId, currency);
    }

    public static Account openInternalAccount(AccountNumber number, Currency currency) {
        return new Account(number, AccountType.INTERNAL, null, currency);
    }

    public void freeze() {
        transitionTo(AccountStatus.FROZEN);
    }

    public void unfreeze() {
        transitionTo(AccountStatus.ACTIVE);
    }

    public void close() {
        transitionTo(AccountStatus.CLOSED);
    }

    private void transitionTo(AccountStatus target) {
        if (!status.canTransitionTo(target)) {
            throw new IllegalStateException(
                    "Account %s cannot change from %s to %s".formatted(number, status, target));
        }
        status = target;
    }

    public AccountNumber number() {
        return number;
    }

    public AccountType type() {
        return type;
    }

    public Optional<UUID> ownerId() {
        return Optional.ofNullable(ownerId);
    }

    public Currency currency() {
        return currency;
    }

    public AccountStatus status() {
        return status;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        return o instanceof Account other && number.equals(other.number);
    }

    @Override
    public int hashCode() {
        return number.hashCode();
    }

    @Override
    public String toString() {
        return "Account[number=%s, type=%s, currency=%s, status=%s]"
                .formatted(number, type, currency.getCurrencyCode(), status);
    }
}
