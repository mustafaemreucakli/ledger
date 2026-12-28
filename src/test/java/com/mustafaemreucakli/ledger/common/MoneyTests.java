package com.mustafaemreucakli.ledger.common;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;
import static org.assertj.core.api.Assertions.assertThatNullPointerException;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

class MoneyTests {
	@Test
	void addsSignedAmountsInSameCurrency() {
		Money sum = new Money(10_000, Currency.TRY).plus(new Money(-2_500, Currency.TRY));

		assertThat(sum).isEqualTo(new Money(7_500, Currency.TRY));
	}

	@Test
	void rejectsAddingDifferentCurrencies() {
		Money lira = new Money(100, Currency.TRY);
		Money dollars = new Money(100, Currency.USD);

		assertThatIllegalArgumentException()
			.isThrownBy(() -> lira.plus(dollars))
			.withMessage("Cannot add USD to TRY");
	}

	@ParameterizedTest
	@CsvSource({ Long.MAX_VALUE + ", 1", Long.MIN_VALUE + ", -1" })
	void rejectsOverflow(long first, long second) {
		Money money = new Money(first, Currency.TRY);
		Money other = new Money(second, Currency.TRY);

		assertThatExceptionOfType(ArithmeticException.class).isThrownBy(() -> money.plus(other));
	}

	@Test
	void supportsOnlyTryUsdAndEur() {
		assertThat(Currency.values()).containsExactlyInAnyOrder(Currency.TRY, Currency.USD, Currency.EUR);
	}

	@ParameterizedTest
	@ValueSource(strings = { "GBP", "try", "" })
	void rejectsUnsupportedCurrencyCodes(String code) {
		assertThatIllegalArgumentException().isThrownBy(() -> Currency.valueOf(code));
	}

	@Test
	void rejectsMissingCurrency() {
		assertThatNullPointerException()
			.isThrownBy(() -> new Money(100, null))
			.withMessage("currency must not be null");
	}
}
