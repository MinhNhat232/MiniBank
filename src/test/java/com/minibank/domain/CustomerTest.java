package com.minibank.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class CustomerTest {

    @Test
    void stripsSurroundingWhitespaceFromName() {
        Customer customer = new Customer(UUID.randomUUID(), "  Nguyen Van A  ");

        assertEquals("Nguyen Van A", customer.fullName());
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "   ", "\t"})
    void rejectsBlankName(String name) {
        assertThrows(IllegalArgumentException.class, () -> new Customer(UUID.randomUUID(), name));
    }

    @Test
    void rejectsNullArguments() {
        assertThrows(NullPointerException.class, () -> new Customer(null, "Nguyen Van A"));
        assertThrows(NullPointerException.class, () -> new Customer(UUID.randomUUID(), null));
    }
}
