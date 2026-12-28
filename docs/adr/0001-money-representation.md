# 0001. Represent money as integer minor units

- **Date:** 2026-12-28
- **Status:** Accepted

## Context

The ledger adds and compares amounts of money, and the entries of a transaction
must sum to exactly zero. Any rounding error would break that rule.

Only TRY, USD and EUR are supported. All three have two decimal places in
[ISO 4217](https://www.six-group.com/dam/download/financial-information/data-center/iso-currrency/lists/list-one.xml),
so their minor unit (kuruş or cent) is 1/100 of the major unit. There is no
conversion between currencies, and each account keeps a single currency.

Amounts are signed: money leaving an account is negative, money entering it is
positive.

## Decision

We will represent money as a signed 64-bit integer (`long`) in minor units,
always together with its currency. For example, 100.00 TRY is `10000` and `TRY`.
Integers are exact, and nothing in the current scope needs a fraction of a minor
unit.

- Amounts in different currencies cannot be added.
- Arithmetic is checked: an overflow raises an error instead of returning a
  wrong result.

## Alternatives

- **`BigDecimal` in Java, `numeric` in PostgreSQL:** exact, can hold fractions of
  a minor unit, and `numeric` is
  [recommended by PostgreSQL](https://www.postgresql.org/docs/18/datatype-numeric.html)
  for monetary amounts. Rejected because every amount would need a scale and a
  rounding rule that we have no use for today. The same page also describes
  `numeric` calculations as very slow compared to integer types.
- **`double`:** simple and built in. Rejected because it cannot represent most
  decimal fractions exactly;
  [PostgreSQL advises](https://www.postgresql.org/docs/18/datatype-money.html)
  against floating point for money because of rounding errors.
- **PostgreSQL `money` type:** an exact type made for amounts. Rejected because
  it does not store the currency, and its precision depends on the `lc_monetary`
  setting of the database.

## Consequences

- Addition and comparison are exact and need no rounding rule.
- A `long` maps directly to a PostgreSQL `bigint`, which has the same range. The
  largest amount is 92,233,720,368,547,758.07 in major units.
- Amounts smaller than a minor unit cannot be stored. Interest, percentage fees
  or currency conversion would require a rounding decision first.
- Minor units must be converted for display. Code that assumes two decimal places
  will be wrong if a currency with a different number is added.
- JSON numbers are only interoperable as exact integers up to 2^53 - 1
  ([RFC 8259, section 6](https://www.rfc-editor.org/rfc/rfc8259#section-6)),
  which is less than the range of `long`. The API design must take this into
  account.
