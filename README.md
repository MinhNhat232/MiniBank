# MiniBank Core

A wallet and money-transfer engine built on a **double-entry ledger**, written in **plain Java 21** (no frameworks).

This is a learning project: it practises the Java Core skills that show up in banking and fintech backends:
exact money arithmetic, immutable ledgers, state machines, concurrency, and JDBC transactions.
It is not a real banking system and holds no real customer data.

## Current status

**Milestone M1 — Project setup & domain modeling** (done, under review)

The domain model (`com.minibank.domain`):

| Type | Purpose |
|---|---|
| `Money` | Immutable amount + currency, scale normalized to ISO 4217 minor units, no silent rounding |
| `AccountNumber` | 10-digit account number value object |
| `Customer` | Account holder (minimal, fake data only) |
| `Account` | Entity with lifecycle `ACTIVE` / `FROZEN` / `CLOSED`, customer or internal |
| `AccountStatus` | Status transition rules and debit/credit permissions |
| `LedgerEntry` | One positive debit or credit line on one account |
| `Transaction` | Balanced posting: ≥ 2 entries, one currency, total debits = total credits |

There is no service layer, persistence, or transfer logic yet.
Design decisions are explained in [docs/decisions.md](docs/decisions.md).

## Requirements

- JDK 21
- No Maven installation needed: the Maven Wrapper downloads the pinned Maven version.

## Build & test

```bash
# Windows
mvnw.cmd clean verify

# macOS / Linux
./mvnw clean verify
```

## Roadmap

| Milestone | Scope |
|---|---|
| **M1** | Project setup & domain modeling |
| M2 | Repositories, services, manual dependency wiring, balances |
| M3 | Transfers, fees, daily limits, idempotency, error codes |
| M4 | Interest accrual (`java.time`, banker's rounding) and statements |
| M5 | End-of-day batch and file reconciliation (NIO) |
| M6 | Concurrency: race conditions, deadlock avoidance, conservation-of-money test |
| M7 | Persistence with plain JDBC + H2, transactions and locking |
| M8 | REST API on the JDK `HttpServer`, HMAC request signing, audit, PII masking |

## Limitations

- Single-module, in-memory domain only; nothing is persisted yet.
- `Account` is not thread-safe (addressed in M6).
- No currency conversion: every transaction uses a single currency.
