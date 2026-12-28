# 0002. Store the balance on the account row

- **Date:** 2026-12-28
- **Status:** Accepted

## Context

Every movement of money is recorded as entries, and the balance of an account is
the sum of its entries. The balance can therefore be calculated from the entries
whenever it is needed, or stored and kept up to date.

An account keeps collecting entries over its lifetime, so the work needed to sum
them grows. A stored balance is a second copy of the same information, and two
copies can disagree.

Most later parts of the system read or change balances, so changing this
decision later would be expensive.

## Decision

We will store the balance on the account row and update it in the same database
transaction that inserts the entries. A reconciliation job will check that each
stored balance equals the sum of the account's entries.

The entries are the source of truth; the stored balance is derived from them. We
choose this because reading a balance stays cheap however many entries an
account has, while the shared database transaction means that entries and balance
are saved together or not at all.

## Alternatives

- **Calculate the balance from the entries on every read:** there is only one
  copy, so nothing can disagree. Rejected because the cost of each read grows
  with the number of entries.
- **Store periodic snapshots and add the entries made since the last one:** reads
  stay bounded and the account row is not updated for every entry. Rejected
  because every read must combine two sources, and creating snapshots is an extra
  process to build and operate.
- **Update the stored balance asynchronously:** the database transaction that
  inserts the entries does less work. Rejected because a balance read in the
  meantime is out of date, so it cannot be relied on to decide whether an account
  has enough money.

## Consequences

- Reading a balance means reading one row.
- Every code path that inserts entries must also update the balance in the same
  database transaction. This rule must be kept in one place in the code.
- Database transactions that update the same account wait for each other, because
  PostgreSQL holds a
  [row-level lock](https://www.postgresql.org/docs/18/explicit-locking.html)
  until the database transaction ends. System accounts that take part in many
  transactions are affected most.
- The stored balance can still drift from the entries through a bug or a manual
  change in the database. Until the reconciliation job exists, nothing detects
  this.
- This decision does not cover the locking approach, how often reconciliation
  runs, or what happens when it finds a difference. These are still open.
