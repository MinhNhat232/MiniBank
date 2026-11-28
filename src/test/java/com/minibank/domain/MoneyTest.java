package com.minibank.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.util.Currency;
import org.junit.jupiter.api.Test;

class MoneyTest {

    @Test
    void normalizesScaleSoEqualAmountsAreEqual() {
        assertEquals(Money.of("10000", "USD"), Money.of("10000.00", "USD"));
        assertEquals(Money.of("10000", "VND"), Money.of("10000.0", "VND"));
    }

    @Test
    void rejectsMoreDecimalsThanCurrencyAllows() {
        assertThrows(IllegalArgumentException.class, () -> Money.of("10000.5", "VND"));
        assertThrows(IllegalArgumentException.class, () -> Money.of("1.005", "USD"));
    }

    @Test
    void addsAndSubtractsSameCurrency() {
        Money a = Money.of("100000", "VND");
        Money b = Money.of("30000", "VND");

        assertEquals(Money.of("130000", "VND"), a.plus(b));
        assertEquals(Money.of("70000", "VND"), a.minus(b));
    }

    @Test
    void operationsDoNotMutateOriginal() {
        Money a = Money.of("100000", "VND");
        a.plus(Money.of("1", "VND"));

        assertEquals(Money.of("100000", "VND"), a);
    }

    @Test
    void subtractionMayProduceNegativeAmount() {
        assertTrue(Money.of("100", "VND").minus(Money.of("300", "VND")).isNegative());
    }

    @Test
    void rejectsArithmeticAcrossCurrencies() {
        assertThrows(IllegalArgumentException.class,
                () -> Money.of("1", "VND").plus(Money.of("1", "USD")));
    }

    @Test
    void rejectsCurrencyWithoutMinorUnits() {
        assertThrows(IllegalArgumentException.class,
                () -> new Money(BigDecimal.ONE, Currency.getInstance("XXX")));
    }

    @Test
    void rejectsNullArguments() {
        assertThrows(NullPointerException.class, () -> new Money(null, Currency.getInstance("VND")));
        assertThrows(NullPointerException.class, () -> new Money(BigDecimal.ONE, null));
    }

    @Test
    void zeroHasCurrencyScale() {
        Money zero = Money.zero(Currency.getInstance("USD"));

        assertTrue(zero.isZero());
        assertEquals("0.00 USD", zero.toString());
    }
}
