package com.minibank.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class AccountStatusTest {

    @ParameterizedTest(name = "{0} -> {1} allowed: {2}")
    @CsvSource({
            "ACTIVE, ACTIVE, false",
            "ACTIVE, FROZEN, true",
            "ACTIVE, CLOSED, true",
            "FROZEN, ACTIVE, true",
            "FROZEN, FROZEN, false",
            "FROZEN, CLOSED, false",
            "CLOSED, ACTIVE, false",
            "CLOSED, FROZEN, false",
            "CLOSED, CLOSED, false"
    })
    void transitionRules(AccountStatus from, AccountStatus to, boolean allowed) {
        assertEquals(allowed, from.canTransitionTo(to));
    }

    @Test
    void activeAllowsDebitAndCredit() {
        assertTrue(AccountStatus.ACTIVE.allowsDebit());
        assertTrue(AccountStatus.ACTIVE.allowsCredit());
    }

    @Test
    void frozenBlocksDebitButAllowsCredit() {
        assertFalse(AccountStatus.FROZEN.allowsDebit());
        assertTrue(AccountStatus.FROZEN.allowsCredit());
    }

    @Test
    void closedBlocksEverything() {
        assertFalse(AccountStatus.CLOSED.allowsDebit());
        assertFalse(AccountStatus.CLOSED.allowsCredit());
    }
}
