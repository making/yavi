/*
 * SPDX-FileCopyrightText: 2018-2026 Toshiaki Maki <makingx@gmail.com>
 * SPDX-License-Identifier: Apache-2.0
 */
package am.ik.yavi.builder;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.OffsetDateTime;
import java.time.Year;
import java.time.YearMonth;
import java.time.ZonedDateTime;
import java.util.List;
import java.util.Map;

import java.util.function.Function;

import am.ik.yavi.arguments.Arguments1;

import am.ik.yavi.constraint.BigDecimalConstraint;
import am.ik.yavi.constraint.BigIntegerConstraint;
import am.ik.yavi.constraint.BooleanConstraint;
import am.ik.yavi.constraint.CharSequenceConstraint;
import am.ik.yavi.constraint.CollectionConstraint;
import am.ik.yavi.constraint.DoubleConstraint;
import am.ik.yavi.constraint.EnumConstraint;
import am.ik.yavi.constraint.FloatConstraint;
import am.ik.yavi.constraint.InstantConstraint;
import am.ik.yavi.constraint.IntegerConstraint;
import am.ik.yavi.constraint.LocalDateTimeConstraint;
import am.ik.yavi.constraint.LocalDateConstraint;
import am.ik.yavi.constraint.LocalTimeConstraint;
import am.ik.yavi.constraint.LongConstraint;
import am.ik.yavi.constraint.MapConstraint;
import am.ik.yavi.constraint.ObjectConstraint;
import am.ik.yavi.constraint.OffsetDateTimeConstraint;
import am.ik.yavi.constraint.ShortConstraint;
import am.ik.yavi.constraint.StringValueConstraint;
import am.ik.yavi.constraint.YearConstraint;
import am.ik.yavi.constraint.YearMonthConstraint;
import am.ik.yavi.constraint.ZonedDateTimeConstraint;
import am.ik.yavi.core.NullAcceptingValueValidator;
import am.ik.yavi.core.UntypedConversions;
import am.ik.yavi.core.ReversibleValueValidator;
import am.ik.yavi.core.ValueValidator;
import am.ik.yavi.meta.ConstraintMeta;

import org.jspecify.annotations.Nullable;

/**
 * An empty schema: describes the properties of an input by adding one at a time, and
 * builds a validator that reads them.
 *
 * <p>
 * Each {@code _xxx} method adds the next property and returns the builder for the
 * following one. A property is an argument of the function that creates the result, so
 * the builders call it an argument. The arguments are validated together, so every
 * violation is reported and the result is created only when all arguments are valid. The
 * validator is created after all arguments have been added: with {@code apply} to take
 * them as typed arguments, or with {@code fromMap} to read them from a
 * {@code Map<String, Object>} by their names. Instances are obtained from
 * {@link am.ik.yavi.validator.Yavi#reversibleSchema()}. For example: <pre>{@code
 * Arguments3Validator<String, String, Integer, Car> validator = Yavi.reversibleSchema()
 *     ._string("manufacturer")
 *     ._string("licensePlate", c -> c.greaterThanOrEqual(2).lessThanOrEqual(14))
 *     ._integer("seatCount", c -> c.greaterThanOrEqual(2))
 *     .apply(Car::new);
 * }</pre>
 *
 * <p>
 * Besides single values, an argument can be a nested object ({@code _object} with a name
 * and a value validator), a list ({@code _list}) or a map ({@code _map}); their
 * violations are located under the argument name. {@code splitBy} after {@code _list}
 * reads the list also from one text, such as the request parameter {@code tags=a,b}.
 *
 * <p>
 * An argument is required: {@code null} is a violation, and the validated value is given
 * to the function with a type that is not nullable. On the returned builders,
 * {@code optional()}, {@code nullable()} and {@code defaultValue} apply to the last added
 * argument and make it accept {@code null}, which changes the type of its validated value
 * to {@code Optional<R>} or {@code @Nullable R} unless there is a default value;
 * {@code recover} makes it accept any value, and {@code required()},
 * {@code rejectingNull()} and {@code presence()} tell an absent value from {@code null}.
 * {@code withheld()}, before the modifiers of an argument that is read from a key other
 * than {@code label} and {@code typeMessage}, holds its value back from what shows the
 * values of an object again. {@code map}, before the modifiers that decide what
 * {@code null} produces, maps the validated value of such an argument, for example to a
 * value object.
 *
 * <p>
 * With {@code fromMap}, an argument added with {@code _embedded} is read from the same
 * map as the other arguments and one added with {@code _rest} from the keys that no other
 * argument defines.
 *
 * <p>
 * This is a builder of {@link am.ik.yavi.validator.Yavi#reversibleSchema()}: every
 * argument is one that can be written back, so where a builder of
 * {@link am.ik.yavi.validator.Yavi#schema()} takes a {@link ValueValidator}, this one
 * takes a {@link ReversibleValueValidator}, and a validator that does not know its
 * reverse does not compile. In return, {@code fromMapReversible} builds a validator that
 * also writes the result back as the map it is read from.
 *
 * <p>
 * The source of this class is generated by
 * https://github.com/making/yavi/blob/develop/scripts/GenerateArgs.java
 *
 * @since 0.18.0
 */
public final class ReversibleYaviSchema

{

	/**
	 * Creates a new builder.
	 *
	 * <p>
	 * Instances are normally obtained from
	 * {@link am.ik.yavi.validator.Yavi#reversibleSchema()}.
	 * @since 0.18.0
	 */
	public ReversibleYaviSchema() {
	}

	/**
	 * Adds the next argument, validated as a {@code BigDecimal} by the given value
	 * validator.
	 *
	 * <p>
	 * The validator defines both the validation and the result type of the argument, so
	 * {@code validator} also provides the argument name and its violations.
	 * @param <T> type of the value produced by {@code validator}
	 * @param validator value validator for the argument
	 * @return a builder for the next argument
	 * @since 0.18.0
	 */
	public <T extends @Nullable Object> ReversibleArguments1ValidatorBuilder.Added<BigDecimal, T> _bigDecimal(
			ReversibleValueValidator<BigDecimal, T> validator) {
		return new ReversibleArguments1ValidatorBuilder.Added<>(
				ReversibleArgumentDefinition.value(BigDecimal.class, UntypedConversions.toBigDecimal(), validator));
	}

	/**
	 * Adds the next argument, validated by the given value validator that accepts
	 * {@code null}.
	 *
	 * <p>
	 * This is {@link #_bigDecimal(ReversibleValueValidator)} for a validator that is
	 * known by its type to accept {@code null}: the returned builder offers
	 * {@code required()} and {@code rejectingNull()}, and no modifier that would accept
	 * {@code null} again.
	 * @param <T> type of the value produced by {@code validator}
	 * @param validator value validator for the argument, which accepts {@code null}
	 * @return a builder for the next argument
	 * @since 0.18.0
	 */
	public <T extends @Nullable Object> ReversibleArguments1ValidatorBuilder.AddedNullAccepting<BigDecimal, T> _bigDecimal(
			ReversibleValueValidator.NullAccepting<BigDecimal, T> validator) {
		return new ReversibleArguments1ValidatorBuilder.AddedNullAccepting<>(
				ReversibleArgumentDefinition.value(BigDecimal.class, UntypedConversions.toBigDecimal(), validator));
	}

	/**
	 * Adds the next argument as a {@code BigDecimal} with the given name and configured
	 * constraints.
	 *
	 * <p>
	 * Violations use {@code name} as the property name and the message ids of
	 * {@link BigDecimalConstraint}, for example {@code numeric.greaterThan}. A
	 * {@code null} value is a violation: the one of a constraint that rejects it, or else
	 * {@code object.notNull}.
	 * @param name the property name used in violation names and messages
	 * @param constraints function that configures the constraints
	 * @return a builder for the next argument
	 * @since 0.18.0
	 */
	public ReversibleArguments1ValidatorBuilder.Added<BigDecimal, BigDecimal> _bigDecimal(String name,
			Function<BigDecimalConstraint<Arguments1<BigDecimal>>, BigDecimalConstraint<Arguments1<BigDecimal>>> constraints) {
		return new ReversibleArguments1ValidatorBuilder.Added<>(
				ReversibleArgumentDefinition.value(name, BigDecimal.class, UntypedConversions.toBigDecimal(),
						BigDecimalValidatorBuilder.of(name, constraints).build()));
	}

	/**
	 * Adds the next argument as a {@code BigDecimal} with the given name and no
	 * constraints.
	 *
	 * <p>
	 * Without constraints every value other than {@code null} is accepted. {@code name}
	 * is recorded as the property name of the argument.
	 * @param name the property name recorded for the argument
	 * @return a builder for the next argument
	 * @since 0.18.0
	 */
	public ReversibleArguments1ValidatorBuilder.Added<BigDecimal, BigDecimal> _bigDecimal(String name) {
		return this._bigDecimal(name, Function.identity());
	}

	/**
	 * Adds the next argument, validated as a {@code BigInteger} by the given value
	 * validator.
	 *
	 * <p>
	 * The validator defines both the validation and the result type of the argument, so
	 * {@code validator} also provides the argument name and its violations.
	 * @param <T> type of the value produced by {@code validator}
	 * @param validator value validator for the argument
	 * @return a builder for the next argument
	 * @since 0.18.0
	 */
	public <T extends @Nullable Object> ReversibleArguments1ValidatorBuilder.Added<BigInteger, T> _bigInteger(
			ReversibleValueValidator<BigInteger, T> validator) {
		return new ReversibleArguments1ValidatorBuilder.Added<>(
				ReversibleArgumentDefinition.value(BigInteger.class, UntypedConversions.toBigInteger(), validator));
	}

	/**
	 * Adds the next argument, validated by the given value validator that accepts
	 * {@code null}.
	 *
	 * <p>
	 * This is {@link #_bigInteger(ReversibleValueValidator)} for a validator that is
	 * known by its type to accept {@code null}: the returned builder offers
	 * {@code required()} and {@code rejectingNull()}, and no modifier that would accept
	 * {@code null} again.
	 * @param <T> type of the value produced by {@code validator}
	 * @param validator value validator for the argument, which accepts {@code null}
	 * @return a builder for the next argument
	 * @since 0.18.0
	 */
	public <T extends @Nullable Object> ReversibleArguments1ValidatorBuilder.AddedNullAccepting<BigInteger, T> _bigInteger(
			ReversibleValueValidator.NullAccepting<BigInteger, T> validator) {
		return new ReversibleArguments1ValidatorBuilder.AddedNullAccepting<>(
				ReversibleArgumentDefinition.value(BigInteger.class, UntypedConversions.toBigInteger(), validator));
	}

