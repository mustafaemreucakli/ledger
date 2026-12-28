package com.mustafaemreucakli.ledger.common;

import java.util.Objects;

public record Money(long minorUnits, Currency currency) {

	public Money {
		Objects.requireNonNull(currency, "currency must not be null");
	}

	public Money plus(Money other) {
		if (currency != other.currency) {
			throw new IllegalArgumentException("Cannot add " + other.currency + " to " + currency);
		}
		return new Money(Math.addExact(minorUnits, other.minorUnits), currency);
	}
}
