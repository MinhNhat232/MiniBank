package com.minibank.domain;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Currency;
import java.util.Objects;

/**
 * Immutable monetary amount in a single currency.
 *
 * <p>The amount is always normalized to the currency's ISO 4217 minor units
 * (VND: 0 decimals, USD: 2 decimals). Amounts that would require rounding are
 * rejected: rounding must happen explicitly at calculation points (fees,
 * interest) with a documented {@link RoundingMode}, never silently here.
 * Because the scale is normalized, {@link #equals(Object)} compares values
 * correctly (unlike raw {@code BigDecimal.equals}, which also compares scale).
 */
public record Money(BigDecimal amount, Currency currency) {

    public Money {
        Objects.requireNonNull(amount, "amount must not be null");
        Objects.requireNonNull(currency, "currency must not be null");

        int scale = currency.getDefaultFractionDigits();
        if (scale < 0) {
            throw new IllegalArgumentException("Unsupported currency: " + currency);
        }
        try {
            amount = amount.setScale(scale, RoundingMode.UNNECESSARY);
        } catch (ArithmeticException e) {
            throw new IllegalArgumentException(
                    "%s allows at most %d decimal places, got %s"
                            .formatted(currency.getCurrencyCode(), scale, amount.toPlainString()), e);
        }
    }

    /**
     * Creates money from a decimal string. There is intentionally no overload
     * taking {@code double}: binary floating point cannot represent most
     * decimal amounts exactly.
     */
    public static Money of(String amount, String currencyCode) {
        return new Money(new BigDecimal(amount), Currency.getInstance(currencyCode));
    }

    public static Money zero(Currency currency) {
        return new Money(BigDecimal.ZERO, currency);
    }

    public Money plus(Money other) {
        requireSameCurrency(other);
        return new Money(amount.add(other.amount), currency);
    }

    public Money minus(Money other) {
        requireSameCurrency(other);
        return new Money(amount.subtract(other.amount), currency);
    }

    public boolean isPositive() {
        return amount.signum() > 0;
    }

    public boolean isNegative() {
        return amount.signum() < 0;
    }

    public boolean isZero() {
        return amount.signum() == 0;
    }

    private void requireSameCurrency(Money other) {
        Objects.requireNonNull(other, "other must not be null");
        if (!currency.equals(other.currency)) {
            throw new IllegalArgumentException(
                    "Currency mismatch: %s vs %s".formatted(currency, other.currency));
        }
    }

    @Override
    public String toString() {
        return amount.toPlainString() + " " + currency.getCurrencyCode();
    }
}