	/**
	 * Adds the next argument as a {@code BigInteger} with the given name and configured
	 * constraints.
	 *
	 * <p>
	 * Violations use {@code name} as the property name and the message ids of
	 * {@link BigIntegerConstraint}, for example {@code numeric.greaterThan}. A
	 * {@code null} value is a violation: the one of a constraint that rejects it, or else
	 * {@code object.notNull}.
	 * @param name the property name used in violation names and messages
	 * @param constraints function that configures the constraints
	 * @return a builder for the next argument
	 * @since 0.18.0
	 */
	public ReversibleArguments1ValidatorBuilder.Added<BigInteger, BigInteger> _bigInteger(String name,
			Function<BigIntegerConstraint<Arguments1<BigInteger>>, BigIntegerConstraint<Arguments1<BigInteger>>> constraints) {
		return new ReversibleArguments1ValidatorBuilder.Added<>(
				ReversibleArgumentDefinition.value(name, BigInteger.class, UntypedConversions.toBigInteger(),
						BigIntegerValidatorBuilder.of(name, constraints).build()));
	}

	/**
	 * Adds the next argument as a {@code BigInteger} with the given name and no
	 * constraints.
	 *
	 * <p>
	 * Without constraints every value other than {@code null} is accepted. {@code name}
	 * is recorded as the property name of the argument.
	 * @param name the property name recorded for the argument
	 * @return a builder for the next argument
	 * @since 0.18.0
	 */
	public ReversibleArguments1ValidatorBuilder.Added<BigInteger, BigInteger> _bigInteger(String name) {
		return this._bigInteger(name, Function.identity());
	}

	/**
	 * Adds the next argument, validated as a {@code Boolean} by the given value
	 * validator.
	 *
	 * <p>
	 * The validator defines both the validation and the result type of the argument, so
	 * {@code validator} also provides the argument name and its violations.
	 * @param <T> type of the value produced by {@code validator}
	 * @param validator value validator for the argument
	 * @return a builder for the next argument
	 * @since 0.18.0
	 */
	public <T extends @Nullable Object> ReversibleArguments1ValidatorBuilder.Added<Boolean, T> _boolean(
			ReversibleValueValidator<Boolean, T> validator) {
		return new ReversibleArguments1ValidatorBuilder.Added<>(ReversibleArgumentDefinition.value(Boolean.class,
				UntypedConversions.instanceOf(Boolean.class), validator));
	}

	/**
	 * Adds the next argument, validated by the given value validator that accepts
	 * {@code null}.
	 *
	 * <p>
	 * This is {@link #_boolean(ReversibleValueValidator)} for a validator that is known
	 * by its type to accept {@code null}: the returned builder offers {@code required()}
	 * and {@code rejectingNull()}, and no modifier that would accept {@code null} again.
	 * @param <T> type of the value produced by {@code validator}
	 * @param validator value validator for the argument, which accepts {@code null}
	 * @return a builder for the next argument
	 * @since 0.18.0
	 */
	public <T extends @Nullable Object> ReversibleArguments1ValidatorBuilder.AddedNullAccepting<Boolean, T> _boolean(
			ReversibleValueValidator.NullAccepting<Boolean, T> validator) {
		return new ReversibleArguments1ValidatorBuilder.AddedNullAccepting<>(ReversibleArgumentDefinition
			.value(Boolean.class, UntypedConversions.instanceOf(Boolean.class), validator));
	}

	/**
	 * Adds the next argument as a {@code Boolean} with the given name and configured
	 * constraints.
	 *
	 * <p>
	 * Violations use {@code name} as the property name and the message ids of
	 * {@link BooleanConstraint}, for example {@code boolean.isTrue}. A {@code null} value
	 * is a violation: the one of a constraint that rejects it, or else
	 * {@code object.notNull}.
	 * @param name the property name used in violation names and messages
	 * @param constraints function that configures the constraints
	 * @return a builder for the next argument
	 * @since 0.18.0
	 */
	public ReversibleArguments1ValidatorBuilder.Added<Boolean, Boolean> _boolean(String name,
			Function<BooleanConstraint<Arguments1<Boolean>>, BooleanConstraint<Arguments1<Boolean>>> constraints) {
		return new ReversibleArguments1ValidatorBuilder.Added<>(ReversibleArgumentDefinition.value(name, Boolean.class,
				UntypedConversions.instanceOf(Boolean.class), BooleanValidatorBuilder.of(name, constraints).build()));
	}

	/**
	 * Adds the next argument as a {@code Boolean} with the given name and no constraints.
	 *
	 * <p>
	 * Without constraints every value other than {@code null} is accepted. {@code name}
	 * is recorded as the property name of the argument.
	 * @param name the property name recorded for the argument
	 * @return a builder for the next argument
	 * @since 0.18.0
	 */
	public ReversibleArguments1ValidatorBuilder.Added<Boolean, Boolean> _boolean(String name) {
		return this._boolean(name, Function.identity());
	}

	/**
	 * Adds the next argument, validated as a {@code Double} by the given value validator.
	 *
	 * <p>
	 * The validator defines both the validation and the result type of the argument, so
	 * {@code validator} also provides the argument name and its violations.
	 * @param <T> type of the value produced by {@code validator}
	 * @param validator value validator for the argument
	 * @return a builder for the next argument
	 * @since 0.18.0
	 */
	public <T extends @Nullable Object> ReversibleArguments1ValidatorBuilder.Added<Double, T> _double(
			ReversibleValueValidator<Double, T> validator) {
		return new ReversibleArguments1ValidatorBuilder.Added<>(
				ReversibleArgumentDefinition.value(Double.class, UntypedConversions.toDouble(), validator));
	}

	/**
	 * Adds the next argument, validated by the given value validator that accepts
	 * {@code null}.
	 *
	 * <p>
	 * This is {@link #_double(ReversibleValueValidator)} for a validator that is known by
	 * its type to accept {@code null}: the returned builder offers {@code required()} and
	 * {@code rejectingNull()}, and no modifier that would accept {@code null} again.
	 * @param <T> type of the value produced by {@code validator}
	 * @param validator value validator for the argument, which accepts {@code null}
	 * @return a builder for the next argument
	 * @since 0.18.0
	 */
	public <T extends @Nullable Object> ReversibleArguments1ValidatorBuilder.AddedNullAccepting<Double, T> _double(
			ReversibleValueValidator.NullAccepting<Double, T> validator) {
		return new ReversibleArguments1ValidatorBuilder.AddedNullAccepting<>(
				ReversibleArgumentDefinition.value(Double.class, UntypedConversions.toDouble(), validator));
	}

	/**
	 * Adds the next argument as a {@code Double} with the given name and configured
	 * constraints.
	 *
	 * <p>
	 * Violations use {@code name} as the property name and the message ids of
	 * {@link DoubleConstraint}, for example {@code numeric.greaterThan}. A {@code null}
	 * value is a violation: the one of a constraint that rejects it, or else
	 * {@code object.notNull}.
	 * @param name the property name used in violation names and messages
	 * @param constraints function that configures the constraints
	 * @return a builder for the next argument
	 * @since 0.18.0
	 */
	public ReversibleArguments1ValidatorBuilder.Added<Double, Double> _double(String name,
			Function<DoubleConstraint<Arguments1<Double>>, DoubleConstraint<Arguments1<Double>>> constraints) {
		return new ReversibleArguments1ValidatorBuilder.Added<>(ReversibleArgumentDefinition.value(name, Double.class,
				UntypedConversions.toDouble(), DoubleValidatorBuilder.of(name, constraints).build()));
	}

	/**
	 * Adds the next argument as a {@code Double} with the given name and no constraints.
	 *
	 * <p>
	 * Without constraints every value other than {@code null} is accepted. {@code name}
	 * is recorded as the property name of the argument.
	 * @param name the property name recorded for the argument
	 * @return a builder for the next argument
	 * @since 0.18.0
	 */
	public ReversibleArguments1ValidatorBuilder.Added<Double, Double> _double(String name) {
		return this._double(name, Function.identity());
	}

	/**
	 * Adds the next argument, validated as an enum constant by the given value validator.
	 *
	 * <p>
	 * The validator defines both the validation and the result type of the argument, so
	 * {@code validator} also provides the argument name and its violations.
	 * @param <E> the enum type of the argument
	 * @param <T> type of the value produced by {@code validator}
	 * @param validator value validator for the argument
	 * @return a builder for the next argument
	 * @since 0.18.0
	 */
	public <E extends Enum<E>, T extends @Nullable Object> ReversibleArguments1ValidatorBuilder.Added<E, T> _enum(
			ReversibleValueValidator<E, T> validator) {
		return new ReversibleArguments1ValidatorBuilder.Added<>(
				ReversibleArgumentDefinition.value(Enum.class, validator));
	}

	/**
	 * Adds the next argument, validated by the given value validator that accepts
	 * {@code null}.
	 *
	 * <p>
	 * This is {@link #_enum(ReversibleValueValidator)} for a validator that is known by
	 * its type to accept {@code null}: the returned builder offers {@code required()} and
	 * {@code rejectingNull()}, and no modifier that would accept {@code null} again.
	 * @param <E> the enum type of the argument
	 * @param <T> type of the value produced by {@code validator}
	 * @param validator value validator for the argument, which accepts {@code null}
	 * @return a builder for the next argument
	 * @since 0.18.0
	 */
	public <E extends Enum<E>, T extends @Nullable Object> ReversibleArguments1ValidatorBuilder.AddedNullAccepting<E, T> _enum(
			ReversibleValueValidator.NullAccepting<E, T> validator) {
		return new ReversibleArguments1ValidatorBuilder.AddedNullAccepting<>(
				ReversibleArgumentDefinition.value(Enum.class, validator));
	}

