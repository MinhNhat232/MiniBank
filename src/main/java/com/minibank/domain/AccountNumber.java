package com.minibank.domain;

import java.util.Objects;
import java.util.regex.Pattern;

/**
 * Account number: exactly 10 digits.
 *
 * <p>A dedicated type (instead of a raw {@code String}) lets the compiler stop
 * us from passing an arbitrary string where an account number is expected.
 */
public record AccountNumber(String value) {

    private static final Pattern FORMAT = Pattern.compile("\\d{10}");

    public AccountNumber {
        Objects.requireNonNull(value, "value must not be null");
        if (!FORMAT.matcher(value).matches()) {
            throw new IllegalArgumentException("Account number must be exactly 10 digits");
        }
    }

    @Override
    public String toString() {
        return value;
    }
}
