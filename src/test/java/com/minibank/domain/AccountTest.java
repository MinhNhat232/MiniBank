package com.minibank.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Currency;
import java.util.HashSet;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class AccountTest {

    private static final Currency VND = Currency.getInstance("VND");
    private static final AccountNumber NUMBER = new AccountNumber("0123456789");

    private Account newCustomerAccount() {
        return Account.openCustomerAccount(NUMBER, UUID.randomUUID(), VND);
    }

    @Test
    void newAccountIsActive() {
        assertEquals(AccountStatus.ACTIVE, newCustomerAccount().status());
    }

    @Test
    void customerAccountHasOwner() {
        UUID owner = UUID.randomUUID();
        Account account = Account.openCustomerAccount(NUMBER, owner, VND);

        assertEquals(AccountType.CUSTOMER, account.type());
        assertEquals(Optional.of(owner), account.ownerId());
    }

    @Test
    void customerAccountRequiresOwner() {
        assertThrows(NullPointerException.class, () -> Account.openCustomerAccount(NUMBER, null, VND));
    }

    @Test
    void internalAccountHasNoOwner() {
        Account account = Account.openInternalAccount(NUMBER, VND);

        assertEquals(AccountType.INTERNAL, account.type());
        assertTrue(account.ownerId().isEmpty());
    }

    @Test
    void freezeAndUnfreeze() {
        Account account = newCustomerAccount();

        account.freeze();
        assertEquals(AccountStatus.FROZEN, account.status());

        account.unfreeze();
        assertEquals(AccountStatus.ACTIVE, account.status());
    }

    @Test
    void closedAccountCannotBeReopened() {
        Account account = newCustomerAccount();
        account.close();

        assertThrows(IllegalStateException.class, account::unfreeze);
        assertThrows(IllegalStateException.class, account::freeze);
        assertThrows(IllegalStateException.class, account::close);
        assertEquals(AccountStatus.CLOSED, account.status());
    }

    @Test
    void frozenAccountCannotBeClosedDirectly() {
        Account account = newCustomerAccount();
        account.freeze();

        assertThrows(IllegalStateException.class, account::close);
        assertEquals(AccountStatus.FROZEN, account.status());
    }

    @Test
    void equalityIsByAccountNumberOnly() {
        Account a = Account.openCustomerAccount(NUMBER, UUID.randomUUID(), VND);
        Account b = Account.openCustomerAccount(NUMBER, UUID.randomUUID(), VND);
        Account c = Account.openCustomerAccount(new AccountNumber("9999999999"), UUID.randomUUID(), VND);

        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());
        assertNotEquals(a, c);
    }

    @Test
    void hashCodeStaysStableWhenStatusChanges() {
        Account account = newCustomerAccount();
        Set<Account> accounts = new HashSet<>();
        accounts.add(account);

        account.freeze();

        assertTrue(accounts.contains(account));
    }
}
