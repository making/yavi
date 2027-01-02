/*
 * SPDX-FileCopyrightText: 2018-2026 Toshiaki Maki <makingx@gmail.com>
 * SPDX-License-Identifier: Apache-2.0
 */
package am.ik.yavi.meta;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.OffsetDateTime;
import java.time.Year;
import java.time.YearMonth;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

import org.jspecify.annotations.Nullable;

/**
 * Internal helpers for composing {@link ConstraintMeta} constants into immutable
 * {@link PropertyPath}s.
 */
final class PropertyPaths {

	private PropertyPaths() {
	}

	/**
	 * Returns the names of two metas concatenated in order.
	 */
	static List<String> names(ConstraintMeta<?, ?> first, ConstraintMeta<?, ?> next) {
		final List<String> names = new ArrayList<>(first.names().size() + next.names().size());
		names.addAll(first.names());
		names.addAll(next.names());
		return List.copyOf(names);
	}

	/**
	 * Returns an extractor that applies the first meta and, only when the intermediate
	 * value is not {@code null}, applies the second meta. A {@code null} root or
	 * intermediate value yields {@code null}.
	 */
	static <T, E, V> Function<T, @Nullable V> toValue(ConstraintMeta<T, E> first, ConstraintMeta<? super E, V> next) {
		final Function<T, @Nullable E> firstValue = first.toValue();
		final Function<? super E, @Nullable V> nextValue = next.toValue();
		return target -> {
			if (target == null) {
				return null;
			}
			final @Nullable E intermediate = firstValue.apply(target);
			return intermediate == null ? null : nextValue.apply(intermediate);
		};
	}

	record StringPath<T> (List<String> names, Function<T, @Nullable String> toValue) implements StringPropertyPath<T> {
	}

	record BooleanPath<T> (List<String> names,
			Function<T, @Nullable Boolean> toValue) implements BooleanPropertyPath<T> {
	}

	record CharacterPath<T> (List<String> names,
			Function<T, @Nullable Character> toValue) implements CharacterPropertyPath<T> {
	}

	record BytePath<T> (List<String> names, Function<T, @Nullable Byte> toValue) implements BytePropertyPath<T> {
	}

	record ShortPath<T> (List<String> names, Function<T, @Nullable Short> toValue) implements ShortPropertyPath<T> {
	}

	record IntegerPath<T> (List<String> names,
			Function<T, @Nullable Integer> toValue) implements IntegerPropertyPath<T> {
	}

	record LongPath<T> (List<String> names, Function<T, @Nullable Long> toValue) implements LongPropertyPath<T> {
	}

	record FloatPath<T> (List<String> names, Function<T, @Nullable Float> toValue) implements FloatPropertyPath<T> {
	}

	record DoublePath<T> (List<String> names, Function<T, @Nullable Double> toValue) implements DoublePropertyPath<T> {
	}

	record BigIntegerPath<T> (List<String> names,
			Function<T, @Nullable BigInteger> toValue) implements BigIntegerPropertyPath<T> {
	}

	record BigDecimalPath<T> (List<String> names,
			Function<T, @Nullable BigDecimal> toValue) implements BigDecimalPropertyPath<T> {
	}

	record LocalTimePath<T> (List<String> names,
			Function<T, @Nullable LocalTime> toValue) implements LocalTimePropertyPath<T> {
	}

	record LocalDatePath<T> (List<String> names,
			Function<T, @Nullable LocalDate> toValue) implements LocalDatePropertyPath<T> {
	}

	record LocalDateTimePath<T> (List<String> names,
			Function<T, @Nullable LocalDateTime> toValue) implements LocalDateTimePropertyPath<T> {
	}

	record ZonedDateTimePath<T> (List<String> names,
			Function<T, @Nullable ZonedDateTime> toValue) implements ZonedDateTimePropertyPath<T> {
	}

	record OffsetDateTimePath<T> (List<String> names,
			Function<T, @Nullable OffsetDateTime> toValue) implements OffsetDateTimePropertyPath<T> {
	}

	record InstantPath<T> (List<String> names,
			Function<T, @Nullable Instant> toValue) implements InstantPropertyPath<T> {
	}

	record YearMonthPath<T> (List<String> names,
			Function<T, @Nullable YearMonth> toValue) implements YearMonthPropertyPath<T> {
	}

	record YearPath<T> (List<String> names, Function<T, @Nullable Year> toValue) implements YearPropertyPath<T> {
	}

	record ObjectPath<T, U extends @Nullable Object> (List<String> names,
			Function<T, @Nullable U> toValue) implements ObjectPropertyPath<T, U> {
	}

}