	/**
	 * Adds the next argument as a constant of the given enum type with the given name and
	 * configured constraints.
	 *
	 * <p>
	 * The argument knows its enum type: its description holds the constants, and
	 * {@code fromMap} reads it from the name of a constant.
	 * @param <E> the enum type of the argument
	 * @param name the property name used in violation names and messages
	 * @param type the enum type of the argument
	 * @param constraints function that configures the constraints
	 * @return a builder for the next argument
	 * @since 0.18.0
	 */
	public <E extends Enum<E>> ReversibleArguments1ValidatorBuilder.Added<E, E> _enum(String name, Class<E> type,
			Function<EnumConstraint<Arguments1<E>, E>, EnumConstraint<Arguments1<E>, E>> constraints) {
		return new ReversibleArguments1ValidatorBuilder.Added<>(ReversibleArgumentDefinition.value(name, type,
				UntypedConversions.toEnum(type), EnumValidatorBuilder.of(name, type, constraints).build()));
	}

	/**
	 * Adds the next argument as a constant of the given enum type with the given name and
	 * no constraints.
	 *
	 * <p>
	 * Without constraints every value other than {@code null} is accepted.
	 * @param <E> the enum type of the argument
	 * @param name the property name recorded for the argument
	 * @param type the enum type of the argument
	 * @return a builder for the next argument
	 * @since 0.18.0
	 * @see #_enum(String, Class, Function)
	 */
	public <E extends Enum<E>> ReversibleArguments1ValidatorBuilder.Added<E, E> _enum(String name, Class<E> type) {
		return this._enum(name, type, Function.identity());
	}

	/**
	 * Adds the next argument, validated as a {@code Float} by the given value validator.
	 *
	 * <p>
	 * The validator defines both the validation and the result type of the argument, so
	 * {@code validator} also provides the argument name and its violations.
	 * @param <T> type of the value produced by {@code validator}
	 * @param validator value validator for the argument
	 * @return a builder for the next argument
	 * @since 0.18.0
	 */
	public <T extends @Nullable Object> ReversibleArguments1ValidatorBuilder.Added<Float, T> _float(
			ReversibleValueValidator<Float, T> validator) {
		return new ReversibleArguments1ValidatorBuilder.Added<>(
				ReversibleArgumentDefinition.value(Float.class, UntypedConversions.toFloat(), validator));
	}

	/**
	 * Adds the next argument, validated by the given value validator that accepts
	 * {@code null}.
	 *
	 * <p>
	 * This is {@link #_float(ReversibleValueValidator)} for a validator that is known by
	 * its type to accept {@code null}: the returned builder offers {@code required()} and
	 * {@code rejectingNull()}, and no modifier that would accept {@code null} again.
	 * @param <T> type of the value produced by {@code validator}
	 * @param validator value validator for the argument, which accepts {@code null}
	 * @return a builder for the next argument
	 * @since 0.18.0
	 */
	public <T extends @Nullable Object> ReversibleArguments1ValidatorBuilder.AddedNullAccepting<Float, T> _float(
			ReversibleValueValidator.NullAccepting<Float, T> validator) {
		return new ReversibleArguments1ValidatorBuilder.AddedNullAccepting<>(
				ReversibleArgumentDefinition.value(Float.class, UntypedConversions.toFloat(), validator));
	}

	/**
	 * Adds the next argument as a {@code Float} with the given name and configured
	 * constraints.
	 *
	 * <p>
	 * Violations use {@code name} as the property name and the message ids of
	 * {@link FloatConstraint}, for example {@code numeric.greaterThan}. A {@code null}
	 * value is a violation: the one of a constraint that rejects it, or else
	 * {@code object.notNull}.
	 * @param name the property name used in violation names and messages
	 * @param constraints function that configures the constraints
	 * @return a builder for the next argument
	 * @since 0.18.0
	 */
	public ReversibleArguments1ValidatorBuilder.Added<Float, Float> _float(String name,
			Function<FloatConstraint<Arguments1<Float>>, FloatConstraint<Arguments1<Float>>> constraints) {
		return new ReversibleArguments1ValidatorBuilder.Added<>(ReversibleArgumentDefinition.value(name, Float.class,
				UntypedConversions.toFloat(), FloatValidatorBuilder.of(name, constraints).build()));
	}

	/**
	 * Adds the next argument as a {@code Float} with the given name and no constraints.
	 *
	 * <p>
	 * Without constraints every value other than {@code null} is accepted. {@code name}
	 * is recorded as the property name of the argument.
	 * @param name the property name recorded for the argument
	 * @return a builder for the next argument
	 * @since 0.18.0
	 */
	public ReversibleArguments1ValidatorBuilder.Added<Float, Float> _float(String name) {
		return this._float(name, Function.identity());
	}

	/**
	 * Adds the next argument, validated as an {@code Instant} by the given value
	 * validator.
	 *
	 * <p>
	 * The validator defines both the validation and the result type of the argument, so
	 * {@code validator} also provides the argument name and its violations.
	 * @param <T> type of the value produced by {@code validator}
	 * @param validator value validator for the argument
	 * @return a builder for the next argument
	 * @since 0.18.0
	 */
	public <T extends @Nullable Object> ReversibleArguments1ValidatorBuilder.Added<Instant, T> _instant(
			ReversibleValueValidator<Instant, T> validator) {
		return new ReversibleArguments1ValidatorBuilder.Added<>(
				ReversibleArgumentDefinition.value(Instant.class, UntypedConversions.toInstant(), validator));
	}

	/**
	 * Adds the next argument, validated by the given value validator that accepts
	 * {@code null}.
	 *
	 * <p>
	 * This is {@link #_instant(ReversibleValueValidator)} for a validator that is known
	 * by its type to accept {@code null}: the returned builder offers {@code required()}
	 * and {@code rejectingNull()}, and no modifier that would accept {@code null} again.
	 * @param <T> type of the value produced by {@code validator}
	 * @param validator value validator for the argument, which accepts {@code null}
	 * @return a builder for the next argument
	 * @since 0.18.0
	 */
	public <T extends @Nullable Object> ReversibleArguments1ValidatorBuilder.AddedNullAccepting<Instant, T> _instant(
			ReversibleValueValidator.NullAccepting<Instant, T> validator) {
		return new ReversibleArguments1ValidatorBuilder.AddedNullAccepting<>(
				ReversibleArgumentDefinition.value(Instant.class, UntypedConversions.toInstant(), validator));
	}

	/**
	 * Adds the next argument as an {@code Instant} with the given name and configured
	 * constraints.
	 *
	 * <p>
	 * Violations use {@code name} as the property name and the message ids of
	 * {@link InstantConstraint}, for example {@code temporal.past}. A {@code null} value
	 * is a violation: the one of a constraint that rejects it, or else
	 * {@code object.notNull}.
	 * @param name the property name used in violation names and messages
	 * @param constraints function that configures the constraints
	 * @return a builder for the next argument
	 * @since 0.18.0
	 */
	public ReversibleArguments1ValidatorBuilder.Added<Instant, Instant> _instant(String name,
			Function<InstantConstraint<Arguments1<Instant>>, InstantConstraint<Arguments1<Instant>>> constraints) {
		return new ReversibleArguments1ValidatorBuilder.Added<>(ReversibleArgumentDefinition.value(name, Instant.class,
				UntypedConversions.toInstant(), InstantValidatorBuilder.of(name, constraints).build()));
	}

	/**
	 * Adds the next argument as an {@code Instant} with the given name and no
	 * constraints.
	 *
	 * <p>
	 * Without constraints every value other than {@code null} is accepted. {@code name}
	 * is recorded as the property name of the argument.
	 * @param name the property name recorded for the argument
	 * @return a builder for the next argument
	 * @since 0.18.0
	 */
	public ReversibleArguments1ValidatorBuilder.Added<Instant, Instant> _instant(String name) {
		return this._instant(name, Function.identity());
	}

	/**
	 * Adds the next argument, validated as an {@code Integer} by the given value
	 * validator.
	 *
	 * <p>
	 * The validator defines both the validation and the result type of the argument, so
	 * {@code validator} also provides the argument name and its violations.
	 * @param <T> type of the value produced by {@code validator}
	 * @param validator value validator for the argument
	 * @return a builder for the next argument
	 * @since 0.18.0
	 */
	public <T extends @Nullable Object> ReversibleArguments1ValidatorBuilder.Added<Integer, T> _integer(
			ReversibleValueValidator<Integer, T> validator) {
		return new ReversibleArguments1ValidatorBuilder.Added<>(
				ReversibleArgumentDefinition.value(Integer.class, UntypedConversions.toInteger(), validator));
	}

	/**
	 * Adds the next argument, validated by the given value validator that accepts
	 * {@code null}.
	 *
	 * <p>
	 * This is {@link #_integer(ReversibleValueValidator)} for a validator that is known
	 * by its type to accept {@code null}: the returned builder offers {@code required()}
	 * and {@code rejectingNull()}, and no modifier that would accept {@code null} again.
	 * @param <T> type of the value produced by {@code validator}
	 * @param validator value validator for the argument, which accepts {@code null}
	 * @return a builder for the next argument
	 * @since 0.18.0
	 */
	public <T extends @Nullable Object> ReversibleArguments1ValidatorBuilder.AddedNullAccepting<Integer, T> _integer(
			ReversibleValueValidator.NullAccepting<Integer, T> validator) {
		return new ReversibleArguments1ValidatorBuilder.AddedNullAccepting<>(
				ReversibleArgumentDefinition.value(Integer.class, UntypedConversions.toInteger(), validator));
	}

	/**
	 * Adds the next argument as an {@code Integer} with the given name and configured
	 * constraints.
	 *
	 * <p>
	 * Violations use {@code name} as the property name and the message ids of
	 * {@link IntegerConstraint}, for example {@code numeric.greaterThan}. A {@code null}
	 * value is a violation: the one of a constraint that rejects it, or else
	 * {@code object.notNull}.
	 * @param name the property name used in violation names and messages
	 * @param constraints function that configures the constraints
	 * @return a builder for the next argument
	 * @since 0.18.0
	 */
	public ReversibleArguments1ValidatorBuilder.Added<Integer, Integer> _integer(String name,
			Function<IntegerConstraint<Arguments1<Integer>>, IntegerConstraint<Arguments1<Integer>>> constraints) {
		return new ReversibleArguments1ValidatorBuilder.Added<>(ReversibleArgumentDefinition.value(name, Integer.class,
				UntypedConversions.toInteger(), IntegerValidatorBuilder.of(name, constraints).build()));
	}

