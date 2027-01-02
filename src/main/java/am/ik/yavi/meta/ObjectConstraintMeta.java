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

import org.jspecify.annotations.Nullable;

/**
 * Meta object for a property of an arbitrary type {@code E}.
 *
 * <p>
 * The annotation processor generates a constant of this type for a member annotated with
 * {@link ConstraintTarget} or {@link ConstraintArguments} whose type has no dedicated
 * meta interface, for example a custom type or a collection. It is also accepted by the
 * {@code nest} methods of {@link am.ik.yavi.builder.ValidatorBuilder} to select a nested
 * property. It composes with another meta into a {@link PropertyPath} with the
 * {@code andThen} methods.
 *
 * <p>
 * Example: <pre>{@code
 * StringPropertyPath<Address> countryName = _AddressMeta.COUNTRY.andThen(_Address_CountryMeta.NAME);
 * countryName.name();  // "country.name"
 * countryName.names(); // [country, name]
 * }</pre>
 *
 * @param <T> the type from which the value is extracted: a bean type or an
 * {@code am.ik.yavi.arguments.ArgumentsN} container
 * @param <E> the type of the property value
 * @since 0.4.0
 */
public interface ObjectConstraintMeta<T, E> extends ConstraintMeta<T, E> {

	/**
	 * Composes this meta with the given meta into a path to the property that
	 * {@code next} extracts from the value of this property.
	 *
	 * <p>
	 * The names of the returned path are the names of this meta followed by the names of
	 * {@code next}. The extractor applies {@code this.toValue()} and, only when the
	 * intermediate value is not {@code null}, applies {@code next.toValue()}; a
	 * {@code null} root or intermediate value yields {@code null}. The returned path is
	 * immutable.
	 * @param next the metadata of the nested property
	 * @return a path from the root type to the nested property
	 * @since 0.19.0
	 */
	default StringPropertyPath<T> andThen(StringConstraintMeta<? super E> next) {
		return new PropertyPaths.StringPath<>(PropertyPaths.names(this, next), PropertyPaths.toValue(this, next));
	}

	/**
	 * Composes this meta with the given meta into a path to the property that
	 * {@code next} extracts from the value of this property.
	 *
	 * <p>
	 * The names of the returned path are the names of this meta followed by the names of
	 * {@code next}. The extractor applies {@code this.toValue()} and, only when the
	 * intermediate value is not {@code null}, applies {@code next.toValue()}; a
	 * {@code null} root or intermediate value yields {@code null}. The returned path is
	 * immutable.
	 * @param next the metadata of the nested property
	 * @return a path from the root type to the nested property
	 * @since 0.19.0
	 */
	default BooleanPropertyPath<T> andThen(BooleanConstraintMeta<? super E> next) {
		return new PropertyPaths.BooleanPath<>(PropertyPaths.names(this, next), PropertyPaths.toValue(this, next));
	}

	/**
	 * Composes this meta with the given meta into a path to the property that
	 * {@code next} extracts from the value of this property.
	 *
	 * <p>
	 * The names of the returned path are the names of this meta followed by the names of
	 * {@code next}. The extractor applies {@code this.toValue()} and, only when the
	 * intermediate value is not {@code null}, applies {@code next.toValue()}; a
	 * {@code null} root or intermediate value yields {@code null}. The returned path is
	 * immutable.
	 * @param next the metadata of the nested property
	 * @return a path from the root type to the nested property
	 * @since 0.19.0
	 */
	default CharacterPropertyPath<T> andThen(CharacterConstraintMeta<? super E> next) {
		return new PropertyPaths.CharacterPath<>(PropertyPaths.names(this, next), PropertyPaths.toValue(this, next));
	}

	/**
	 * Composes this meta with the given meta into a path to the property that
	 * {@code next} extracts from the value of this property.
	 *
	 * <p>
	 * The names of the returned path are the names of this meta followed by the names of
	 * {@code next}. The extractor applies {@code this.toValue()} and, only when the
	 * intermediate value is not {@code null}, applies {@code next.toValue()}; a
	 * {@code null} root or intermediate value yields {@code null}. The returned path is
	 * immutable.
	 * @param next the metadata of the nested property
	 * @return a path from the root type to the nested property
	 * @since 0.19.0
	 */
	default BytePropertyPath<T> andThen(ByteConstraintMeta<? super E> next) {
		return new PropertyPaths.BytePath<>(PropertyPaths.names(this, next), PropertyPaths.toValue(this, next));
	}

