package com.minibank.domain;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class AccountNumberTest {

    @Test
    void acceptsTenDigits() {
        assertDoesNotThrow(() -> new AccountNumber("0123456789"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "123456789", "12345678901", "12345abcde", "12345 6789", " 0123456789"})
    void rejectsInvalidFormat(String value) {
        assertThrows(IllegalArgumentException.class, () -> new AccountNumber(value));
    }

    @Test
    void rejectsNull() {
        assertThrows(NullPointerException.class, () -> new AccountNumber(null));
    }

    @Test
    void equalsByValue() {
        assertEquals(new AccountNumber("0123456789"), new AccountNumber("0123456789"));
    }
}