	/**
	 * Adds the next argument as an {@code Integer} with the given name and no
	 * constraints.
	 *
	 * <p>
	 * Without constraints every value other than {@code null} is accepted. {@code name}
	 * is recorded as the property name of the argument.
	 * @param name the property name recorded for the argument
	 * @return a builder for the next argument
	 * @since 0.18.0
	 */
	public ReversibleArguments1ValidatorBuilder.Added<Integer, Integer> _integer(String name) {
		return this._integer(name, Function.identity());
	}

	/**
	 * Adds the next argument, validated as a {@code LocalDateTime} by the given value
	 * validator.
	 *
	 * <p>
	 * The validator defines both the validation and the result type of the argument, so
	 * {@code validator} also provides the argument name and its violations.
	 * @param <T> type of the value produced by {@code validator}
	 * @param validator value validator for the argument
	 * @return a builder for the next argument
	 * @since 0.18.0
	 */
	public <T extends @Nullable Object> ReversibleArguments1ValidatorBuilder.Added<LocalDateTime, T> _localDateTime(
			ReversibleValueValidator<LocalDateTime, T> validator) {
		return new ReversibleArguments1ValidatorBuilder.Added<>(ReversibleArgumentDefinition.value(LocalDateTime.class,
				UntypedConversions.toLocalDateTime(), validator));
	}

	/**
	 * Adds the next argument, validated by the given value validator that accepts
	 * {@code null}.
	 *
	 * <p>
	 * This is {@link #_localDateTime(ReversibleValueValidator)} for a validator that is
	 * known by its type to accept {@code null}: the returned builder offers
	 * {@code required()} and {@code rejectingNull()}, and no modifier that would accept
	 * {@code null} again.
	 * @param <T> type of the value produced by {@code validator}
	 * @param validator value validator for the argument, which accepts {@code null}
	 * @return a builder for the next argument
	 * @since 0.18.0
	 */
	public <T extends @Nullable Object> ReversibleArguments1ValidatorBuilder.AddedNullAccepting<LocalDateTime, T> _localDateTime(
			ReversibleValueValidator.NullAccepting<LocalDateTime, T> validator) {
		return new ReversibleArguments1ValidatorBuilder.AddedNullAccepting<>(ReversibleArgumentDefinition
			.value(LocalDateTime.class, UntypedConversions.toLocalDateTime(), validator));
	}

	/**
	 * Adds the next argument as a {@code LocalDateTime} with the given name and
	 * configured constraints.
	 *
	 * <p>
	 * Violations use {@code name} as the property name and the message ids of
	 * {@link LocalDateTimeConstraint}, for example {@code temporal.past}. A {@code null}
	 * value is a violation: the one of a constraint that rejects it, or else
	 * {@code object.notNull}.
	 * @param name the property name used in violation names and messages
	 * @param constraints function that configures the constraints
	 * @return a builder for the next argument
	 * @since 0.18.0
	 */
	public ReversibleArguments1ValidatorBuilder.Added<LocalDateTime, LocalDateTime> _localDateTime(String name,
			Function<LocalDateTimeConstraint<Arguments1<LocalDateTime>>, LocalDateTimeConstraint<Arguments1<LocalDateTime>>> constraints) {
		return new ReversibleArguments1ValidatorBuilder.Added<>(
				ReversibleArgumentDefinition.value(name, LocalDateTime.class, UntypedConversions.toLocalDateTime(),
						LocalDateTimeValidatorBuilder.of(name, constraints).build()));
	}

	/**
	 * Adds the next argument as a {@code LocalDateTime} with the given name and no
	 * constraints.
	 *
	 * <p>
	 * Without constraints every value other than {@code null} is accepted. {@code name}
	 * is recorded as the property name of the argument.
	 * @param name the property name recorded for the argument
	 * @return a builder for the next argument
	 * @since 0.18.0
	 */
	public ReversibleArguments1ValidatorBuilder.Added<LocalDateTime, LocalDateTime> _localDateTime(String name) {
		return this._localDateTime(name, Function.identity());
	}

	/**
	 * Adds the next argument, validated as a {@code LocalTime} by the given value
	 * validator.
	 *
	 * <p>
	 * The validator defines both the validation and the result type of the argument, so
	 * {@code validator} also provides the argument name and its violations.
	 * @param <T> type of the value produced by {@code validator}
	 * @param validator value validator for the argument
	 * @return a builder for the next argument
	 * @since 0.18.0
	 */
	public <T extends @Nullable Object> ReversibleArguments1ValidatorBuilder.Added<LocalTime, T> _localTime(
			ReversibleValueValidator<LocalTime, T> validator) {
		return new ReversibleArguments1ValidatorBuilder.Added<>(
				ReversibleArgumentDefinition.value(LocalTime.class, UntypedConversions.toLocalTime(), validator));
	}

	/**
	 * Adds the next argument, validated by the given value validator that accepts
	 * {@code null}.
	 *
	 * <p>
	 * This is {@link #_localTime(ReversibleValueValidator)} for a validator that is known
	 * by its type to accept {@code null}: the returned builder offers {@code required()}
	 * and {@code rejectingNull()}, and no modifier that would accept {@code null} again.
	 * @param <T> type of the value produced by {@code validator}
	 * @param validator value validator for the argument, which accepts {@code null}
	 * @return a builder for the next argument
	 * @since 0.18.0
	 */
	public <T extends @Nullable Object> ReversibleArguments1ValidatorBuilder.AddedNullAccepting<LocalTime, T> _localTime(
			ReversibleValueValidator.NullAccepting<LocalTime, T> validator) {
		return new ReversibleArguments1ValidatorBuilder.AddedNullAccepting<>(
				ReversibleArgumentDefinition.value(LocalTime.class, UntypedConversions.toLocalTime(), validator));
	}

	/**
	 * Adds the next argument as a {@code LocalTime} with the given name and configured
	 * constraints.
	 *
	 * <p>
	 * Violations use {@code name} as the property name and the message ids of
	 * {@link LocalTimeConstraint}, for example {@code temporal.past}. A {@code null}
	 * value is a violation: the one of a constraint that rejects it, or else
	 * {@code object.notNull}.
	 * @param name the property name used in violation names and messages
	 * @param constraints function that configures the constraints
	 * @return a builder for the next argument
	 * @since 0.18.0
	 */
	public ReversibleArguments1ValidatorBuilder.Added<LocalTime, LocalTime> _localTime(String name,
			Function<LocalTimeConstraint<Arguments1<LocalTime>>, LocalTimeConstraint<Arguments1<LocalTime>>> constraints) {
		return new ReversibleArguments1ValidatorBuilder.Added<>(
				ReversibleArgumentDefinition.value(name, LocalTime.class, UntypedConversions.toLocalTime(),
						LocalTimeValidatorBuilder.of(name, constraints).build()));
	}

	/**
	 * Adds the next argument as a {@code LocalTime} with the given name and no
	 * constraints.
	 *
	 * <p>
	 * Without constraints every value other than {@code null} is accepted. {@code name}
	 * is recorded as the property name of the argument.
	 * @param name the property name recorded for the argument
	 * @return a builder for the next argument
	 * @since 0.18.0
	 */
	public ReversibleArguments1ValidatorBuilder.Added<LocalTime, LocalTime> _localTime(String name) {
		return this._localTime(name, Function.identity());
	}

	/**
	 * Adds the next argument, validated as a {@code LocalDate} by the given value
	 * validator.
	 *
	 * <p>
	 * The validator defines both the validation and the result type of the argument, so
	 * {@code validator} also provides the argument name and its violations.
	 * @param <T> type of the value produced by {@code validator}
	 * @param validator value validator for the argument
	 * @return a builder for the next argument
	 * @since 0.18.0
	 */
	public <T extends @Nullable Object> ReversibleArguments1ValidatorBuilder.Added<LocalDate, T> _localDate(
			ReversibleValueValidator<LocalDate, T> validator) {
		return new ReversibleArguments1ValidatorBuilder.Added<>(
				ReversibleArgumentDefinition.value(LocalDate.class, UntypedConversions.toLocalDate(), validator));
	}

	/**
	 * Adds the next argument, validated by the given value validator that accepts
	 * {@code null}.
	 *
	 * <p>
	 * This is {@link #_localDate(ReversibleValueValidator)} for a validator that is known
	 * by its type to accept {@code null}: the returned builder offers {@code required()}
	 * and {@code rejectingNull()}, and no modifier that would accept {@code null} again.
	 * @param <T> type of the value produced by {@code validator}
	 * @param validator value validator for the argument, which accepts {@code null}
	 * @return a builder for the next argument
	 * @since 0.18.0
	 */
	public <T extends @Nullable Object> ReversibleArguments1ValidatorBuilder.AddedNullAccepting<LocalDate, T> _localDate(
			ReversibleValueValidator.NullAccepting<LocalDate, T> validator) {
		return new ReversibleArguments1ValidatorBuilder.AddedNullAccepting<>(
				ReversibleArgumentDefinition.value(LocalDate.class, UntypedConversions.toLocalDate(), validator));
	}

	/**
	 * Adds the next argument as a {@code LocalDate} with the given name and configured
	 * constraints.
	 *
	 * <p>
	 * Violations use {@code name} as the property name and the message ids of
	 * {@link LocalDateConstraint}, for example {@code temporal.past}. A {@code null}
	 * value is a violation: the one of a constraint that rejects it, or else
	 * {@code object.notNull}.
	 * @param name the property name used in violation names and messages
	 * @param constraints function that configures the constraints
	 * @return a builder for the next argument
	 * @since 0.18.0
	 */
	public ReversibleArguments1ValidatorBuilder.Added<LocalDate, LocalDate> _localDate(String name,
			Function<LocalDateConstraint<Arguments1<LocalDate>>, LocalDateConstraint<Arguments1<LocalDate>>> constraints) {
		return new ReversibleArguments1ValidatorBuilder.Added<>(
				ReversibleArgumentDefinition.value(name, LocalDate.class, UntypedConversions.toLocalDate(),
						LocalDateValidatorBuilder.of(name, constraints).build()));
	}