	/**
	 * Composes this meta with the given meta into a path to the property that
	 * {@code next} extracts from the value of this property.
	 *
	 * <p>
	 * The names of the returned path are the names of this meta followed by the names of
	 * {@code next}. The extractor applies {@code this.toValue()} and, only when the
	 * intermediate value is not {@code null}, applies {@code next.toValue()}; a
	 * {@code null} root or intermediate value yields {@code null}. The returned path is
	 * immutable.
	 * @param next the metadata of the nested property
	 * @return a path from the root type to the nested property
	 * @since 0.19.0
	 */
	default ShortPropertyPath<T> andThen(ShortConstraintMeta<? super E> next) {
		return new PropertyPaths.ShortPath<>(PropertyPaths.names(this, next), PropertyPaths.toValue(this, next));
	}

	/**
	 * Composes this meta with the given meta into a path to the property that
	 * {@code next} extracts from the value of this property.
	 *
	 * <p>
	 * The names of the returned path are the names of this meta followed by the names of
	 * {@code next}. The extractor applies {@code this.toValue()} and, only when the
	 * intermediate value is not {@code null}, applies {@code next.toValue()}; a
	 * {@code null} root or intermediate value yields {@code null}. The returned path is
	 * immutable.
	 * @param next the metadata of the nested property
	 * @return a path from the root type to the nested property
	 * @since 0.19.0
	 */
	default IntegerPropertyPath<T> andThen(IntegerConstraintMeta<? super E> next) {
		return new PropertyPaths.IntegerPath<>(PropertyPaths.names(this, next), PropertyPaths.toValue(this, next));
	}

	/**
	 * Composes this meta with the given meta into a path to the property that
	 * {@code next} extracts from the value of this property.
	 *
	 * <p>
	 * The names of the returned path are the names of this meta followed by the names of
	 * {@code next}. The extractor applies {@code this.toValue()} and, only when the
	 * intermediate value is not {@code null}, applies {@code next.toValue()}; a
	 * {@code null} root or intermediate value yields {@code null}. The returned path is
	 * immutable.
	 * @param next the metadata of the nested property
	 * @return a path from the root type to the nested property
	 * @since 0.19.0
	 */
	default LongPropertyPath<T> andThen(LongConstraintMeta<? super E> next) {
		return new PropertyPaths.LongPath<>(PropertyPaths.names(this, next), PropertyPaths.toValue(this, next));
	}

	/**
	 * Composes this meta with the given meta into a path to the property that
	 * {@code next} extracts from the value of this property.
	 *
	 * <p>
	 * The names of the returned path are the names of this meta followed by the names of
	 * {@code next}. The extractor applies {@code this.toValue()} and, only when the
	 * intermediate value is not {@code null}, applies {@code next.toValue()}; a
	 * {@code null} root or intermediate value yields {@code null}. The returned path is
	 * immutable.
	 * @param next the metadata of the nested property
	 * @return a path from the root type to the nested property
	 * @since 0.19.0
	 */
	default FloatPropertyPath<T> andThen(FloatConstraintMeta<? super E> next) {
		return new PropertyPaths.FloatPath<>(PropertyPaths.names(this, next), PropertyPaths.toValue(this, next));
	}

	/**
	 * Composes this meta with the given meta into a path to the property that
	 * {@code next} extracts from the value of this property.
	 *
	 * <p>
	 * The names of the returned path are the names of this meta followed by the names of
	 * {@code next}. The extractor applies {@code this.toValue()} and, only when the
	 * intermediate value is not {@code null}, applies {@code next.toValue()}; a
	 * {@code null} root or intermediate value yields {@code null}. The returned path is
	 * immutable.
	 * @param next the metadata of the nested property
	 * @return a path from the root type to the nested property
	 * @since 0.19.0
	 */
	default DoublePropertyPath<T> andThen(DoubleConstraintMeta<? super E> next) {
		return new PropertyPaths.DoublePath<>(PropertyPaths.names(this, next), PropertyPaths.toValue(this, next));
	}

