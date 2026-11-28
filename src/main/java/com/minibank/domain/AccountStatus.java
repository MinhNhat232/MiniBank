package com.minibank.domain;

import java.util.Objects;

/**
 * Account lifecycle.
 *
 * <pre>
 * ACTIVE --freeze--> FROZEN --unfreeze--> ACTIVE
 * ACTIVE --close---> CLOSED   (terminal)
 * </pre>
 *
 * A frozen account cannot be closed directly: a freeze is usually a legal or
 * risk hold that must be released first.
 */
public enum AccountStatus {
    ACTIVE,
    FROZEN,
    CLOSED;

    public boolean canTransitionTo(AccountStatus target) {
        Objects.requireNonNull(target, "target must not be null");
        return switch (this) {
            case ACTIVE -> target == FROZEN || target == CLOSED;
            case FROZEN -> target == ACTIVE;
            case CLOSED -> false;
        };
    }

    /** Whether money may leave the account. */
    public boolean allowsDebit() {
        return this == ACTIVE;
    }

    /** Whether money may enter the account. A frozen account can still receive funds. */
    public boolean allowsCredit() {
        return this != CLOSED;
    }
}