	/**
	 * Adds the next argument as a {@code LocalDate} with the given name and no
	 * constraints.
	 *
	 * <p>
	 * Without constraints every value other than {@code null} is accepted. {@code name}
	 * is recorded as the property name of the argument.
	 * @param name the property name recorded for the argument
	 * @return a builder for the next argument
	 * @since 0.18.0
	 */
	public ReversibleArguments1ValidatorBuilder.Added<LocalDate, LocalDate> _localDate(String name) {
		return this._localDate(name, Function.identity());
	}

	/**
	 * Adds the next argument, validated as a {@code Long} by the given value validator.
	 *
	 * <p>
	 * The validator defines both the validation and the result type of the argument, so
	 * {@code validator} also provides the argument name and its violations.
	 * @param <T> type of the value produced by {@code validator}
	 * @param validator value validator for the argument
	 * @return a builder for the next argument
	 * @since 0.18.0
	 */
	public <T extends @Nullable Object> ReversibleArguments1ValidatorBuilder.Added<Long, T> _long(
			ReversibleValueValidator<Long, T> validator) {
		return new ReversibleArguments1ValidatorBuilder.Added<>(
				ReversibleArgumentDefinition.value(Long.class, UntypedConversions.toLong(), validator));
	}

	/**
	 * Adds the next argument, validated by the given value validator that accepts
	 * {@code null}.
	 *
	 * <p>
	 * This is {@link #_long(ReversibleValueValidator)} for a validator that is known by
	 * its type to accept {@code null}: the returned builder offers {@code required()} and
	 * {@code rejectingNull()}, and no modifier that would accept {@code null} again.
	 * @param <T> type of the value produced by {@code validator}
	 * @param validator value validator for the argument, which accepts {@code null}
	 * @return a builder for the next argument
	 * @since 0.18.0
	 */
	public <T extends @Nullable Object> ReversibleArguments1ValidatorBuilder.AddedNullAccepting<Long, T> _long(
			ReversibleValueValidator.NullAccepting<Long, T> validator) {
		return new ReversibleArguments1ValidatorBuilder.AddedNullAccepting<>(
				ReversibleArgumentDefinition.value(Long.class, UntypedConversions.toLong(), validator));
	}

	/**
	 * Adds the next argument as a {@code Long} with the given name and configured
	 * constraints.
	 *
	 * <p>
	 * Violations use {@code name} as the property name and the message ids of
	 * {@link LongConstraint}, for example {@code numeric.greaterThan}. A {@code null}
	 * value is a violation: the one of a constraint that rejects it, or else
	 * {@code object.notNull}.
	 * @param name the property name used in violation names and messages
	 * @param constraints function that configures the constraints
	 * @return a builder for the next argument
	 * @since 0.18.0
	 */
	public ReversibleArguments1ValidatorBuilder.Added<Long, Long> _long(String name,
			Function<LongConstraint<Arguments1<Long>>, LongConstraint<Arguments1<Long>>> constraints) {
		return new ReversibleArguments1ValidatorBuilder.Added<>(ReversibleArgumentDefinition.value(name, Long.class,
				UntypedConversions.toLong(), LongValidatorBuilder.of(name, constraints).build()));
	}

	/**
	 * Adds the next argument as a {@code Long} with the given name and no constraints.
	 *
	 * <p>
	 * Without constraints every value other than {@code null} is accepted. {@code name}
	 * is recorded as the property name of the argument.
	 * @param name the property name recorded for the argument
	 * @return a builder for the next argument
	 * @since 0.18.0
	 */
	public ReversibleArguments1ValidatorBuilder.Added<Long, Long> _long(String name) {
		return this._long(name, Function.identity());
	}

	/**
	 * Adds the next argument, validated as an object by the given value validator.
	 *
	 * <p>
	 * The validator defines both the validation and the result type of the argument, so
	 * {@code validator} also provides the argument name and its violations.
	 * @param <T1> type of the value validated by {@code validator}
	 * @param <T2> type of the value produced by {@code validator}
	 * @param validator value validator for the argument
	 * @return a builder for the next argument
	 * @since 0.18.0
	 */
	public <T1, T2 extends @Nullable Object> ReversibleArguments1ValidatorBuilder.Added<T1, T2> _object(
			ReversibleValueValidator<T1, T2> validator) {
		return new ReversibleArguments1ValidatorBuilder.Added<>(
				ReversibleArgumentDefinition.value(Object.class, validator));
	}

	/**
	 * Adds the next argument, validated by the given value validator that accepts
	 * {@code null}.
	 *
	 * <p>
	 * This is {@link #_object(ReversibleValueValidator)} for a validator that is known by
	 * its type to accept {@code null}: the returned builder offers {@code required()} and
	 * {@code rejectingNull()}, and no modifier that would accept {@code null} again.
	 * @param <T1> type of the value validated by {@code validator}
	 * @param <T2> type of the value produced by {@code validator}
	 * @param validator value validator for the argument, which accepts {@code null}
	 * @return a builder for the next argument
	 * @since 0.18.0
	 */
	public <T1, T2 extends @Nullable Object> ReversibleArguments1ValidatorBuilder.AddedNullAccepting<T1, T2> _object(
			ReversibleValueValidator.NullAccepting<T1, T2> validator) {
		return new ReversibleArguments1ValidatorBuilder.AddedNullAccepting<>(
				ReversibleArgumentDefinition.value(Object.class, validator));
	}

	/**
	 * Adds the next argument as an object of the given type with the given name and
	 * configured constraints.
	 *
	 * <p>
	 * The argument knows its type, so {@code fromMap} can read it: the value in the map
	 * must be an instance of the type or represent it. Give {@code Object.class} to take
	 * any value as it is. A type that has no class literal, such as {@code List<String>},
	 * is added with a value validator:
	 * {@code _object(Yavi.<List<String>>_object(name, constraints))}.
	 * @param <T> type of the argument
	 * @param name the property name used in violation names and messages
	 * @param type the type of the argument
	 * @param constraints function that configures the constraints
	 * @return a builder for the next argument
	 * @since 0.18.0
	 */
	public <T> ReversibleArguments1ValidatorBuilder.Added<T, T> _object(String name, Class<T> type,
			Function<ObjectConstraint<Arguments1<T>, T>, ObjectConstraint<Arguments1<T>, T>> constraints) {
		return new ReversibleArguments1ValidatorBuilder.Added<>(ReversibleArgumentDefinition.value(name, type,
				ObjectValidatorBuilder.of(name, type, constraints).build()));
	}

	/**
	 * Adds the next argument as an object of the given type with the given name and no
	 * constraints.
	 *
	 * <p>
	 * Without constraints every value other than {@code null} is accepted.
	 * @param <T> type of the argument
	 * @param name the property name recorded for the argument
	 * @param type the type of the argument
	 * @return a builder for the next argument
	 * @since 0.18.0
	 * @see #_object(String, Class, Function)
	 */
	public <T> ReversibleArguments1ValidatorBuilder.Added<T, T> _object(String name, Class<T> type) {
		return this._object(name, type, Function.identity());
	}

	/**
	 * Adds the next argument, validated as an {@code OffsetDateTime} by the given value
	 * validator.
	 *
	 * <p>
	 * The validator defines both the validation and the result type of the argument, so
	 * {@code validator} also provides the argument name and its violations.
	 * @param <T> type of the value produced by {@code validator}
	 * @param validator value validator for the argument
	 * @return a builder for the next argument
	 * @since 0.18.0
	 */
	public <T extends @Nullable Object> ReversibleArguments1ValidatorBuilder.Added<OffsetDateTime, T> _offsetDateTime(
			ReversibleValueValidator<OffsetDateTime, T> validator) {
		return new ReversibleArguments1ValidatorBuilder.Added<>(ReversibleArgumentDefinition.value(OffsetDateTime.class,
				UntypedConversions.toOffsetDateTime(), validator));
	}

	/**
	 * Adds the next argument, validated by the given value validator that accepts
	 * {@code null}.
	 *
	 * <p>
	 * This is {@link #_offsetDateTime(ReversibleValueValidator)} for a validator that is
	 * known by its type to accept {@code null}: the returned builder offers
	 * {@code required()} and {@code rejectingNull()}, and no modifier that would accept
	 * {@code null} again.
	 * @param <T> type of the value produced by {@code validator}
	 * @param validator value validator for the argument, which accepts {@code null}
	 * @return a builder for the next argument
	 * @since 0.18.0
	 */
	public <T extends @Nullable Object> ReversibleArguments1ValidatorBuilder.AddedNullAccepting<OffsetDateTime, T> _offsetDateTime(
			ReversibleValueValidator.NullAccepting<OffsetDateTime, T> validator) {
		return new ReversibleArguments1ValidatorBuilder.AddedNullAccepting<>(ReversibleArgumentDefinition
			.value(OffsetDateTime.class, UntypedConversions.toOffsetDateTime(), validator));
	}

	/**
	 * Adds the next argument as an {@code OffsetDateTime} with the given name and
	 * configured constraints.
	 *
	 * <p>
	 * Violations use {@code name} as the property name and the message ids of
	 * {@link OffsetDateTimeConstraint}, for example {@code temporal.past}. A {@code null}
	 * value is a violation: the one of a constraint that rejects it, or else
	 * {@code object.notNull}.
	 * @param name the property name used in violation names and messages
	 * @param constraints function that configures the constraints
	 * @return a builder for the next argument
	 * @since 0.18.0
	 */
	public ReversibleArguments1ValidatorBuilder.Added<OffsetDateTime, OffsetDateTime> _offsetDateTime(String name,
			Function<OffsetDateTimeConstraint<Arguments1<OffsetDateTime>>, OffsetDateTimeConstraint<Arguments1<OffsetDateTime>>> constraints) {
		return new ReversibleArguments1ValidatorBuilder.Added<>(
				ReversibleArgumentDefinition.value(name, OffsetDateTime.class, UntypedConversions.toOffsetDateTime(),
						OffsetDateTimeValidatorBuilder.of(name, constraints).build()));
	}

	/**
	 * Adds the next argument as an {@code OffsetDateTime} with the given name and no
	 * constraints.
	 *
	 * <p>
	 * Without constraints every value other than {@code null} is accepted. {@code name}
	 * is recorded as the property name of the argument.
	 * @param name the property name recorded for the argument
	 * @return a builder for the next argument
	 * @since 0.18.0
	 */
	public ReversibleArguments1ValidatorBuilder.Added<OffsetDateTime, OffsetDateTime> _offsetDateTime(String name) {
		return this._offsetDateTime(name, Function.identity());
	}