	/**
	 * Composes this meta with the given meta into a path to the property that
	 * {@code next} extracts from the value of this property.
	 *
	 * <p>
	 * The names of the returned path are the names of this meta followed by the names of
	 * {@code next}. The extractor applies {@code this.toValue()} and, only when the
	 * intermediate value is not {@code null}, applies {@code next.toValue()}; a
	 * {@code null} root or intermediate value yields {@code null}. The returned path is
	 * immutable.
	 * @param next the metadata of the nested property
	 * @return a path from the root type to the nested property
	 * @since 0.19.0
	 */
	default BigIntegerPropertyPath<T> andThen(BigIntegerConstraintMeta<? super E> next) {
		return new PropertyPaths.BigIntegerPath<>(PropertyPaths.names(this, next), PropertyPaths.toValue(this, next));
	}

	/**
	 * Composes this meta with the given meta into a path to the property that
	 * {@code next} extracts from the value of this property.
	 *
	 * <p>
	 * The names of the returned path are the names of this meta followed by the names of
	 * {@code next}. The extractor applies {@code this.toValue()} and, only when the
	 * intermediate value is not {@code null}, applies {@code next.toValue()}; a
	 * {@code null} root or intermediate value yields {@code null}. The returned path is
	 * immutable.
	 * @param next the metadata of the nested property
	 * @return a path from the root type to the nested property
	 * @since 0.19.0
	 */
	default BigDecimalPropertyPath<T> andThen(BigDecimalConstraintMeta<? super E> next) {
		return new PropertyPaths.BigDecimalPath<>(PropertyPaths.names(this, next), PropertyPaths.toValue(this, next));
	}

	/**
	 * Composes this meta with the given meta into a path to the property that
	 * {@code next} extracts from the value of this property.
	 *
	 * <p>
	 * The names of the returned path are the names of this meta followed by the names of
	 * {@code next}. The extractor applies {@code this.toValue()} and, only when the
	 * intermediate value is not {@code null}, applies {@code next.toValue()}; a
	 * {@code null} root or intermediate value yields {@code null}. The returned path is
	 * immutable.
	 * @param next the metadata of the nested property
	 * @return a path from the root type to the nested property
	 * @since 0.19.0
	 */
	default LocalTimePropertyPath<T> andThen(LocalTimeConstraintMeta<? super E> next) {
		return new PropertyPaths.LocalTimePath<>(PropertyPaths.names(this, next), PropertyPaths.toValue(this, next));
	}

	/**
	 * Composes this meta with the given meta into a path to the property that
	 * {@code next} extracts from the value of this property.
	 *
	 * <p>
	 * The names of the returned path are the names of this meta followed by the names of
	 * {@code next}. The extractor applies {@code this.toValue()} and, only when the
	 * intermediate value is not {@code null}, applies {@code next.toValue()}; a
	 * {@code null} root or intermediate value yields {@code null}. The returned path is
	 * immutable.
	 * @param next the metadata of the nested property
	 * @return a path from the root type to the nested property
	 * @since 0.19.0
	 */
	default LocalDatePropertyPath<T> andThen(LocalDateConstraintMeta<? super E> next) {
		return new PropertyPaths.LocalDatePath<>(PropertyPaths.names(this, next), PropertyPaths.toValue(this, next));
	}

	/**
	 * Composes this meta with the given meta into a path to the property that
	 * {@code next} extracts from the value of this property.
	 *
	 * <p>
	 * The names of the returned path are the names of this meta followed by the names of
	 * {@code next}. The extractor applies {@code this.toValue()} and, only when the
	 * intermediate value is not {@code null}, applies {@code next.toValue()}; a
	 * {@code null} root or intermediate value yields {@code null}. The returned path is
	 * immutable.
	 * @param next the metadata of the nested property
	 * @return a path from the root type to the nested property
	 * @since 0.19.0
	 */
	default LocalDateTimePropertyPath<T> andThen(LocalDateTimeConstraintMeta<? super E> next) {
		return new PropertyPaths.LocalDateTimePath<>(PropertyPaths.names(this, next),
				PropertyPaths.toValue(this, next));
	}

	/**
	 * Composes this meta with the given meta into a path to the property that
	 * {@code next} extracts from the value of this property.
	 *
	 * <p>
	 * The names of the returned path are the names of this meta followed by the names of
	 * {@code next}. The extractor applies {@code this.toValue()} and, only when the
	 * intermediate value is not {@code null}, applies {@code next.toValue()}; a
	 * {@code null} root or intermediate value yields {@code null}. The returned path is
	 * immutable.
	 * @param next the metadata of the nested property
	 * @return a path from the root type to the nested property
	 * @since 0.19.0
	 */
	default ZonedDateTimePropertyPath<T> andThen(ZonedDateTimeConstraintMeta<? super E> next) {
		return new PropertyPaths.ZonedDateTimePath<>(PropertyPaths.names(this, next),
				PropertyPaths.toValue(this, next));
	}

