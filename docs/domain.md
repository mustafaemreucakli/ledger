# Domain model

The terms and rules of the ledger. Code, tables and documents use these words
with these meanings.

## Glossary

| Term | Meaning |
| --- | --- |
| Account | Holds a balance in a single currency that never changes. Its type is `CUSTOMER` or `SYSTEM`. |
| Transaction | A movement of money, made of at least two entries in the same currency that sum to zero. |
| Entry | The signed amount that one transaction adds to one account, never zero: negative when money leaves the account, positive when it enters. |
| System account | An account that belongs to the ledger itself, not to a customer. It is the other side of a transaction when money enters or leaves the ledger, so its balance can be negative. |
| Reversal | A new transaction that cancels an earlier one by repeating its entries with opposite signs. The earlier transaction is not changed. |
| Balance | The sum of all entries of an account. It is stored on the account row, see [ADR 0002](adr/0002-balance-strategy.md). |

"Transaction" alone always means a ledger transaction. The database concept is
always written as "database transaction".

Not decided yet:

- Whether a customer account can have a negative balance.
- How a reversal refers to the transaction it cancels, and whether a transaction
  can be reversed more than once.

Amounts are integers in minor units (kuruş or cent), see
[ADR 0001](adr/0001-money-representation.md).

## Example

A transfer of 100.00 TRY from account A to account B is one transaction with two
entries:

| Account | Amount |
| --- | --- |
| A | -10000 |
| B | +10000 |
| **Sum** | **0** |

Its reversal is another transaction, with +10000 for A and -10000 for B.

## Entity relationships

```mermaid
erDiagram
    ACCOUNT ||--o{ ENTRY : "has"
    TRANSACTION ||--|{ ENTRY : "consists of"
    ACCOUNT {
        identifier id PK
        AccountType type
        Currency currency
        long balance "minor units"
    }
    TRANSACTION {
        identifier id PK
    }
    ENTRY {
        identifier id PK
        identifier transaction_id FK
        identifier account_id FK
        long amount "signed, minor units"
    }
```

- An account has zero or more entries. An entry belongs to exactly one account
  and exactly one transaction.
- The diagram can only show "one or more" entries per transaction. The actual
  rule is at least two.
- An entry has the currency of its account.

The diagram is conceptual. Table names, column types and further columns are
decided together with the database schema.