	/**
	 * Adds the next argument, validated as a {@code Short} by the given value validator.
	 *
	 * <p>
	 * The validator defines both the validation and the result type of the argument, so
	 * {@code validator} also provides the argument name and its violations.
	 * @param <T> type of the value produced by {@code validator}
	 * @param validator value validator for the argument
	 * @return a builder for the next argument
	 * @since 0.18.0
	 */
	public <T extends @Nullable Object> ReversibleArguments1ValidatorBuilder.Added<Short, T> _short(
			ReversibleValueValidator<Short, T> validator) {
		return new ReversibleArguments1ValidatorBuilder.Added<>(
				ReversibleArgumentDefinition.value(Short.class, UntypedConversions.toShort(), validator));
	}

	/**
	 * Adds the next argument, validated by the given value validator that accepts
	 * {@code null}.
	 *
	 * <p>
	 * This is {@link #_short(ReversibleValueValidator)} for a validator that is known by
	 * its type to accept {@code null}: the returned builder offers {@code required()} and
	 * {@code rejectingNull()}, and no modifier that would accept {@code null} again.
	 * @param <T> type of the value produced by {@code validator}
	 * @param validator value validator for the argument, which accepts {@code null}
	 * @return a builder for the next argument
	 * @since 0.18.0
	 */
	public <T extends @Nullable Object> ReversibleArguments1ValidatorBuilder.AddedNullAccepting<Short, T> _short(
			ReversibleValueValidator.NullAccepting<Short, T> validator) {
		return new ReversibleArguments1ValidatorBuilder.AddedNullAccepting<>(
				ReversibleArgumentDefinition.value(Short.class, UntypedConversions.toShort(), validator));
	}

	/**
	 * Adds the next argument as a {@code Short} with the given name and configured
	 * constraints.
	 *
	 * <p>
	 * Violations use {@code name} as the property name and the message ids of
	 * {@link ShortConstraint}, for example {@code numeric.greaterThan}. A {@code null}
	 * value is a violation: the one of a constraint that rejects it, or else
	 * {@code object.notNull}.
	 * @param name the property name used in violation names and messages
	 * @param constraints function that configures the constraints
	 * @return a builder for the next argument
	 * @since 0.18.0
	 */
	public ReversibleArguments1ValidatorBuilder.Added<Short, Short> _short(String name,
			Function<ShortConstraint<Arguments1<Short>>, ShortConstraint<Arguments1<Short>>> constraints) {
		return new ReversibleArguments1ValidatorBuilder.Added<>(ReversibleArgumentDefinition.value(name, Short.class,
				UntypedConversions.toShort(), ShortValidatorBuilder.of(name, constraints).build()));
	}

	/**
	 * Adds the next argument as a {@code Short} with the given name and no constraints.
	 *
	 * <p>
	 * Without constraints every value other than {@code null} is accepted. {@code name}
	 * is recorded as the property name of the argument.
	 * @param name the property name recorded for the argument
	 * @return a builder for the next argument
	 * @since 0.18.0
	 */
	public ReversibleArguments1ValidatorBuilder.Added<Short, Short> _short(String name) {
		return this._short(name, Function.identity());
	}

	/**
	 * Adds the next argument, validated as a {@code String} by the given value validator.
	 *
	 * <p>
	 * The validator defines both the validation and the result type of the argument, so
	 * {@code validator} also provides the argument name and its violations.
	 * @param <T> type of the value produced by {@code validator}
	 * @param validator value validator for the argument
	 * @return a builder for the next argument
	 * @since 0.18.0
	 */
	public <T extends @Nullable Object> ReversibleArguments1ValidatorBuilder.Added<String, T> _string(
			ReversibleValueValidator<String, T> validator) {
		return new ReversibleArguments1ValidatorBuilder.Added<>(ReversibleArgumentDefinition.value(String.class,
				UntypedConversions.instanceOf(String.class), validator));
	}

	/**
	 * Adds the next argument, validated by the given value validator that accepts
	 * {@code null}.
	 *
	 * <p>
	 * This is {@link #_string(ReversibleValueValidator)} for a validator that is known by
	 * its type to accept {@code null}: the returned builder offers {@code required()} and
	 * {@code rejectingNull()}, and no modifier that would accept {@code null} again.
	 * @param <T> type of the value produced by {@code validator}
	 * @param validator value validator for the argument, which accepts {@code null}
	 * @return a builder for the next argument
	 * @since 0.18.0
	 */
	public <T extends @Nullable Object> ReversibleArguments1ValidatorBuilder.AddedNullAccepting<String, T> _string(
			ReversibleValueValidator.NullAccepting<String, T> validator) {
		return new ReversibleArguments1ValidatorBuilder.AddedNullAccepting<>(ReversibleArgumentDefinition
			.value(String.class, UntypedConversions.instanceOf(String.class), validator));
	}

	/**
	 * Adds the next argument as a {@code String} with the given name and configured
	 * constraints.
	 *
	 * <p>
	 * Violations use {@code name} as the property name and the message ids of
	 * {@link CharSequenceConstraint}, for example {@code charSequence.notBlank}. A
	 * {@code null} value is a violation: the one of a constraint that rejects it, or else
	 * {@code object.notNull}.
	 *
	 * <p>
	 * The value can be transformed before it is constrained with the transforms of
	 * {@link StringValueConstraint}, for example
	 * {@code c -> c.trim().toLowerCase().notBlank().email()}. The constraints and the
	 * validated value of the argument see the transformed value.
	 * @param name the property name used in violation names and messages
	 * @param constraints function that configures the transforms and the constraints
	 * @return a builder for the next argument
	 * @since 0.18.0
	 */
	public ReversibleArguments1ValidatorBuilder.Added<String, String> _string(String name,
			Function<? super StringValueConstraint<Arguments1<String>>, ? extends CharSequenceConstraint<Arguments1<String>, String>> constraints) {
		return new ReversibleArguments1ValidatorBuilder.Added<>(ReversibleArgumentDefinition.value(name, String.class,
				UntypedConversions.instanceOf(String.class), StringValidatorBuilder.of(name, constraints).build()));
	}

	/**
	 * Adds the next argument as a {@code String} with the given name and no constraints.
	 *
	 * <p>
	 * Without constraints every value other than {@code null} is accepted. {@code name}
	 * is recorded as the property name of the argument.
	 * @param name the property name recorded for the argument
	 * @return a builder for the next argument
	 * @since 0.18.0
	 */
	public ReversibleArguments1ValidatorBuilder.Added<String, String> _string(String name) {
		return this._string(name, Function.identity());
	}

	/**
	 * Adds the next argument, validated as a {@code YearMonth} by the given value
	 * validator.
	 *
	 * <p>
	 * The validator defines both the validation and the result type of the argument, so
	 * {@code validator} also provides the argument name and its violations.
	 * @param <T> type of the value produced by {@code validator}
	 * @param validator value validator for the argument
	 * @return a builder for the next argument
	 * @since 0.18.0
	 */
	public <T extends @Nullable Object> ReversibleArguments1ValidatorBuilder.Added<YearMonth, T> _yearMonth(
			ReversibleValueValidator<YearMonth, T> validator) {
		return new ReversibleArguments1ValidatorBuilder.Added<>(
				ReversibleArgumentDefinition.value(YearMonth.class, UntypedConversions.toYearMonth(), validator));
	}

	/**
	 * Adds the next argument, validated by the given value validator that accepts
	 * {@code null}.
	 *
	 * <p>
	 * This is {@link #_yearMonth(ReversibleValueValidator)} for a validator that is known
	 * by its type to accept {@code null}: the returned builder offers {@code required()}
	 * and {@code rejectingNull()}, and no modifier that would accept {@code null} again.
	 * @param <T> type of the value produced by {@code validator}
	 * @param validator value validator for the argument, which accepts {@code null}
	 * @return a builder for the next argument
	 * @since 0.18.0
	 */
	public <T extends @Nullable Object> ReversibleArguments1ValidatorBuilder.AddedNullAccepting<YearMonth, T> _yearMonth(
			ReversibleValueValidator.NullAccepting<YearMonth, T> validator) {
		return new ReversibleArguments1ValidatorBuilder.AddedNullAccepting<>(
				ReversibleArgumentDefinition.value(YearMonth.class, UntypedConversions.toYearMonth(), validator));
	}

	/**
	 * Adds the next argument as a {@code YearMonth} with the given name and configured
	 * constraints.
	 *
	 * <p>
	 * Violations use {@code name} as the property name and the message ids of
	 * {@link YearMonthConstraint}, for example {@code temporal.past}. A {@code null}
	 * value is a violation: the one of a constraint that rejects it, or else
	 * {@code object.notNull}.
	 * @param name the property name used in violation names and messages
	 * @param constraints function that configures the constraints
	 * @return a builder for the next argument
	 * @since 0.18.0
	 */
	public ReversibleArguments1ValidatorBuilder.Added<YearMonth, YearMonth> _yearMonth(String name,
			Function<YearMonthConstraint<Arguments1<YearMonth>>, YearMonthConstraint<Arguments1<YearMonth>>> constraints) {
		return new ReversibleArguments1ValidatorBuilder.Added<>(
				ReversibleArgumentDefinition.value(name, YearMonth.class, UntypedConversions.toYearMonth(),
						YearMonthValidatorBuilder.of(name, constraints).build()));
	}

	/**
	 * Adds the next argument as a {@code YearMonth} with the given name and no
	 * constraints.
	 *
	 * <p>
	 * Without constraints every value other than {@code null} is accepted. {@code name}
	 * is recorded as the property name of the argument.
	 * @param name the property name recorded for the argument
	 * @return a builder for the next argument
	 * @since 0.18.0
	 */
	public ReversibleArguments1ValidatorBuilder.Added<YearMonth, YearMonth> _yearMonth(String name) {
		return this._yearMonth(name, Function.identity());
	}

