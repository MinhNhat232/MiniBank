package com.minibank.domain;

/**
 * CUSTOMER accounts belong to a customer. INTERNAL accounts belong to the bank
 * itself (cash vault, fee income, interest expense...) and provide the
 * offsetting side of double-entry postings.
 */
public enum AccountType {
    CUSTOMER,
    INTERNAL
}
