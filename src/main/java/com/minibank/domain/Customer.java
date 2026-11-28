package com.minibank.domain;

import java.util.Objects;
import java.util.UUID;

/**
 * Account holder. Kept deliberately minimal: this learning project stores no
 * real personal data.
 */
public record Customer(UUID id, String fullName) {

    public Customer {
        Objects.requireNonNull(id, "id must not be null");
        Objects.requireNonNull(fullName, "fullName must not be null");
        fullName = fullName.strip();
        if (fullName.isEmpty()) {
            throw new IllegalArgumentException("fullName must not be blank");
        }
    }
}