	/**
	 * Adds the next argument, validated as a {@code Year} by the given value validator.
	 *
	 * <p>
	 * The validator defines both the validation and the result type of the argument, so
	 * {@code validator} also provides the argument name and its violations.
	 * @param <T> type of the value produced by {@code validator}
	 * @param validator value validator for the argument
	 * @return a builder for the next argument
	 * @since 0.18.0
	 */
	public <T extends @Nullable Object> ReversibleArguments1ValidatorBuilder.Added<Year, T> _year(
			ReversibleValueValidator<Year, T> validator) {
		return new ReversibleArguments1ValidatorBuilder.Added<>(
				ReversibleArgumentDefinition.value(Year.class, UntypedConversions.toYear(), validator));
	}

	/**
	 * Adds the next argument, validated by the given value validator that accepts
	 * {@code null}.
	 *
	 * <p>
	 * This is {@link #_year(ReversibleValueValidator)} for a validator that is known by
	 * its type to accept {@code null}: the returned builder offers {@code required()} and
	 * {@code rejectingNull()}, and no modifier that would accept {@code null} again.
	 * @param <T> type of the value produced by {@code validator}
	 * @param validator value validator for the argument, which accepts {@code null}
	 * @return a builder for the next argument
	 * @since 0.18.0
	 */
	public <T extends @Nullable Object> ReversibleArguments1ValidatorBuilder.AddedNullAccepting<Year, T> _year(
			ReversibleValueValidator.NullAccepting<Year, T> validator) {
		return new ReversibleArguments1ValidatorBuilder.AddedNullAccepting<>(
				ReversibleArgumentDefinition.value(Year.class, UntypedConversions.toYear(), validator));
	}

	/**
	 * Adds the next argument as a {@code Year} with the given name and configured
	 * constraints.
	 *
	 * <p>
	 * Violations use {@code name} as the property name and the message ids of
	 * {@link YearConstraint}, for example {@code temporal.past}. A {@code null} value is
	 * a violation: the one of a constraint that rejects it, or else
	 * {@code object.notNull}.
	 * @param name the property name used in violation names and messages
	 * @param constraints function that configures the constraints
	 * @return a builder for the next argument
	 * @since 0.18.0
	 */
	public ReversibleArguments1ValidatorBuilder.Added<Year, Year> _year(String name,
			Function<YearConstraint<Arguments1<Year>>, YearConstraint<Arguments1<Year>>> constraints) {
		return new ReversibleArguments1ValidatorBuilder.Added<>(ReversibleArgumentDefinition.value(name, Year.class,
				UntypedConversions.toYear(), YearValidatorBuilder.of(name, constraints).build()));
	}

	/**
	 * Adds the next argument as a {@code Year} with the given name and no constraints.
	 *
	 * <p>
	 * Without constraints every value other than {@code null} is accepted. {@code name}
	 * is recorded as the property name of the argument.
	 * @param name the property name recorded for the argument
	 * @return a builder for the next argument
	 * @since 0.18.0
	 */
	public ReversibleArguments1ValidatorBuilder.Added<Year, Year> _year(String name) {
		return this._year(name, Function.identity());
	}

	/**
	 * Adds the next argument, validated as a {@code ZonedDateTime} by the given value
	 * validator.
	 *
	 * <p>
	 * The validator defines both the validation and the result type of the argument, so
	 * {@code validator} also provides the argument name and its violations.
	 * @param <T> type of the value produced by {@code validator}
	 * @param validator value validator for the argument
	 * @return a builder for the next argument
	 * @since 0.18.0
	 */
	public <T extends @Nullable Object> ReversibleArguments1ValidatorBuilder.Added<ZonedDateTime, T> _zonedDateTime(
			ReversibleValueValidator<ZonedDateTime, T> validator) {
		return new ReversibleArguments1ValidatorBuilder.Added<>(ReversibleArgumentDefinition.value(ZonedDateTime.class,
				UntypedConversions.toZonedDateTime(), validator));
	}

	/**
	 * Adds the next argument, validated by the given value validator that accepts
	 * {@code null}.
	 *
	 * <p>
	 * This is {@link #_zonedDateTime(ReversibleValueValidator)} for a validator that is
	 * known by its type to accept {@code null}: the returned builder offers
	 * {@code required()} and {@code rejectingNull()}, and no modifier that would accept
	 * {@code null} again.
	 * @param <T> type of the value produced by {@code validator}
	 * @param validator value validator for the argument, which accepts {@code null}
	 * @return a builder for the next argument
	 * @since 0.18.0
	 */
	public <T extends @Nullable Object> ReversibleArguments1ValidatorBuilder.AddedNullAccepting<ZonedDateTime, T> _zonedDateTime(
			ReversibleValueValidator.NullAccepting<ZonedDateTime, T> validator) {
		return new ReversibleArguments1ValidatorBuilder.AddedNullAccepting<>(ReversibleArgumentDefinition
			.value(ZonedDateTime.class, UntypedConversions.toZonedDateTime(), validator));
	}

	/**
	 * Adds the next argument as a {@code ZonedDateTime} with the given name and
	 * configured constraints.
	 *
	 * <p>
	 * Violations use {@code name} as the property name and the message ids of
	 * {@link ZonedDateTimeConstraint}, for example {@code temporal.past}. A {@code null}
	 * value is a violation: the one of a constraint that rejects it, or else
	 * {@code object.notNull}.
	 * @param name the property name used in violation names and messages
	 * @param constraints function that configures the constraints
	 * @return a builder for the next argument
	 * @since 0.18.0
	 */
	public ReversibleArguments1ValidatorBuilder.Added<ZonedDateTime, ZonedDateTime> _zonedDateTime(String name,
			Function<ZonedDateTimeConstraint<Arguments1<ZonedDateTime>>, ZonedDateTimeConstraint<Arguments1<ZonedDateTime>>> constraints) {
		return new ReversibleArguments1ValidatorBuilder.Added<>(
				ReversibleArgumentDefinition.value(name, ZonedDateTime.class, UntypedConversions.toZonedDateTime(),
						ZonedDateTimeValidatorBuilder.of(name, constraints).build()));
	}

	/**
	 * Adds the next argument as a {@code ZonedDateTime} with the given name and no
	 * constraints.
	 *
	 * <p>
	 * Without constraints every value other than {@code null} is accepted. {@code name}
	 * is recorded as the property name of the argument.
	 * @param name the property name recorded for the argument
	 * @return a builder for the next argument
	 * @since 0.18.0
	 */
	public ReversibleArguments1ValidatorBuilder.Added<ZonedDateTime, ZonedDateTime> _zonedDateTime(String name) {
		return this._zonedDateTime(name, Function.identity());
	}

	/**
	 * Adds the next argument as a nested object with the given name, validated by the
	 * given value validator.
	 *
	 * <p>
	 * The violations of {@code validator} are located under {@code name}: a violation
	 * named {@code street} is reported as {@code name.street} with the corresponding
	 * {@link am.ik.yavi.core.ConstraintViolation#path() path}. The validator of a single
	 * value is used under {@code name} instead of the name it was built with, as
	 * {@link ValueValidator#named(String)} states, so that the rule of a value is defined
	 * once: {@code _object("backupEmail", emailValidator)}. A {@code null} value is
	 * rejected with {@code object.notNull} unless {@code optional()}, {@code nullable()}
	 * or {@code defaultValue} is applied to the argument, or to {@code validator} itself.
	 * @param <T1> type of the value validated by {@code validator}
	 * @param <T2> type of the value produced by {@code validator}
	 * @param name the property name that prefixes the violations of {@code validator}
	 * @param validator value validator for the nested object
	 * @return a builder for the next argument
	 * @since 0.18.0
	 */
	public <T1, T2 extends @Nullable Object> ReversibleArguments1ValidatorBuilder.Added<T1, T2> _object(String name,
			ReversibleValueValidator<T1, T2> validator) {
		return new ReversibleArguments1ValidatorBuilder.Added<>(ReversibleArgumentDefinition.object(name, validator));
	}

	/**
	 * Adds the next argument as a nested object with the given name, validated by the
	 * given value validator that accepts {@code null}.
	 *
	 * <p>
	 * This is {@link #_object(String, ReversibleValueValidator)} for a validator that is
	 * known by its type to accept {@code null}: {@code null} is given to
	 * {@code validator}, which decides what it produces, and the violations of any other
	 * value are located under {@code name}. The returned builder offers
	 * {@code required()} and {@code rejectingNull()}, and no modifier that would accept
	 * {@code null} again.
	 *
	 * <pre>{@code
	 * ._object("address", addressValidator.nullable())
	 * }</pre>
	 * @param <T1> type of the value validated by {@code validator}
	 * @param <T2> type of the value produced by {@code validator}
	 * @param name the property name that prefixes the violations of {@code validator}
	 * @param validator value validator for the nested object, which accepts {@code null}
	 * @return a builder for the next argument
	 * @since 0.18.0
	 */
	public <T1, T2 extends @Nullable Object> ReversibleArguments1ValidatorBuilder.AddedNullAccepting<T1, T2> _object(
			String name, ReversibleValueValidator.NullAccepting<T1, T2> validator) {
		return new ReversibleArguments1ValidatorBuilder.AddedNullAccepting<>(
				ReversibleArgumentDefinition.object(name, validator));
	}

	/**
	 * Adds the next argument as a property named by the given constraint metadata and
	 * validated by the given value validator.
	 *
	 * <p>
	 * The name of the argument is {@link ConstraintMeta#name()} of {@code meta}, which is
	 * the key that {@code fromMap} reads and the name of its violations. {@code meta}
	 * must name one property: a composed path that names several properties is rejected
	 * with {@link IllegalArgumentException}, because a schema property is a flat key of
	 * the input map. Define the parent object with {@code _object(...)} and the property
	 * in its validator instead. The type of {@code meta} is checked against the type of
	 * the value produced by {@code validator}: a validator whose validated value has
	 * another type does not compile. The violations of {@code validator} are located
	 * under the name, as they are with
	 * {@link #_object(String, ReversibleValueValidator)}. A {@code null} value is
	 * rejected with {@code object.notNull} unless {@code optional()}, {@code nullable()}
	 * or {@code defaultValue} is applied to the argument, or to {@code validator} itself.
	 * @param <T1> type of the value validated by {@code validator}
	 * @param <T2> type of the value produced by {@code validator}
	 * @param meta constraint metadata of the property
	 * @param validator value validator for the property
	 * @return a builder for the next argument
	 * @since 0.19.0
	 */
	public <T1, T2 extends @Nullable Object> ReversibleArguments1ValidatorBuilder.Added<T1, T2> _property(
			ConstraintMeta<?, ? extends T2> meta, ReversibleValueValidator<T1, T2> validator) {
		return new ReversibleArguments1ValidatorBuilder.Added<>(
				ReversibleArgumentDefinition.object(ArgumentDefinition.propertyName(meta), validator));
	}