	/**
	 * Composes this meta with the given meta into a path to the property that
	 * {@code next} extracts from the value of this property.
	 *
	 * <p>
	 * The names of the returned path are the names of this meta followed by the names of
	 * {@code next}. The extractor applies {@code this.toValue()} and, only when the
	 * intermediate value is not {@code null}, applies {@code next.toValue()}; a
	 * {@code null} root or intermediate value yields {@code null}. The returned path is
	 * immutable.
	 * @param next the metadata of the nested property
	 * @return a path from the root type to the nested property
	 * @since 0.19.0
	 */
	default OffsetDateTimePropertyPath<T> andThen(OffsetDateTimeConstraintMeta<? super E> next) {
		return new PropertyPaths.OffsetDateTimePath<>(PropertyPaths.names(this, next),
				PropertyPaths.toValue(this, next));
	}

	/**
	 * Composes this meta with the given meta into a path to the property that
	 * {@code next} extracts from the value of this property.
	 *
	 * <p>
	 * The names of the returned path are the names of this meta followed by the names of
	 * {@code next}. The extractor applies {@code this.toValue()} and, only when the
	 * intermediate value is not {@code null}, applies {@code next.toValue()}; a
	 * {@code null} root or intermediate value yields {@code null}. The returned path is
	 * immutable.
	 * @param next the metadata of the nested property
	 * @return a path from the root type to the nested property
	 * @since 0.19.0
	 */
	default InstantPropertyPath<T> andThen(InstantConstraintMeta<? super E> next) {
		return new PropertyPaths.InstantPath<>(PropertyPaths.names(this, next), PropertyPaths.toValue(this, next));
	}

	/**
	 * Composes this meta with the given meta into a path to the property that
	 * {@code next} extracts from the value of this property.
	 *
	 * <p>
	 * The names of the returned path are the names of this meta followed by the names of
	 * {@code next}. The extractor applies {@code this.toValue()} and, only when the
	 * intermediate value is not {@code null}, applies {@code next.toValue()}; a
	 * {@code null} root or intermediate value yields {@code null}. The returned path is
	 * immutable.
	 * @param next the metadata of the nested property
	 * @return a path from the root type to the nested property
	 * @since 0.19.0
	 */
	default YearMonthPropertyPath<T> andThen(YearMonthConstraintMeta<? super E> next) {
		return new PropertyPaths.YearMonthPath<>(PropertyPaths.names(this, next), PropertyPaths.toValue(this, next));
	}

	/**
	 * Composes this meta with the given meta into a path to the property that
	 * {@code next} extracts from the value of this property.
	 *
	 * <p>
	 * The names of the returned path are the names of this meta followed by the names of
	 * {@code next}. The extractor applies {@code this.toValue()} and, only when the
	 * intermediate value is not {@code null}, applies {@code next.toValue()}; a
	 * {@code null} root or intermediate value yields {@code null}. The returned path is
	 * immutable.
	 * @param next the metadata of the nested property
	 * @return a path from the root type to the nested property
	 * @since 0.19.0
	 */
	default YearPropertyPath<T> andThen(YearConstraintMeta<? super E> next) {
		return new PropertyPaths.YearPath<>(PropertyPaths.names(this, next), PropertyPaths.toValue(this, next));
	}

	/**
	 * Composes this meta with the given meta into a path to the property of an arbitrary
	 * type that {@code next} extracts from the value of this property.
	 *
	 * <p>
	 * The names of the returned path are the names of this meta followed by the names of
	 * {@code next}. The extractor applies {@code this.toValue()} and, only when the
	 * intermediate value is not {@code null}, applies {@code next.toValue()}; a
	 * {@code null} root or intermediate value yields {@code null}. The returned path is
	 * immutable and can be composed further.
	 * @param <U> the type of the nested property
	 * @param next the metadata of the nested property
	 * @return a path from the root type to the nested property
	 * @since 0.19.0
	 */
	default <U extends @Nullable Object> ObjectPropertyPath<T, U> andThen(ObjectConstraintMeta<? super E, U> next) {
		return new PropertyPaths.ObjectPath<>(PropertyPaths.names(this, next), PropertyPaths.toValue(this, next));
	}

}
