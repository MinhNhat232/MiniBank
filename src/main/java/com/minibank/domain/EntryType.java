package com.minibank.domain;

/** Side of a ledger entry. Amounts are always positive; the side carries the direction. */
public enum EntryType {
    DEBIT,
    CREDIT
}