	/**
	 * Adds the next argument as a property named by the given constraint metadata and
	 * validated by the given value validator that accepts {@code null}.
	 *
	 * <p>
	 * {@code meta} must name one property, as
	 * {@link #_property(ConstraintMeta, ReversibleValueValidator)} states. This is
	 * {@link #_property(ConstraintMeta, ReversibleValueValidator)} for a validator that
	 * is known by its type to accept {@code null}: the returned builder offers
	 * {@code required()} and {@code rejectingNull()}, and no modifier that would accept
	 * {@code null} again.
	 * @param <T1> type of the value validated by {@code validator}
	 * @param <T2> type of the value produced by {@code validator}
	 * @param meta constraint metadata of the property
	 * @param validator value validator for the property, which accepts {@code null}
	 * @return a builder for the next argument
	 * @since 0.19.0
	 */
	public <T1, T2 extends @Nullable Object> ReversibleArguments1ValidatorBuilder.AddedNullAccepting<T1, T2> _property(
			ConstraintMeta<?, ? extends T2> meta, ReversibleValueValidator.NullAccepting<T1, T2> validator) {
		return new ReversibleArguments1ValidatorBuilder.AddedNullAccepting<>(
				ReversibleArgumentDefinition.object(ArgumentDefinition.propertyName(meta), validator));
	}

	/**
	 * Adds the next argument as a {@code List} with the given name whose elements are
	 * validated by the given value validator.
	 *
	 * <p>
	 * Every element is validated and the violations of all elements are accumulated. The
	 * violations of the element at position {@code i} are located under {@code name[i]}:
	 * a violation named {@code street} is reported as {@code name[i].street}, and one
	 * with an empty name on the element itself as {@code name[i]}. A {@code null} list is
	 * rejected with {@code object.notNull} unless {@code optional()}, {@code nullable()}
	 * or {@code defaultValue} is applied to the argument.
	 * @param <E> type of the elements validated by {@code elementValidator}
	 * @param <T> type of the values produced by {@code elementValidator}
	 * @param name the property name that prefixes the violations of the elements
	 * @param elementValidator value validator for each element
	 * @return a builder for the next argument, which can be told to read the list from
	 * text with {@code splitBy}
	 * @since 0.18.0
	 */
	public <E, T extends @Nullable Object> ReversibleArguments1ValidatorBuilder.KeyedList<E, T> _list(String name,
			ReversibleValueValidator<E, T> elementValidator) {
		return new ReversibleArguments1ValidatorBuilder.KeyedList<>(
				ReversibleArgumentDefinition.list(name, elementValidator, ContainerConstraints.none()));
	}

	/**
	 * Adds the next argument as a {@code List} with the given name whose elements are
	 * validated by the given value validator and which satisfies the given constraints.
	 *
	 * <p>
	 * The elements are validated like {@link #_list(String, ReversibleValueValidator)}
	 * does. The constraints are checked on the list of the validated elements, only when
	 * every element is valid, and their violations are reported on {@code name}.
	 *
	 * <pre>{@code
	 * ._list("tags", Yavi._string(c -> c.trim().notBlank()), c -> c.notEmpty().lessThanOrEqual(10).unique())
	 * }</pre>
	 * @param <E> type of the elements validated by {@code elementValidator}
	 * @param <T> type of the values produced by {@code elementValidator}
	 * @param name the property name of the list
	 * @param elementValidator value validator for each element
	 * @param constraints function that configures the constraints of the list
	 * @return a builder for the next argument, which can be told to read the list from
	 * text with {@code splitBy}
	 * @since 0.18.0
	 */
	public <E, T extends @Nullable Object> ReversibleArguments1ValidatorBuilder.KeyedList<E, T> _list(String name,
			ReversibleValueValidator<E, T> elementValidator,
			Function<CollectionConstraint<Arguments1<List<T>>, List<T>, T>, CollectionConstraint<Arguments1<List<T>>, List<T>, T>> constraints) {
		return new ReversibleArguments1ValidatorBuilder.KeyedList<>(
				ReversibleArgumentDefinition.list(name, elementValidator, ContainerConstraints.ofList(constraints)));
	}

	/**
	 * Adds the next argument as a {@code Map} with the given name whose values are
	 * validated by the given value validator.
	 *
	 * <p>
	 * Every value is validated and the violations of all values are accumulated. The
	 * violations of the value for the key {@code key} are located under {@code name.key};
	 * give {@code valueValidator} an empty name to report a violation on the value
	 * itself. A {@code null} map is rejected with {@code object.notNull} unless
	 * {@code optional()}, {@code nullable()} or {@code defaultValue} is applied to the
	 * argument.
	 * @param <V> type of the values validated by {@code valueValidator}
	 * @param <T> type of the values produced by {@code valueValidator}
	 * @param name the property name that prefixes the violations of the values
	 * @param valueValidator value validator for each value
	 * @return a builder for the next argument
	 * @since 0.18.0
	 */
	public <V, T extends @Nullable Object> ReversibleArguments1ValidatorBuilder.Added<Map<String, ? extends @Nullable V>, Map<String, T>> _map(
			String name, ReversibleValueValidator<V, T> valueValidator) {
		return new ReversibleArguments1ValidatorBuilder.Added<>(
				ReversibleArgumentDefinition.map(name, valueValidator, ContainerConstraints.none()));
	}

	/**
	 * Adds the next argument as a {@code Map} with the given name whose values are
	 * validated by the given value validator and which satisfies the given constraints.
	 *
	 * <p>
	 * The values are validated like {@link #_map(String, ReversibleValueValidator)} does.
	 * The constraints are checked on the map of the validated values, only when every
	 * value is valid, and their violations are reported on {@code name}.
	 *
	 * <pre>{@code
	 * ._map("prices", Yavi._bigDecimal(c -> c.positive()), c -> c.notEmpty())
	 * }</pre>
	 * @param <V> type of the values validated by {@code valueValidator}
	 * @param <T> type of the values produced by {@code valueValidator}
	 * @param name the property name of the map
	 * @param valueValidator value validator for each value
	 * @param constraints function that configures the constraints of the map
	 * @return a builder for the next argument
	 * @since 0.18.0
	 */
	public <V, T extends @Nullable Object> ReversibleArguments1ValidatorBuilder.Added<Map<String, ? extends @Nullable V>, Map<String, T>> _map(
			String name, ReversibleValueValidator<V, T> valueValidator,
			Function<MapConstraint<Arguments1<Map<String, T>>, String, T>, MapConstraint<Arguments1<Map<String, T>>, String, T>> constraints) {
		return new ReversibleArguments1ValidatorBuilder.Added<>(
				ReversibleArgumentDefinition.map(name, valueValidator, ContainerConstraints.ofMap(constraints)));
	}

	/**
	 * Adds the next argument, validated by the given validator of the object that the
	 * other arguments are read from.
	 *
	 * <p>
	 * With {@code fromMap}, the validator reads the same map as the other arguments
	 * instead of the value of a key, and its violations are reported as they are. Its
	 * properties are defined for the built validator, and with {@code optional()},
	 * {@code nullable()} or {@code defaultValue} it is given {@code null} when none of
	 * them has a value; see {@link am.ik.yavi.input.ObjectInputValidator}. With
	 * {@code apply}, the argument is a map validated by the validator.
	 * @param <T> type of the value produced by {@code validator}
	 * @param validator value validator for the map
	 * @return a builder for the next argument
	 * @since 0.18.0
	 */
	public <T extends @Nullable Object> ReversibleArguments1ValidatorBuilder.Modifiable<Map<String, ? extends @Nullable Object>, T> _embedded(
			ReversibleValueValidator<Map<String, ? extends @Nullable Object>, T> validator) {
		return new ReversibleArguments1ValidatorBuilder.Modifiable<>(ReversibleArgumentDefinition.embedded(validator));
	}

	/**
	 * Adds the next argument as a {@code Map} of the properties that no other argument is
	 * defined for, whose values are validated by the given value validator.
	 *
	 * <p>
	 * With {@code fromMap}, the argument is read from the keys of the map that neither an
	 * argument nor an embedded validator defines, and it is an empty map if there is
	 * none. The violations of the value for the key {@code key} are located under
	 * {@code key}; give {@code valueValidator} an empty name to report a violation on the
	 * value itself. With {@code apply}, the argument is a map whose values are validated,
	 * and {@code null} is an empty map.
	 *
	 * <p>
	 * The rest is therefore never {@code null}: the returned builder has no
	 * {@code optional()}, {@code nullable()} or {@code defaultValue}, only
	 * {@code recover} to replace the rest when a value is invalid.
	 *
	 * <p>
	 * The rest is the last argument: the returned builder adds no argument, so the rest
	 * is defined once, and the validator that {@code fromMap} creates cannot reject
	 * unknown keys, of which there is none.
	 * @param <V> type of the values validated by {@code valueValidator}
	 * @param <T> type of the values produced by {@code valueValidator}
	 * @param valueValidator value validator for each value
	 * @return a builder for the next argument
	 * @since 0.18.0
	 */
	public <V, T extends @Nullable Object> ReversibleArguments1ValidatorBuilder.Rest<Map<String, ? extends @Nullable V>, Map<String, T>> _rest(
			ReversibleValueValidator<V, T> valueValidator) {
		return new ReversibleArguments1ValidatorBuilder.Rest<>(
				new ReversibleArguments1ValidatorBuilder<>(ReversibleArgumentDefinition.rest(valueValidator)));
	}

	/**
	 * Adds the next argument as a {@code Map} of the properties that no other argument is
	 * defined for, whose values are taken as they are.
	 * @return a builder that creates the validator
	 * @since 0.18.0
	 * @see #_rest(ReversibleValueValidator)
	 */
	public ReversibleArguments1ValidatorBuilder.Rest<Map<String, ?>, Map<String, @Nullable Object>> _rest() {
		return new ReversibleArguments1ValidatorBuilder.Rest<>(
				new ReversibleArguments1ValidatorBuilder<>(ReversibleArgumentDefinition.rest()));
	}

}
