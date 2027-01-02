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
import java.util.Objects;
import java.util.Optional;
import java.util.function.Function;
import java.util.regex.Pattern;

import am.ik.yavi.arguments.Arguments1;
import am.ik.yavi.arguments.ArgumentsValidators;
import am.ik.yavi.arguments.Arguments15Validator;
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
import am.ik.yavi.core.ConstraintViolations;
import am.ik.yavi.core.InputReader;
import am.ik.yavi.core.NullAcceptingValueValidator;
import am.ik.yavi.core.Presence;
import am.ik.yavi.core.Validated;
import am.ik.yavi.core.ReversibleValueValidator;
import am.ik.yavi.core.ValueValidator;
import am.ik.yavi.meta.ConstraintMeta;
import am.ik.yavi.core.ViolationMessage;
import am.ik.yavi.fn.Function15;
import am.ik.yavi.input.ObjectInputValidator;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

/**
 * Builds an {@link Arguments15Validator} by adding one validated argument at a time.
 *
 * <p>
 * Each {@code _xxx} method adds the next argument and returns the builder for the
 * following argument. The arguments are validated together, so every violation is
 * reported and the result is created only when all arguments are valid. The validator is
 * created with {@code apply} after all arguments have been added, or with {@code fromMap}
 * to read the arguments from a {@code Map<String, Object>} by their names. Instances are
 * obtained from {@link ReversibleYaviSchema} or from the builder of the previous argument
 * count.
 *
 * <p>
 * Besides single values, an argument can be a nested object ({@code _object} with a name
 * and a value validator), a list ({@code _list}) or a map ({@code _map}); their
 * violations are located under the argument name. {@code splitBy} after {@code _list}
 * reads the list also from one text, such as the request parameter {@code tags=a,b}.
 *
 * <p>
 * An argument is required: {@code null} is a violation, and the validated value is given
 * to the function with a type that is not nullable. {@code optional()},
 * {@code nullable()} and {@code defaultValue} apply to the last added argument and make
 * it accept {@code null}, which changes the type of its validated value to
 * {@code Optional<R>} or {@code @Nullable R} unless there is a default value;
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
 * @param <A1> type of the first argument
 * @param <A2> type of argument at position 2
 * @param <A3> type of argument at position 3
 * @param <A4> type of argument at position 4
 * @param <A5> type of argument at position 5
 * @param <A6> type of argument at position 6
 * @param <A7> type of argument at position 7
 * @param <A8> type of argument at position 8
 * @param <A9> type of argument at position 9
 * @param <A10> type of argument at position 10
 * @param <A11> type of argument at position 11
 * @param <A12> type of argument at position 12
 * @param <A13> type of argument at position 13
 * @param <A14> type of argument at position 14
 * @param <A15> type of argument at position 15
 * @param <R1> type of the validated value of the first argument
 * @param <R2> type of the validated value of argument at position 2
 * @param <R3> type of the validated value of argument at position 3
 * @param <R4> type of the validated value of argument at position 4
 * @param <R5> type of the validated value of argument at position 5
 * @param <R6> type of the validated value of argument at position 6
 * @param <R7> type of the validated value of argument at position 7
 * @param <R8> type of the validated value of argument at position 8
 * @param <R9> type of the validated value of argument at position 9
 * @param <R10> type of the validated value of argument at position 10
 * @param <R11> type of the validated value of argument at position 11
 * @param <R12> type of the validated value of argument at position 12
 * @param <R13> type of the validated value of argument at position 13
 * @param <R14> type of the validated value of argument at position 14
 * @param <R15> type of the validated value of argument at position 15
 * @since 0.18.0
 */
public sealed class ReversibleArguments15ValidatorBuilder<A1, A2, A3, A4, A5, A6, A7, A8, A9, A10, A11, A12, A13, A14, A15, R1 extends @Nullable Object, R2 extends @Nullable Object, R3 extends @Nullable Object, R4 extends @Nullable Object, R5 extends @Nullable Object, R6 extends @Nullable Object, R7 extends @Nullable Object, R8 extends @Nullable Object, R9 extends @Nullable Object, R10 extends @Nullable Object, R11 extends @Nullable Object, R12 extends @Nullable Object, R13 extends @Nullable Object, R14 extends @Nullable Object, R15 extends @Nullable Object> permits ReversibleArguments15ValidatorBuilder.Modifiable,ReversibleArguments15ValidatorBuilder.Recoverable,ReversibleArguments15ValidatorBuilder.Recovered,ReversibleArguments15ValidatorBuilder.Keyed,ReversibleArguments15ValidatorBuilder.NullAccepting,ReversibleArguments15ValidatorBuilder.OptionalAccepting {

	final ReversibleArgumentDefinition<A1, R1> d1;

	final ReversibleArgumentDefinition<A2, R2> d2;

	final ReversibleArgumentDefinition<A3, R3> d3;

	final ReversibleArgumentDefinition<A4, R4> d4;

	final ReversibleArgumentDefinition<A5, R5> d5;

	final ReversibleArgumentDefinition<A6, R6> d6;

	final ReversibleArgumentDefinition<A7, R7> d7;

	final ReversibleArgumentDefinition<A8, R8> d8;

	final ReversibleArgumentDefinition<A9, R9> d9;

	final ReversibleArgumentDefinition<A10, R10> d10;

	final ReversibleArgumentDefinition<A11, R11> d11;

	final ReversibleArgumentDefinition<A12, R12> d12;

	final ReversibleArgumentDefinition<A13, R13> d13;

	final ReversibleArgumentDefinition<A14, R14> d14;

	final ReversibleArgumentDefinition<A15, R15> d15;

	ReversibleArguments15ValidatorBuilder(ReversibleArgumentDefinition<A1, R1> d1,
			ReversibleArgumentDefinition<A2, R2> d2, ReversibleArgumentDefinition<A3, R3> d3,
			ReversibleArgumentDefinition<A4, R4> d4, ReversibleArgumentDefinition<A5, R5> d5,
			ReversibleArgumentDefinition<A6, R6> d6, ReversibleArgumentDefinition<A7, R7> d7,
			ReversibleArgumentDefinition<A8, R8> d8, ReversibleArgumentDefinition<A9, R9> d9,
			ReversibleArgumentDefinition<A10, R10> d10, ReversibleArgumentDefinition<A11, R11> d11,
			ReversibleArgumentDefinition<A12, R12> d12, ReversibleArgumentDefinition<A13, R13> d13,
			ReversibleArgumentDefinition<A14, R14> d14, ReversibleArgumentDefinition<A15, R15> d15) {
		this.d1 = d1;
		this.d2 = d2;
		this.d3 = d3;
		this.d4 = d4;
		this.d5 = d5;
		this.d6 = d6;
		this.d7 = d7;
		this.d8 = d8;
		this.d9 = d9;
		this.d10 = d10;
		this.d11 = d11;
		this.d12 = d12;
		this.d13 = d13;
		this.d14 = d14;
		this.d15 = d15;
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
	public <T extends @Nullable Object> ReversibleArguments16ValidatorBuilder.Added<A1, A2, A3, A4, A5, A6, A7, A8, A9, A10, A11, A12, A13, A14, A15, BigDecimal, R1, R2, R3, R4, R5, R6, R7, R8, R9, R10, R11, R12, R13, R14, R15, T> _bigDecimal(
			ReversibleValueValidator<BigDecimal, T> validator) {
		return new ReversibleArguments16ValidatorBuilder.Added<>(this.d1, this.d2, this.d3, this.d4, this.d5, this.d6,
				this.d7, this.d8, this.d9, this.d10, this.d11, this.d12, this.d13, this.d14, this.d15,
				ReversibleArgumentDefinition.value(BigDecimal.class, validator));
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
	public <T extends @Nullable Object> ReversibleArguments16ValidatorBuilder.AddedNullAccepting<A1, A2, A3, A4, A5, A6, A7, A8, A9, A10, A11, A12, A13, A14, A15, BigDecimal, R1, R2, R3, R4, R5, R6, R7, R8, R9, R10, R11, R12, R13, R14, R15, T> _bigDecimal(
			ReversibleValueValidator.NullAccepting<BigDecimal, T> validator) {
		return new ReversibleArguments16ValidatorBuilder.AddedNullAccepting<>(this.d1, this.d2, this.d3, this.d4,
				this.d5, this.d6, this.d7, this.d8, this.d9, this.d10, this.d11, this.d12, this.d13, this.d14, this.d15,
				ReversibleArgumentDefinition.value(BigDecimal.class, validator));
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
	public ReversibleArguments16ValidatorBuilder.Added<A1, A2, A3, A4, A5, A6, A7, A8, A9, A10, A11, A12, A13, A14, A15, BigDecimal, R1, R2, R3, R4, R5, R6, R7, R8, R9, R10, R11, R12, R13, R14, R15, BigDecimal> _bigDecimal(
			String name,
			Function<BigDecimalConstraint<Arguments1<BigDecimal>>, BigDecimalConstraint<Arguments1<BigDecimal>>> constraints) {
		return new ReversibleArguments16ValidatorBuilder.Added<>(this.d1, this.d2, this.d3, this.d4, this.d5, this.d6,
				this.d7, this.d8, this.d9, this.d10, this.d11, this.d12, this.d13, this.d14, this.d15,
				ReversibleArgumentDefinition.value(name, BigDecimal.class,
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
	public ReversibleArguments16ValidatorBuilder.Added<A1, A2, A3, A4, A5, A6, A7, A8, A9, A10, A11, A12, A13, A14, A15, BigDecimal, R1, R2, R3, R4, R5, R6, R7, R8, R9, R10, R11, R12, R13, R14, R15, BigDecimal> _bigDecimal(
			String name) {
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
	public <T extends @Nullable Object> ReversibleArguments16ValidatorBuilder.Added<A1, A2, A3, A4, A5, A6, A7, A8, A9, A10, A11, A12, A13, A14, A15, BigInteger, R1, R2, R3, R4, R5, R6, R7, R8, R9, R10, R11, R12, R13, R14, R15, T> _bigInteger(
			ReversibleValueValidator<BigInteger, T> validator) {
		return new ReversibleArguments16ValidatorBuilder.Added<>(this.d1, this.d2, this.d3, this.d4, this.d5, this.d6,
				this.d7, this.d8, this.d9, this.d10, this.d11, this.d12, this.d13, this.d14, this.d15,
				ReversibleArgumentDefinition.value(BigInteger.class, validator));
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
	public <T extends @Nullable Object> ReversibleArguments16ValidatorBuilder.AddedNullAccepting<A1, A2, A3, A4, A5, A6, A7, A8, A9, A10, A11, A12, A13, A14, A15, BigInteger, R1, R2, R3, R4, R5, R6, R7, R8, R9, R10, R11, R12, R13, R14, R15, T> _bigInteger(
			ReversibleValueValidator.NullAccepting<BigInteger, T> validator) {
		return new ReversibleArguments16ValidatorBuilder.AddedNullAccepting<>(this.d1, this.d2, this.d3, this.d4,
				this.d5, this.d6, this.d7, this.d8, this.d9, this.d10, this.d11, this.d12, this.d13, this.d14, this.d15,
				ReversibleArgumentDefinition.value(BigInteger.class, validator));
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
	public ReversibleArguments16ValidatorBuilder.Added<A1, A2, A3, A4, A5, A6, A7, A8, A9, A10, A11, A12, A13, A14, A15, BigInteger, R1, R2, R3, R4, R5, R6, R7, R8, R9, R10, R11, R12, R13, R14, R15, BigInteger> _bigInteger(
			String name,
			Function<BigIntegerConstraint<Arguments1<BigInteger>>, BigIntegerConstraint<Arguments1<BigInteger>>> constraints) {
		return new ReversibleArguments16ValidatorBuilder.Added<>(this.d1, this.d2, this.d3, this.d4, this.d5, this.d6,
				this.d7, this.d8, this.d9, this.d10, this.d11, this.d12, this.d13, this.d14, this.d15,
				ReversibleArgumentDefinition.value(name, BigInteger.class,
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
	public ReversibleArguments16ValidatorBuilder.Added<A1, A2, A3, A4, A5, A6, A7, A8, A9, A10, A11, A12, A13, A14, A15, BigInteger, R1, R2, R3, R4, R5, R6, R7, R8, R9, R10, R11, R12, R13, R14, R15, BigInteger> _bigInteger(
			String name) {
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
	public <T extends @Nullable Object> ReversibleArguments16ValidatorBuilder.Added<A1, A2, A3, A4, A5, A6, A7, A8, A9, A10, A11, A12, A13, A14, A15, Boolean, R1, R2, R3, R4, R5, R6, R7, R8, R9, R10, R11, R12, R13, R14, R15, T> _boolean(
			ReversibleValueValidator<Boolean, T> validator) {
		return new ReversibleArguments16ValidatorBuilder.Added<>(this.d1, this.d2, this.d3, this.d4, this.d5, this.d6,
				this.d7, this.d8, this.d9, this.d10, this.d11, this.d12, this.d13, this.d14, this.d15,
				ReversibleArgumentDefinition.value(Boolean.class, validator));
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
	public <T extends @Nullable Object> ReversibleArguments16ValidatorBuilder.AddedNullAccepting<A1, A2, A3, A4, A5, A6, A7, A8, A9, A10, A11, A12, A13, A14, A15, Boolean, R1, R2, R3, R4, R5, R6, R7, R8, R9, R10, R11, R12, R13, R14, R15, T> _boolean(
			ReversibleValueValidator.NullAccepting<Boolean, T> validator) {
		return new ReversibleArguments16ValidatorBuilder.AddedNullAccepting<>(this.d1, this.d2, this.d3, this.d4,
				this.d5, this.d6, this.d7, this.d8, this.d9, this.d10, this.d11, this.d12, this.d13, this.d14, this.d15,
				ReversibleArgumentDefinition.value(Boolean.class, validator));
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
	public ReversibleArguments16ValidatorBuilder.Added<A1, A2, A3, A4, A5, A6, A7, A8, A9, A10, A11, A12, A13, A14, A15, Boolean, R1, R2, R3, R4, R5, R6, R7, R8, R9, R10, R11, R12, R13, R14, R15, Boolean> _boolean(
			String name,
			Function<BooleanConstraint<Arguments1<Boolean>>, BooleanConstraint<Arguments1<Boolean>>> constraints) {
		return new ReversibleArguments16ValidatorBuilder.Added<>(this.d1, this.d2, this.d3, this.d4, this.d5, this.d6,
				this.d7, this.d8, this.d9, this.d10, this.d11, this.d12, this.d13, this.d14, this.d15,
				ReversibleArgumentDefinition.value(name, Boolean.class,
						BooleanValidatorBuilder.of(name, constraints).build()));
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
	public ReversibleArguments16ValidatorBuilder.Added<A1, A2, A3, A4, A5, A6, A7, A8, A9, A10, A11, A12, A13, A14, A15, Boolean, R1, R2, R3, R4, R5, R6, R7, R8, R9, R10, R11, R12, R13, R14, R15, Boolean> _boolean(
			String name) {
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
	public <T extends @Nullable Object> ReversibleArguments16ValidatorBuilder.Added<A1, A2, A3, A4, A5, A6, A7, A8, A9, A10, A11, A12, A13, A14, A15, Double, R1, R2, R3, R4, R5, R6, R7, R8, R9, R10, R11, R12, R13, R14, R15, T> _double(
			ReversibleValueValidator<Double, T> validator) {
		return new ReversibleArguments16ValidatorBuilder.Added<>(this.d1, this.d2, this.d3, this.d4, this.d5, this.d6,
				this.d7, this.d8, this.d9, this.d10, this.d11, this.d12, this.d13, this.d14, this.d15,
				ReversibleArgumentDefinition.value(Double.class, validator));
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
	public <T extends @Nullable Object> ReversibleArguments16ValidatorBuilder.AddedNullAccepting<A1, A2, A3, A4, A5, A6, A7, A8, A9, A10, A11, A12, A13, A14, A15, Double, R1, R2, R3, R4, R5, R6, R7, R8, R9, R10, R11, R12, R13, R14, R15, T> _double(
			ReversibleValueValidator.NullAccepting<Double, T> validator) {
		return new ReversibleArguments16ValidatorBuilder.AddedNullAccepting<>(this.d1, this.d2, this.d3, this.d4,
				this.d5, this.d6, this.d7, this.d8, this.d9, this.d10, this.d11, this.d12, this.d13, this.d14, this.d15,
				ReversibleArgumentDefinition.value(Double.class, validator));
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
	public ReversibleArguments16ValidatorBuilder.Added<A1, A2, A3, A4, A5, A6, A7, A8, A9, A10, A11, A12, A13, A14, A15, Double, R1, R2, R3, R4, R5, R6, R7, R8, R9, R10, R11, R12, R13, R14, R15, Double> _double(
			String name,
			Function<DoubleConstraint<Arguments1<Double>>, DoubleConstraint<Arguments1<Double>>> constraints) {
		return new ReversibleArguments16ValidatorBuilder.Added<>(this.d1, this.d2, this.d3, this.d4, this.d5, this.d6,
				this.d7, this.d8, this.d9, this.d10, this.d11, this.d12, this.d13, this.d14, this.d15,
				ReversibleArgumentDefinition.value(name, Double.class,
						DoubleValidatorBuilder.of(name, constraints).build()));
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
	public ReversibleArguments16ValidatorBuilder.Added<A1, A2, A3, A4, A5, A6, A7, A8, A9, A10, A11, A12, A13, A14, A15, Double, R1, R2, R3, R4, R5, R6, R7, R8, R9, R10, R11, R12, R13, R14, R15, Double> _double(
			String name) {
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
	public <E extends Enum<E>, T extends @Nullable Object> ReversibleArguments16ValidatorBuilder.Added<A1, A2, A3, A4, A5, A6, A7, A8, A9, A10, A11, A12, A13, A14, A15, E, R1, R2, R3, R4, R5, R6, R7, R8, R9, R10, R11, R12, R13, R14, R15, T> _enum(
			ReversibleValueValidator<E, T> validator) {
		return new ReversibleArguments16ValidatorBuilder.Added<>(this.d1, this.d2, this.d3, this.d4, this.d5, this.d6,
				this.d7, this.d8, this.d9, this.d10, this.d11, this.d12, this.d13, this.d14, this.d15,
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
	public <E extends Enum<E>, T extends @Nullable Object> ReversibleArguments16ValidatorBuilder.AddedNullAccepting<A1, A2, A3, A4, A5, A6, A7, A8, A9, A10, A11, A12, A13, A14, A15, E, R1, R2, R3, R4, R5, R6, R7, R8, R9, R10, R11, R12, R13, R14, R15, T> _enum(
			ReversibleValueValidator.NullAccepting<E, T> validator) {
		return new ReversibleArguments16ValidatorBuilder.AddedNullAccepting<>(this.d1, this.d2, this.d3, this.d4,
				this.d5, this.d6, this.d7, this.d8, this.d9, this.d10, this.d11, this.d12, this.d13, this.d14, this.d15,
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
	public <E extends Enum<E>> ReversibleArguments16ValidatorBuilder.Added<A1, A2, A3, A4, A5, A6, A7, A8, A9, A10, A11, A12, A13, A14, A15, E, R1, R2, R3, R4, R5, R6, R7, R8, R9, R10, R11, R12, R13, R14, R15, E> _enum(
			String name, Class<E> type,
			Function<EnumConstraint<Arguments1<E>, E>, EnumConstraint<Arguments1<E>, E>> constraints) {
		return new ReversibleArguments16ValidatorBuilder.Added<>(this.d1, this.d2, this.d3, this.d4, this.d5, this.d6,
				this.d7, this.d8, this.d9, this.d10, this.d11, this.d12, this.d13, this.d14, this.d15,
				ReversibleArgumentDefinition.value(name, type,
						EnumValidatorBuilder.of(name, type, constraints).build()));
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
	public <E extends Enum<E>> ReversibleArguments16ValidatorBuilder.Added<A1, A2, A3, A4, A5, A6, A7, A8, A9, A10, A11, A12, A13, A14, A15, E, R1, R2, R3, R4, R5, R6, R7, R8, R9, R10, R11, R12, R13, R14, R15, E> _enum(
			String name, Class<E> type) {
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
	public <T extends @Nullable Object> ReversibleArguments16ValidatorBuilder.Added<A1, A2, A3, A4, A5, A6, A7, A8, A9, A10, A11, A12, A13, A14, A15, Float, R1, R2, R3, R4, R5, R6, R7, R8, R9, R10, R11, R12, R13, R14, R15, T> _float(
			ReversibleValueValidator<Float, T> validator) {
		return new ReversibleArguments16ValidatorBuilder.Added<>(this.d1, this.d2, this.d3, this.d4, this.d5, this.d6,
				this.d7, this.d8, this.d9, this.d10, this.d11, this.d12, this.d13, this.d14, this.d15,
				ReversibleArgumentDefinition.value(Float.class, validator));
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
	public <T extends @Nullable Object> ReversibleArguments16ValidatorBuilder.AddedNullAccepting<A1, A2, A3, A4, A5, A6, A7, A8, A9, A10, A11, A12, A13, A14, A15, Float, R1, R2, R3, R4, R5, R6, R7, R8, R9, R10, R11, R12, R13, R14, R15, T> _float(
			ReversibleValueValidator.NullAccepting<Float, T> validator) {
		return new ReversibleArguments16ValidatorBuilder.AddedNullAccepting<>(this.d1, this.d2, this.d3, this.d4,
				this.d5, this.d6, this.d7, this.d8, this.d9, this.d10, this.d11, this.d12, this.d13, this.d14, this.d15,
				ReversibleArgumentDefinition.value(Float.class, validator));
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
	public ReversibleArguments16ValidatorBuilder.Added<A1, A2, A3, A4, A5, A6, A7, A8, A9, A10, A11, A12, A13, A14, A15, Float, R1, R2, R3, R4, R5, R6, R7, R8, R9, R10, R11, R12, R13, R14, R15, Float> _float(
			String name, Function<FloatConstraint<Arguments1<Float>>, FloatConstraint<Arguments1<Float>>> constraints) {
		return new ReversibleArguments16ValidatorBuilder.Added<>(this.d1, this.d2, this.d3, this.d4, this.d5, this.d6,
				this.d7, this.d8, this.d9, this.d10, this.d11, this.d12, this.d13, this.d14, this.d15,
				ReversibleArgumentDefinition.value(name, Float.class,
						FloatValidatorBuilder.of(name, constraints).build()));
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
	public ReversibleArguments16ValidatorBuilder.Added<A1, A2, A3, A4, A5, A6, A7, A8, A9, A10, A11, A12, A13, A14, A15, Float, R1, R2, R3, R4, R5, R6, R7, R8, R9, R10, R11, R12, R13, R14, R15, Float> _float(
			String name) {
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
	public <T extends @Nullable Object> ReversibleArguments16ValidatorBuilder.Added<A1, A2, A3, A4, A5, A6, A7, A8, A9, A10, A11, A12, A13, A14, A15, Instant, R1, R2, R3, R4, R5, R6, R7, R8, R9, R10, R11, R12, R13, R14, R15, T> _instant(
			ReversibleValueValidator<Instant, T> validator) {
		return new ReversibleArguments16ValidatorBuilder.Added<>(this.d1, this.d2, this.d3, this.d4, this.d5, this.d6,
				this.d7, this.d8, this.d9, this.d10, this.d11, this.d12, this.d13, this.d14, this.d15,
				ReversibleArgumentDefinition.value(Instant.class, validator));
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
	public <T extends @Nullable Object> ReversibleArguments16ValidatorBuilder.AddedNullAccepting<A1, A2, A3, A4, A5, A6, A7, A8, A9, A10, A11, A12, A13, A14, A15, Instant, R1, R2, R3, R4, R5, R6, R7, R8, R9, R10, R11, R12, R13, R14, R15, T> _instant(
			ReversibleValueValidator.NullAccepting<Instant, T> validator) {
		return new ReversibleArguments16ValidatorBuilder.AddedNullAccepting<>(this.d1, this.d2, this.d3, this.d4,
				this.d5, this.d6, this.d7, this.d8, this.d9, this.d10, this.d11, this.d12, this.d13, this.d14, this.d15,
				ReversibleArgumentDefinition.value(Instant.class, validator));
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
	public ReversibleArguments16ValidatorBuilder.Added<A1, A2, A3, A4, A5, A6, A7, A8, A9, A10, A11, A12, A13, A14, A15, Instant, R1, R2, R3, R4, R5, R6, R7, R8, R9, R10, R11, R12, R13, R14, R15, Instant> _instant(
			String name,
			Function<InstantConstraint<Arguments1<Instant>>, InstantConstraint<Arguments1<Instant>>> constraints) {
		return new ReversibleArguments16ValidatorBuilder.Added<>(this.d1, this.d2, this.d3, this.d4, this.d5, this.d6,
				this.d7, this.d8, this.d9, this.d10, this.d11, this.d12, this.d13, this.d14, this.d15,
				ReversibleArgumentDefinition.value(name, Instant.class,
						InstantValidatorBuilder.of(name, constraints).build()));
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
	public ReversibleArguments16ValidatorBuilder.Added<A1, A2, A3, A4, A5, A6, A7, A8, A9, A10, A11, A12, A13, A14, A15, Instant, R1, R2, R3, R4, R5, R6, R7, R8, R9, R10, R11, R12, R13, R14, R15, Instant> _instant(
			String name) {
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
	public <T extends @Nullable Object> ReversibleArguments16ValidatorBuilder.Added<A1, A2, A3, A4, A5, A6, A7, A8, A9, A10, A11, A12, A13, A14, A15, Integer, R1, R2, R3, R4, R5, R6, R7, R8, R9, R10, R11, R12, R13, R14, R15, T> _integer(
			ReversibleValueValidator<Integer, T> validator) {
		return new ReversibleArguments16ValidatorBuilder.Added<>(this.d1, this.d2, this.d3, this.d4, this.d5, this.d6,
				this.d7, this.d8, this.d9, this.d10, this.d11, this.d12, this.d13, this.d14, this.d15,
				ReversibleArgumentDefinition.value(Integer.class, validator));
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
	public <T extends @Nullable Object> ReversibleArguments16ValidatorBuilder.AddedNullAccepting<A1, A2, A3, A4, A5, A6, A7, A8, A9, A10, A11, A12, A13, A14, A15, Integer, R1, R2, R3, R4, R5, R6, R7, R8, R9, R10, R11, R12, R13, R14, R15, T> _integer(
			ReversibleValueValidator.NullAccepting<Integer, T> validator) {
		return new ReversibleArguments16ValidatorBuilder.AddedNullAccepting<>(this.d1, this.d2, this.d3, this.d4,
				this.d5, this.d6, this.d7, this.d8, this.d9, this.d10, this.d11, this.d12, this.d13, this.d14, this.d15,
				ReversibleArgumentDefinition.value(Integer.class, validator));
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
	public ReversibleArguments16ValidatorBuilder.Added<A1, A2, A3, A4, A5, A6, A7, A8, A9, A10, A11, A12, A13, A14, A15, Integer, R1, R2, R3, R4, R5, R6, R7, R8, R9, R10, R11, R12, R13, R14, R15, Integer> _integer(
			String name,
			Function<IntegerConstraint<Arguments1<Integer>>, IntegerConstraint<Arguments1<Integer>>> constraints) {
		return new ReversibleArguments16ValidatorBuilder.Added<>(this.d1, this.d2, this.d3, this.d4, this.d5, this.d6,
				this.d7, this.d8, this.d9, this.d10, this.d11, this.d12, this.d13, this.d14, this.d15,
				ReversibleArgumentDefinition.value(name, Integer.class,
						IntegerValidatorBuilder.of(name, constraints).build()));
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
	public ReversibleArguments16ValidatorBuilder.Added<A1, A2, A3, A4, A5, A6, A7, A8, A9, A10, A11, A12, A13, A14, A15, Integer, R1, R2, R3, R4, R5, R6, R7, R8, R9, R10, R11, R12, R13, R14, R15, Integer> _integer(
			String name) {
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
	public <T extends @Nullable Object> ReversibleArguments16ValidatorBuilder.Added<A1, A2, A3, A4, A5, A6, A7, A8, A9, A10, A11, A12, A13, A14, A15, LocalDateTime, R1, R2, R3, R4, R5, R6, R7, R8, R9, R10, R11, R12, R13, R14, R15, T> _localDateTime(
			ReversibleValueValidator<LocalDateTime, T> validator) {
		return new ReversibleArguments16ValidatorBuilder.Added<>(this.d1, this.d2, this.d3, this.d4, this.d5, this.d6,
				this.d7, this.d8, this.d9, this.d10, this.d11, this.d12, this.d13, this.d14, this.d15,
				ReversibleArgumentDefinition.value(LocalDateTime.class, validator));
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
	public <T extends @Nullable Object> ReversibleArguments16ValidatorBuilder.AddedNullAccepting<A1, A2, A3, A4, A5, A6, A7, A8, A9, A10, A11, A12, A13, A14, A15, LocalDateTime, R1, R2, R3, R4, R5, R6, R7, R8, R9, R10, R11, R12, R13, R14, R15, T> _localDateTime(
			ReversibleValueValidator.NullAccepting<LocalDateTime, T> validator) {
		return new ReversibleArguments16ValidatorBuilder.AddedNullAccepting<>(this.d1, this.d2, this.d3, this.d4,
				this.d5, this.d6, this.d7, this.d8, this.d9, this.d10, this.d11, this.d12, this.d13, this.d14, this.d15,
				ReversibleArgumentDefinition.value(LocalDateTime.class, validator));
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
	public ReversibleArguments16ValidatorBuilder.Added<A1, A2, A3, A4, A5, A6, A7, A8, A9, A10, A11, A12, A13, A14, A15, LocalDateTime, R1, R2, R3, R4, R5, R6, R7, R8, R9, R10, R11, R12, R13, R14, R15, LocalDateTime> _localDateTime(
			String name,
			Function<LocalDateTimeConstraint<Arguments1<LocalDateTime>>, LocalDateTimeConstraint<Arguments1<LocalDateTime>>> constraints) {
		return new ReversibleArguments16ValidatorBuilder.Added<>(this.d1, this.d2, this.d3, this.d4, this.d5, this.d6,
				this.d7, this.d8, this.d9, this.d10, this.d11, this.d12, this.d13, this.d14, this.d15,
				ReversibleArgumentDefinition.value(name, LocalDateTime.class,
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
	public ReversibleArguments16ValidatorBuilder.Added<A1, A2, A3, A4, A5, A6, A7, A8, A9, A10, A11, A12, A13, A14, A15, LocalDateTime, R1, R2, R3, R4, R5, R6, R7, R8, R9, R10, R11, R12, R13, R14, R15, LocalDateTime> _localDateTime(
			String name) {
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
	public <T extends @Nullable Object> ReversibleArguments16ValidatorBuilder.Added<A1, A2, A3, A4, A5, A6, A7, A8, A9, A10, A11, A12, A13, A14, A15, LocalTime, R1, R2, R3, R4, R5, R6, R7, R8, R9, R10, R11, R12, R13, R14, R15, T> _localTime(
			ReversibleValueValidator<LocalTime, T> validator) {
		return new ReversibleArguments16ValidatorBuilder.Added<>(this.d1, this.d2, this.d3, this.d4, this.d5, this.d6,
				this.d7, this.d8, this.d9, this.d10, this.d11, this.d12, this.d13, this.d14, this.d15,
				ReversibleArgumentDefinition.value(LocalTime.class, validator));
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
	public <T extends @Nullable Object> ReversibleArguments16ValidatorBuilder.AddedNullAccepting<A1, A2, A3, A4, A5, A6, A7, A8, A9, A10, A11, A12, A13, A14, A15, LocalTime, R1, R2, R3, R4, R5, R6, R7, R8, R9, R10, R11, R12, R13, R14, R15, T> _localTime(
			ReversibleValueValidator.NullAccepting<LocalTime, T> validator) {
		return new ReversibleArguments16ValidatorBuilder.AddedNullAccepting<>(this.d1, this.d2, this.d3, this.d4,
				this.d5, this.d6, this.d7, this.d8, this.d9, this.d10, this.d11, this.d12, this.d13, this.d14, this.d15,
				ReversibleArgumentDefinition.value(LocalTime.class, validator));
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
	public ReversibleArguments16ValidatorBuilder.Added<A1, A2, A3, A4, A5, A6, A7, A8, A9, A10, A11, A12, A13, A14, A15, LocalTime, R1, R2, R3, R4, R5, R6, R7, R8, R9, R10, R11, R12, R13, R14, R15, LocalTime> _localTime(
			String name,
			Function<LocalTimeConstraint<Arguments1<LocalTime>>, LocalTimeConstraint<Arguments1<LocalTime>>> constraints) {
		return new ReversibleArguments16ValidatorBuilder.Added<>(this.d1, this.d2, this.d3, this.d4, this.d5, this.d6,
				this.d7, this.d8, this.d9, this.d10, this.d11, this.d12, this.d13, this.d14, this.d15,
				ReversibleArgumentDefinition.value(name, LocalTime.class,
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
	public ReversibleArguments16ValidatorBuilder.Added<A1, A2, A3, A4, A5, A6, A7, A8, A9, A10, A11, A12, A13, A14, A15, LocalTime, R1, R2, R3, R4, R5, R6, R7, R8, R9, R10, R11, R12, R13, R14, R15, LocalTime> _localTime(
			String name) {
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
	public <T extends @Nullable Object> ReversibleArguments16ValidatorBuilder.Added<A1, A2, A3, A4, A5, A6, A7, A8, A9, A10, A11, A12, A13, A14, A15, LocalDate, R1, R2, R3, R4, R5, R6, R7, R8, R9, R10, R11, R12, R13, R14, R15, T> _localDate(
			ReversibleValueValidator<LocalDate, T> validator) {
		return new ReversibleArguments16ValidatorBuilder.Added<>(this.d1, this.d2, this.d3, this.d4, this.d5, this.d6,
				this.d7, this.d8, this.d9, this.d10, this.d11, this.d12, this.d13, this.d14, this.d15,
				ReversibleArgumentDefinition.value(LocalDate.class, validator));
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
	public <T extends @Nullable Object> ReversibleArguments16ValidatorBuilder.AddedNullAccepting<A1, A2, A3, A4, A5, A6, A7, A8, A9, A10, A11, A12, A13, A14, A15, LocalDate, R1, R2, R3, R4, R5, R6, R7, R8, R9, R10, R11, R12, R13, R14, R15, T> _localDate(
			ReversibleValueValidator.NullAccepting<LocalDate, T> validator) {
		return new ReversibleArguments16ValidatorBuilder.AddedNullAccepting<>(this.d1, this.d2, this.d3, this.d4,
				this.d5, this.d6, this.d7, this.d8, this.d9, this.d10, this.d11, this.d12, this.d13, this.d14, this.d15,
				ReversibleArgumentDefinition.value(LocalDate.class, validator));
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
	public ReversibleArguments16ValidatorBuilder.Added<A1, A2, A3, A4, A5, A6, A7, A8, A9, A10, A11, A12, A13, A14, A15, LocalDate, R1, R2, R3, R4, R5, R6, R7, R8, R9, R10, R11, R12, R13, R14, R15, LocalDate> _localDate(
			String name,
			Function<LocalDateConstraint<Arguments1<LocalDate>>, LocalDateConstraint<Arguments1<LocalDate>>> constraints) {
		return new ReversibleArguments16ValidatorBuilder.Added<>(this.d1, this.d2, this.d3, this.d4, this.d5, this.d6,
				this.d7, this.d8, this.d9, this.d10, this.d11, this.d12, this.d13, this.d14, this.d15,
				ReversibleArgumentDefinition.value(name, LocalDate.class,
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
	public ReversibleArguments16ValidatorBuilder.Added<A1, A2, A3, A4, A5, A6, A7, A8, A9, A10, A11, A12, A13, A14, A15, LocalDate, R1, R2, R3, R4, R5, R6, R7, R8, R9, R10, R11, R12, R13, R14, R15, LocalDate> _localDate(
			String name) {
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
	public <T extends @Nullable Object> ReversibleArguments16ValidatorBuilder.Added<A1, A2, A3, A4, A5, A6, A7, A8, A9, A10, A11, A12, A13, A14, A15, Long, R1, R2, R3, R4, R5, R6, R7, R8, R9, R10, R11, R12, R13, R14, R15, T> _long(
			ReversibleValueValidator<Long, T> validator) {
		return new ReversibleArguments16ValidatorBuilder.Added<>(this.d1, this.d2, this.d3, this.d4, this.d5, this.d6,
				this.d7, this.d8, this.d9, this.d10, this.d11, this.d12, this.d13, this.d14, this.d15,
				ReversibleArgumentDefinition.value(Long.class, validator));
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
	public <T extends @Nullable Object> ReversibleArguments16ValidatorBuilder.AddedNullAccepting<A1, A2, A3, A4, A5, A6, A7, A8, A9, A10, A11, A12, A13, A14, A15, Long, R1, R2, R3, R4, R5, R6, R7, R8, R9, R10, R11, R12, R13, R14, R15, T> _long(
			ReversibleValueValidator.NullAccepting<Long, T> validator) {
		return new ReversibleArguments16ValidatorBuilder.AddedNullAccepting<>(this.d1, this.d2, this.d3, this.d4,
				this.d5, this.d6, this.d7, this.d8, this.d9, this.d10, this.d11, this.d12, this.d13, this.d14, this.d15,
				ReversibleArgumentDefinition.value(Long.class, validator));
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
	public ReversibleArguments16ValidatorBuilder.Added<A1, A2, A3, A4, A5, A6, A7, A8, A9, A10, A11, A12, A13, A14, A15, Long, R1, R2, R3, R4, R5, R6, R7, R8, R9, R10, R11, R12, R13, R14, R15, Long> _long(
			String name, Function<LongConstraint<Arguments1<Long>>, LongConstraint<Arguments1<Long>>> constraints) {
		return new ReversibleArguments16ValidatorBuilder.Added<>(this.d1, this.d2, this.d3, this.d4, this.d5, this.d6,
				this.d7, this.d8, this.d9, this.d10, this.d11, this.d12, this.d13, this.d14, this.d15,
				ReversibleArgumentDefinition.value(name, Long.class,
						LongValidatorBuilder.of(name, constraints).build()));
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
	public ReversibleArguments16ValidatorBuilder.Added<A1, A2, A3, A4, A5, A6, A7, A8, A9, A10, A11, A12, A13, A14, A15, Long, R1, R2, R3, R4, R5, R6, R7, R8, R9, R10, R11, R12, R13, R14, R15, Long> _long(
			String name) {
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
	public <T1, T2 extends @Nullable Object> ReversibleArguments16ValidatorBuilder.Added<A1, A2, A3, A4, A5, A6, A7, A8, A9, A10, A11, A12, A13, A14, A15, T1, R1, R2, R3, R4, R5, R6, R7, R8, R9, R10, R11, R12, R13, R14, R15, T2> _object(
			ReversibleValueValidator<T1, T2> validator) {
		return new ReversibleArguments16ValidatorBuilder.Added<>(this.d1, this.d2, this.d3, this.d4, this.d5, this.d6,
				this.d7, this.d8, this.d9, this.d10, this.d11, this.d12, this.d13, this.d14, this.d15,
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
	public <T1, T2 extends @Nullable Object> ReversibleArguments16ValidatorBuilder.AddedNullAccepting<A1, A2, A3, A4, A5, A6, A7, A8, A9, A10, A11, A12, A13, A14, A15, T1, R1, R2, R3, R4, R5, R6, R7, R8, R9, R10, R11, R12, R13, R14, R15, T2> _object(
			ReversibleValueValidator.NullAccepting<T1, T2> validator) {
		return new ReversibleArguments16ValidatorBuilder.AddedNullAccepting<>(this.d1, this.d2, this.d3, this.d4,
				this.d5, this.d6, this.d7, this.d8, this.d9, this.d10, this.d11, this.d12, this.d13, this.d14, this.d15,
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
	public <T> ReversibleArguments16ValidatorBuilder.Added<A1, A2, A3, A4, A5, A6, A7, A8, A9, A10, A11, A12, A13, A14, A15, T, R1, R2, R3, R4, R5, R6, R7, R8, R9, R10, R11, R12, R13, R14, R15, T> _object(
			String name, Class<T> type,
			Function<ObjectConstraint<Arguments1<T>, T>, ObjectConstraint<Arguments1<T>, T>> constraints) {
		return new ReversibleArguments16ValidatorBuilder.Added<>(this.d1, this.d2, this.d3, this.d4, this.d5, this.d6,
				this.d7, this.d8, this.d9, this.d10, this.d11, this.d12, this.d13, this.d14, this.d15,
				ReversibleArgumentDefinition.value(name, type,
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
	public <T> ReversibleArguments16ValidatorBuilder.Added<A1, A2, A3, A4, A5, A6, A7, A8, A9, A10, A11, A12, A13, A14, A15, T, R1, R2, R3, R4, R5, R6, R7, R8, R9, R10, R11, R12, R13, R14, R15, T> _object(
			String name, Class<T> type) {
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
	public <T extends @Nullable Object> ReversibleArguments16ValidatorBuilder.Added<A1, A2, A3, A4, A5, A6, A7, A8, A9, A10, A11, A12, A13, A14, A15, OffsetDateTime, R1, R2, R3, R4, R5, R6, R7, R8, R9, R10, R11, R12, R13, R14, R15, T> _offsetDateTime(
			ReversibleValueValidator<OffsetDateTime, T> validator) {
		return new ReversibleArguments16ValidatorBuilder.Added<>(this.d1, this.d2, this.d3, this.d4, this.d5, this.d6,
				this.d7, this.d8, this.d9, this.d10, this.d11, this.d12, this.d13, this.d14, this.d15,
				ReversibleArgumentDefinition.value(OffsetDateTime.class, validator));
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
	public <T extends @Nullable Object> ReversibleArguments16ValidatorBuilder.AddedNullAccepting<A1, A2, A3, A4, A5, A6, A7, A8, A9, A10, A11, A12, A13, A14, A15, OffsetDateTime, R1, R2, R3, R4, R5, R6, R7, R8, R9, R10, R11, R12, R13, R14, R15, T> _offsetDateTime(
			ReversibleValueValidator.NullAccepting<OffsetDateTime, T> validator) {
		return new ReversibleArguments16ValidatorBuilder.AddedNullAccepting<>(this.d1, this.d2, this.d3, this.d4,
				this.d5, this.d6, this.d7, this.d8, this.d9, this.d10, this.d11, this.d12, this.d13, this.d14, this.d15,
				ReversibleArgumentDefinition.value(OffsetDateTime.class, validator));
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
	public ReversibleArguments16ValidatorBuilder.Added<A1, A2, A3, A4, A5, A6, A7, A8, A9, A10, A11, A12, A13, A14, A15, OffsetDateTime, R1, R2, R3, R4, R5, R6, R7, R8, R9, R10, R11, R12, R13, R14, R15, OffsetDateTime> _offsetDateTime(
			String name,
			Function<OffsetDateTimeConstraint<Arguments1<OffsetDateTime>>, OffsetDateTimeConstraint<Arguments1<OffsetDateTime>>> constraints) {
		return new ReversibleArguments16ValidatorBuilder.Added<>(this.d1, this.d2, this.d3, this.d4, this.d5, this.d6,
				this.d7, this.d8, this.d9, this.d10, this.d11, this.d12, this.d13, this.d14, this.d15,
				ReversibleArgumentDefinition.value(name, OffsetDateTime.class,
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
	public ReversibleArguments16ValidatorBuilder.Added<A1, A2, A3, A4, A5, A6, A7, A8, A9, A10, A11, A12, A13, A14, A15, OffsetDateTime, R1, R2, R3, R4, R5, R6, R7, R8, R9, R10, R11, R12, R13, R14, R15, OffsetDateTime> _offsetDateTime(
			String name) {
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
	public <T extends @Nullable Object> ReversibleArguments16ValidatorBuilder.Added<A1, A2, A3, A4, A5, A6, A7, A8, A9, A10, A11, A12, A13, A14, A15, Short, R1, R2, R3, R4, R5, R6, R7, R8, R9, R10, R11, R12, R13, R14, R15, T> _short(
			ReversibleValueValidator<Short, T> validator) {
		return new ReversibleArguments16ValidatorBuilder.Added<>(this.d1, this.d2, this.d3, this.d4, this.d5, this.d6,
				this.d7, this.d8, this.d9, this.d10, this.d11, this.d12, this.d13, this.d14, this.d15,
				ReversibleArgumentDefinition.value(Short.class, validator));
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
	public <T extends @Nullable Object> ReversibleArguments16ValidatorBuilder.AddedNullAccepting<A1, A2, A3, A4, A5, A6, A7, A8, A9, A10, A11, A12, A13, A14, A15, Short, R1, R2, R3, R4, R5, R6, R7, R8, R9, R10, R11, R12, R13, R14, R15, T> _short(
			ReversibleValueValidator.NullAccepting<Short, T> validator) {
		return new ReversibleArguments16ValidatorBuilder.AddedNullAccepting<>(this.d1, this.d2, this.d3, this.d4,
				this.d5, this.d6, this.d7, this.d8, this.d9, this.d10, this.d11, this.d12, this.d13, this.d14, this.d15,
				ReversibleArgumentDefinition.value(Short.class, validator));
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
	public ReversibleArguments16ValidatorBuilder.Added<A1, A2, A3, A4, A5, A6, A7, A8, A9, A10, A11, A12, A13, A14, A15, Short, R1, R2, R3, R4, R5, R6, R7, R8, R9, R10, R11, R12, R13, R14, R15, Short> _short(
			String name, Function<ShortConstraint<Arguments1<Short>>, ShortConstraint<Arguments1<Short>>> constraints) {
		return new ReversibleArguments16ValidatorBuilder.Added<>(this.d1, this.d2, this.d3, this.d4, this.d5, this.d6,
				this.d7, this.d8, this.d9, this.d10, this.d11, this.d12, this.d13, this.d14, this.d15,
				ReversibleArgumentDefinition.value(name, Short.class,
						ShortValidatorBuilder.of(name, constraints).build()));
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
	public ReversibleArguments16ValidatorBuilder.Added<A1, A2, A3, A4, A5, A6, A7, A8, A9, A10, A11, A12, A13, A14, A15, Short, R1, R2, R3, R4, R5, R6, R7, R8, R9, R10, R11, R12, R13, R14, R15, Short> _short(
			String name) {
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
	public <T extends @Nullable Object> ReversibleArguments16ValidatorBuilder.Added<A1, A2, A3, A4, A5, A6, A7, A8, A9, A10, A11, A12, A13, A14, A15, String, R1, R2, R3, R4, R5, R6, R7, R8, R9, R10, R11, R12, R13, R14, R15, T> _string(
			ReversibleValueValidator<String, T> validator) {
		return new ReversibleArguments16ValidatorBuilder.Added<>(this.d1, this.d2, this.d3, this.d4, this.d5, this.d6,
				this.d7, this.d8, this.d9, this.d10, this.d11, this.d12, this.d13, this.d14, this.d15,
				ReversibleArgumentDefinition.value(String.class, validator));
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
	public <T extends @Nullable Object> ReversibleArguments16ValidatorBuilder.AddedNullAccepting<A1, A2, A3, A4, A5, A6, A7, A8, A9, A10, A11, A12, A13, A14, A15, String, R1, R2, R3, R4, R5, R6, R7, R8, R9, R10, R11, R12, R13, R14, R15, T> _string(
			ReversibleValueValidator.NullAccepting<String, T> validator) {
		return new ReversibleArguments16ValidatorBuilder.AddedNullAccepting<>(this.d1, this.d2, this.d3, this.d4,
				this.d5, this.d6, this.d7, this.d8, this.d9, this.d10, this.d11, this.d12, this.d13, this.d14, this.d15,
				ReversibleArgumentDefinition.value(String.class, validator));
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
	public ReversibleArguments16ValidatorBuilder.Added<A1, A2, A3, A4, A5, A6, A7, A8, A9, A10, A11, A12, A13, A14, A15, String, R1, R2, R3, R4, R5, R6, R7, R8, R9, R10, R11, R12, R13, R14, R15, String> _string(
			String name,
			Function<? super StringValueConstraint<Arguments1<String>>, ? extends CharSequenceConstraint<Arguments1<String>, String>> constraints) {
		return new ReversibleArguments16ValidatorBuilder.Added<>(this.d1, this.d2, this.d3, this.d4, this.d5, this.d6,
				this.d7, this.d8, this.d9, this.d10, this.d11, this.d12, this.d13, this.d14, this.d15,
				ReversibleArgumentDefinition.value(name, String.class,
						StringValidatorBuilder.of(name, constraints).build()));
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
	public ReversibleArguments16ValidatorBuilder.Added<A1, A2, A3, A4, A5, A6, A7, A8, A9, A10, A11, A12, A13, A14, A15, String, R1, R2, R3, R4, R5, R6, R7, R8, R9, R10, R11, R12, R13, R14, R15, String> _string(
			String name) {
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
	public <T extends @Nullable Object> ReversibleArguments16ValidatorBuilder.Added<A1, A2, A3, A4, A5, A6, A7, A8, A9, A10, A11, A12, A13, A14, A15, YearMonth, R1, R2, R3, R4, R5, R6, R7, R8, R9, R10, R11, R12, R13, R14, R15, T> _yearMonth(
			ReversibleValueValidator<YearMonth, T> validator) {
		return new ReversibleArguments16ValidatorBuilder.Added<>(this.d1, this.d2, this.d3, this.d4, this.d5, this.d6,
				this.d7, this.d8, this.d9, this.d10, this.d11, this.d12, this.d13, this.d14, this.d15,
				ReversibleArgumentDefinition.value(YearMonth.class, validator));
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
	public <T extends @Nullable Object> ReversibleArguments16ValidatorBuilder.AddedNullAccepting<A1, A2, A3, A4, A5, A6, A7, A8, A9, A10, A11, A12, A13, A14, A15, YearMonth, R1, R2, R3, R4, R5, R6, R7, R8, R9, R10, R11, R12, R13, R14, R15, T> _yearMonth(
			ReversibleValueValidator.NullAccepting<YearMonth, T> validator) {
		return new ReversibleArguments16ValidatorBuilder.AddedNullAccepting<>(this.d1, this.d2, this.d3, this.d4,
				this.d5, this.d6, this.d7, this.d8, this.d9, this.d10, this.d11, this.d12, this.d13, this.d14, this.d15,
				ReversibleArgumentDefinition.value(YearMonth.class, validator));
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
	public ReversibleArguments16ValidatorBuilder.Added<A1, A2, A3, A4, A5, A6, A7, A8, A9, A10, A11, A12, A13, A14, A15, YearMonth, R1, R2, R3, R4, R5, R6, R7, R8, R9, R10, R11, R12, R13, R14, R15, YearMonth> _yearMonth(
			String name,
			Function<YearMonthConstraint<Arguments1<YearMonth>>, YearMonthConstraint<Arguments1<YearMonth>>> constraints) {
		return new ReversibleArguments16ValidatorBuilder.Added<>(this.d1, this.d2, this.d3, this.d4, this.d5, this.d6,
				this.d7, this.d8, this.d9, this.d10, this.d11, this.d12, this.d13, this.d14, this.d15,
				ReversibleArgumentDefinition.value(name, YearMonth.class,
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
	public ReversibleArguments16ValidatorBuilder.Added<A1, A2, A3, A4, A5, A6, A7, A8, A9, A10, A11, A12, A13, A14, A15, YearMonth, R1, R2, R3, R4, R5, R6, R7, R8, R9, R10, R11, R12, R13, R14, R15, YearMonth> _yearMonth(
			String name) {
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
	public <T extends @Nullable Object> ReversibleArguments16ValidatorBuilder.Added<A1, A2, A3, A4, A5, A6, A7, A8, A9, A10, A11, A12, A13, A14, A15, Year, R1, R2, R3, R4, R5, R6, R7, R8, R9, R10, R11, R12, R13, R14, R15, T> _year(
			ReversibleValueValidator<Year, T> validator) {
		return new ReversibleArguments16ValidatorBuilder.Added<>(this.d1, this.d2, this.d3, this.d4, this.d5, this.d6,
				this.d7, this.d8, this.d9, this.d10, this.d11, this.d12, this.d13, this.d14, this.d15,
				ReversibleArgumentDefinition.value(Year.class, validator));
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
	public <T extends @Nullable Object> ReversibleArguments16ValidatorBuilder.AddedNullAccepting<A1, A2, A3, A4, A5, A6, A7, A8, A9, A10, A11, A12, A13, A14, A15, Year, R1, R2, R3, R4, R5, R6, R7, R8, R9, R10, R11, R12, R13, R14, R15, T> _year(
			ReversibleValueValidator.NullAccepting<Year, T> validator) {
		return new ReversibleArguments16ValidatorBuilder.AddedNullAccepting<>(this.d1, this.d2, this.d3, this.d4,
				this.d5, this.d6, this.d7, this.d8, this.d9, this.d10, this.d11, this.d12, this.d13, this.d14, this.d15,
				ReversibleArgumentDefinition.value(Year.class, validator));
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
	public ReversibleArguments16ValidatorBuilder.Added<A1, A2, A3, A4, A5, A6, A7, A8, A9, A10, A11, A12, A13, A14, A15, Year, R1, R2, R3, R4, R5, R6, R7, R8, R9, R10, R11, R12, R13, R14, R15, Year> _year(
			String name, Function<YearConstraint<Arguments1<Year>>, YearConstraint<Arguments1<Year>>> constraints) {
		return new ReversibleArguments16ValidatorBuilder.Added<>(this.d1, this.d2, this.d3, this.d4, this.d5, this.d6,
				this.d7, this.d8, this.d9, this.d10, this.d11, this.d12, this.d13, this.d14, this.d15,
				ReversibleArgumentDefinition.value(name, Year.class,
						YearValidatorBuilder.of(name, constraints).build()));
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
	public ReversibleArguments16ValidatorBuilder.Added<A1, A2, A3, A4, A5, A6, A7, A8, A9, A10, A11, A12, A13, A14, A15, Year, R1, R2, R3, R4, R5, R6, R7, R8, R9, R10, R11, R12, R13, R14, R15, Year> _year(
			String name) {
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
	public <T extends @Nullable Object> ReversibleArguments16ValidatorBuilder.Added<A1, A2, A3, A4, A5, A6, A7, A8, A9, A10, A11, A12, A13, A14, A15, ZonedDateTime, R1, R2, R3, R4, R5, R6, R7, R8, R9, R10, R11, R12, R13, R14, R15, T> _zonedDateTime(
			ReversibleValueValidator<ZonedDateTime, T> validator) {
		return new ReversibleArguments16ValidatorBuilder.Added<>(this.d1, this.d2, this.d3, this.d4, this.d5, this.d6,
				this.d7, this.d8, this.d9, this.d10, this.d11, this.d12, this.d13, this.d14, this.d15,
				ReversibleArgumentDefinition.value(ZonedDateTime.class, validator));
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
	public <T extends @Nullable Object> ReversibleArguments16ValidatorBuilder.AddedNullAccepting<A1, A2, A3, A4, A5, A6, A7, A8, A9, A10, A11, A12, A13, A14, A15, ZonedDateTime, R1, R2, R3, R4, R5, R6, R7, R8, R9, R10, R11, R12, R13, R14, R15, T> _zonedDateTime(
			ReversibleValueValidator.NullAccepting<ZonedDateTime, T> validator) {
		return new ReversibleArguments16ValidatorBuilder.AddedNullAccepting<>(this.d1, this.d2, this.d3, this.d4,
				this.d5, this.d6, this.d7, this.d8, this.d9, this.d10, this.d11, this.d12, this.d13, this.d14, this.d15,
				ReversibleArgumentDefinition.value(ZonedDateTime.class, validator));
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
	public ReversibleArguments16ValidatorBuilder.Added<A1, A2, A3, A4, A5, A6, A7, A8, A9, A10, A11, A12, A13, A14, A15, ZonedDateTime, R1, R2, R3, R4, R5, R6, R7, R8, R9, R10, R11, R12, R13, R14, R15, ZonedDateTime> _zonedDateTime(
			String name,
			Function<ZonedDateTimeConstraint<Arguments1<ZonedDateTime>>, ZonedDateTimeConstraint<Arguments1<ZonedDateTime>>> constraints) {
		return new ReversibleArguments16ValidatorBuilder.Added<>(this.d1, this.d2, this.d3, this.d4, this.d5, this.d6,
				this.d7, this.d8, this.d9, this.d10, this.d11, this.d12, this.d13, this.d14, this.d15,
				ReversibleArgumentDefinition.value(name, ZonedDateTime.class,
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
	public ReversibleArguments16ValidatorBuilder.Added<A1, A2, A3, A4, A5, A6, A7, A8, A9, A10, A11, A12, A13, A14, A15, ZonedDateTime, R1, R2, R3, R4, R5, R6, R7, R8, R9, R10, R11, R12, R13, R14, R15, ZonedDateTime> _zonedDateTime(
			String name) {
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
	public <T1, T2 extends @Nullable Object> ReversibleArguments16ValidatorBuilder.Added<A1, A2, A3, A4, A5, A6, A7, A8, A9, A10, A11, A12, A13, A14, A15, T1, R1, R2, R3, R4, R5, R6, R7, R8, R9, R10, R11, R12, R13, R14, R15, T2> _object(
			String name, ReversibleValueValidator<T1, T2> validator) {
		return new ReversibleArguments16ValidatorBuilder.Added<>(this.d1, this.d2, this.d3, this.d4, this.d5, this.d6,
				this.d7, this.d8, this.d9, this.d10, this.d11, this.d12, this.d13, this.d14, this.d15,
				ReversibleArgumentDefinition.object(name, validator));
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
	public <T1, T2 extends @Nullable Object> ReversibleArguments16ValidatorBuilder.AddedNullAccepting<A1, A2, A3, A4, A5, A6, A7, A8, A9, A10, A11, A12, A13, A14, A15, T1, R1, R2, R3, R4, R5, R6, R7, R8, R9, R10, R11, R12, R13, R14, R15, T2> _object(
			String name, ReversibleValueValidator.NullAccepting<T1, T2> validator) {
		return new ReversibleArguments16ValidatorBuilder.AddedNullAccepting<>(this.d1, this.d2, this.d3, this.d4,
				this.d5, this.d6, this.d7, this.d8, this.d9, this.d10, this.d11, this.d12, this.d13, this.d14, this.d15,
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
	public <T1, T2 extends @Nullable Object> ReversibleArguments16ValidatorBuilder.Added<A1, A2, A3, A4, A5, A6, A7, A8, A9, A10, A11, A12, A13, A14, A15, T1, R1, R2, R3, R4, R5, R6, R7, R8, R9, R10, R11, R12, R13, R14, R15, T2> _property(
			ConstraintMeta<?, ? extends T2> meta, ReversibleValueValidator<T1, T2> validator) {
		return new ReversibleArguments16ValidatorBuilder.Added<>(this.d1, this.d2, this.d3, this.d4, this.d5, this.d6,
				this.d7, this.d8, this.d9, this.d10, this.d11, this.d12, this.d13, this.d14, this.d15,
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
	public <T1, T2 extends @Nullable Object> ReversibleArguments16ValidatorBuilder.AddedNullAccepting<A1, A2, A3, A4, A5, A6, A7, A8, A9, A10, A11, A12, A13, A14, A15, T1, R1, R2, R3, R4, R5, R6, R7, R8, R9, R10, R11, R12, R13, R14, R15, T2> _property(
			ConstraintMeta<?, ? extends T2> meta, ReversibleValueValidator.NullAccepting<T1, T2> validator) {
		return new ReversibleArguments16ValidatorBuilder.AddedNullAccepting<>(this.d1, this.d2, this.d3, this.d4,
				this.d5, this.d6, this.d7, this.d8, this.d9, this.d10, this.d11, this.d12, this.d13, this.d14, this.d15,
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
	public <E, T extends @Nullable Object> ReversibleArguments16ValidatorBuilder.KeyedList<A1, A2, A3, A4, A5, A6, A7, A8, A9, A10, A11, A12, A13, A14, A15, E, R1, R2, R3, R4, R5, R6, R7, R8, R9, R10, R11, R12, R13, R14, R15, T> _list(
			String name, ReversibleValueValidator<E, T> elementValidator) {
		return new ReversibleArguments16ValidatorBuilder.KeyedList<>(this.d1, this.d2, this.d3, this.d4, this.d5,
				this.d6, this.d7, this.d8, this.d9, this.d10, this.d11, this.d12, this.d13, this.d14, this.d15,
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
	public <E, T extends @Nullable Object> ReversibleArguments16ValidatorBuilder.KeyedList<A1, A2, A3, A4, A5, A6, A7, A8, A9, A10, A11, A12, A13, A14, A15, E, R1, R2, R3, R4, R5, R6, R7, R8, R9, R10, R11, R12, R13, R14, R15, T> _list(
			String name, ReversibleValueValidator<E, T> elementValidator,
			Function<CollectionConstraint<Arguments1<List<T>>, List<T>, T>, CollectionConstraint<Arguments1<List<T>>, List<T>, T>> constraints) {
		return new ReversibleArguments16ValidatorBuilder.KeyedList<>(this.d1, this.d2, this.d3, this.d4, this.d5,
				this.d6, this.d7, this.d8, this.d9, this.d10, this.d11, this.d12, this.d13, this.d14, this.d15,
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
	public <V, T extends @Nullable Object> ReversibleArguments16ValidatorBuilder.Added<A1, A2, A3, A4, A5, A6, A7, A8, A9, A10, A11, A12, A13, A14, A15, Map<String, ? extends @Nullable V>, R1, R2, R3, R4, R5, R6, R7, R8, R9, R10, R11, R12, R13, R14, R15, Map<String, T>> _map(
			String name, ReversibleValueValidator<V, T> valueValidator) {
		return new ReversibleArguments16ValidatorBuilder.Added<>(this.d1, this.d2, this.d3, this.d4, this.d5, this.d6,
				this.d7, this.d8, this.d9, this.d10, this.d11, this.d12, this.d13, this.d14, this.d15,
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
	public <V, T extends @Nullable Object> ReversibleArguments16ValidatorBuilder.Added<A1, A2, A3, A4, A5, A6, A7, A8, A9, A10, A11, A12, A13, A14, A15, Map<String, ? extends @Nullable V>, R1, R2, R3, R4, R5, R6, R7, R8, R9, R10, R11, R12, R13, R14, R15, Map<String, T>> _map(
			String name, ReversibleValueValidator<V, T> valueValidator,
			Function<MapConstraint<Arguments1<Map<String, T>>, String, T>, MapConstraint<Arguments1<Map<String, T>>, String, T>> constraints) {
		return new ReversibleArguments16ValidatorBuilder.Added<>(this.d1, this.d2, this.d3, this.d4, this.d5, this.d6,
				this.d7, this.d8, this.d9, this.d10, this.d11, this.d12, this.d13, this.d14, this.d15,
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
	public <T extends @Nullable Object> ReversibleArguments16ValidatorBuilder.Modifiable<A1, A2, A3, A4, A5, A6, A7, A8, A9, A10, A11, A12, A13, A14, A15, Map<String, ? extends @Nullable Object>, R1, R2, R3, R4, R5, R6, R7, R8, R9, R10, R11, R12, R13, R14, R15, T> _embedded(
			ReversibleValueValidator<Map<String, ? extends @Nullable Object>, T> validator) {
		return new ReversibleArguments16ValidatorBuilder.Modifiable<>(this.d1, this.d2, this.d3, this.d4, this.d5,
				this.d6, this.d7, this.d8, this.d9, this.d10, this.d11, this.d12, this.d13, this.d14, this.d15,
				ReversibleArgumentDefinition.embedded(validator));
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
	public <V, T extends @Nullable Object> ReversibleArguments16ValidatorBuilder.Rest<A1, A2, A3, A4, A5, A6, A7, A8, A9, A10, A11, A12, A13, A14, A15, Map<String, ? extends @Nullable V>, R1, R2, R3, R4, R5, R6, R7, R8, R9, R10, R11, R12, R13, R14, R15, Map<String, T>> _rest(
			ReversibleValueValidator<V, T> valueValidator) {
		return new ReversibleArguments16ValidatorBuilder.Rest<>(new ReversibleArguments16ValidatorBuilder<>(this.d1,
				this.d2, this.d3, this.d4, this.d5, this.d6, this.d7, this.d8, this.d9, this.d10, this.d11, this.d12,
				this.d13, this.d14, this.d15, ReversibleArgumentDefinition.rest(valueValidator)));
	}

	/**
	 * Adds the next argument as a {@code Map} of the properties that no other argument is
	 * defined for, whose values are taken as they are.
	 * @return a builder that creates the validator
	 * @since 0.18.0
	 * @see #_rest(ReversibleValueValidator)
	 */
	public ReversibleArguments16ValidatorBuilder.Rest<A1, A2, A3, A4, A5, A6, A7, A8, A9, A10, A11, A12, A13, A14, A15, Map<String, ?>, R1, R2, R3, R4, R5, R6, R7, R8, R9, R10, R11, R12, R13, R14, R15, Map<String, @Nullable Object>> _rest() {
		return new ReversibleArguments16ValidatorBuilder.Rest<>(new ReversibleArguments16ValidatorBuilder<>(this.d1,
				this.d2, this.d3, this.d4, this.d5, this.d6, this.d7, this.d8, this.d9, this.d10, this.d11, this.d12,
				this.d13, this.d14, this.d15, ReversibleArgumentDefinition.rest()));
	}

	/**
	 * Builds an {@link Arguments15Validator} from the added arguments and the given
	 * function.
	 *
	 * <p>
	 * The function is applied only when all arguments are valid. The validator describes
	 * its arguments as {@link am.ik.yavi.core.ValueDescription.Properties} with one
	 * property per argument; an argument added without a name is named as
	 * {@link am.ik.yavi.core.ValueDescription.Properties#ofArguments} states.
	 * @param <X> type of the result
	 * @param f function that creates the result from the validated values
	 * @return a new arguments validator
	 * @throws IllegalArgumentException if two arguments have the same name
	 * @since 0.18.0
	 */
	public <X extends @Nullable Object> Arguments15Validator<A1, A2, A3, A4, A5, A6, A7, A8, A9, A10, A11, A12, A13, A14, A15, X> apply(
			Function15<? super R1, ? super R2, ? super R3, ? super R4, ? super R5, ? super R6, ? super R7, ? super R8, ? super R9, ? super R10, ? super R11, ? super R12, ? super R13, ? super R14, ? super R15, ? extends X> f) {
		return ArgumentsValidators
			.split(this.d1.validator(), this.d2.validator(), this.d3.validator(), this.d4.validator(),
					this.d5.validator(), this.d6.validator(), this.d7.validator(), this.d8.validator(),
					this.d9.validator(), this.d10.validator(), this.d11.validator(), this.d12.validator(),
					this.d13.validator(), this.d14.validator(), this.d15.validator())
			.<X>apply(f)
			.describedAs(ReversibleArgumentDefinition.describe(this.d1, this.d2, this.d3, this.d4, this.d5, this.d6,
					this.d7, this.d8, this.d9, this.d10, this.d11, this.d12, this.d13, this.d14, this.d15));
	}

	/**
	 * Builds an {@link Arguments15Validator} from the added arguments and the given
	 * function, which validates the arguments together and returns the result or the
	 * violations. This is {@link #apply} for a function that can fail, such as a factory
	 * method that checks a rule across the arguments.
	 *
	 * <p>
	 * The function is applied only when all arguments are valid. A violation it reports
	 * is located relative to the arguments: one with an empty name, as
	 * {@link Validated#failureWith(am.ik.yavi.core.ViolationMessage, Object...)} creates,
	 * is reported on the arguments as a whole. The function is not given the locale of
	 * the validation, so its violations are reported with that locale, whichever locale
	 * they were created with.
	 * @param <X> type of the result
	 * @param f function that creates the result from the validated values or reports
	 * violations
	 * @return a new arguments validator
	 * @since 0.18.0
	 */
	public <X extends @Nullable Object> Arguments15Validator<A1, A2, A3, A4, A5, A6, A7, A8, A9, A10, A11, A12, A13, A14, A15, X> flatApply(
			Function15<? super R1, ? super R2, ? super R3, ? super R4, ? super R5, ? super R6, ? super R7, ? super R8, ? super R9, ? super R10, ? super R11, ? super R12, ? super R13, ? super R14, ? super R15, ? extends Validated<? extends X>> f) {
		return ArgumentsValidators
			.split(this.d1.validator(), this.d2.validator(), this.d3.validator(), this.d4.validator(),
					this.d5.validator(), this.d6.validator(), this.d7.validator(), this.d8.validator(),
					this.d9.validator(), this.d10.validator(), this.d11.validator(), this.d12.validator(),
					this.d13.validator(), this.d14.validator(), this.d15.validator())
			.<Validated<? extends X>>apply(f)
			.<X>andThen((validated, locale, constraintContext) -> Validated.of(Objects.requireNonNull(validated)))
			.describedAs(ReversibleArgumentDefinition.describe(this.d1, this.d2, this.d3, this.d4, this.d5, this.d6,
					this.d7, this.d8, this.d9, this.d10, this.d11, this.d12, this.d13, this.d14, this.d15));
	}

	/**
	 * Builds a {@link ObjectInputValidator} that reads the added arguments from a
	 * {@code Map<String, Object>}, such as a parsed JSON object, by their names and
	 * creates the result with the given function.
	 *
	 * <p>
	 * Each value of the map must represent the type of its argument (see
	 * {@link ValueValidator#untyped(Class)}) and is then validated like the argument. An
	 * absent key is validated like {@code null}, unless the argument is added with
	 * {@code required()}, {@code rejectingNull()} or {@code presence()}, and an unknown
	 * key is ignored; see {@link ObjectInputValidator} for the violations of absent keys
	 * and for rejecting unknown keys. An {@code _embedded} argument reads the map itself
	 * and a {@code _rest} argument the keys that no other argument defines. A nested
	 * {@code _object}, {@code _list} or {@code _map} argument reads a map or a list whose
	 * content is checked by the {@linkplain ValueValidator#untyped() untyped} counterpart
	 * of its validator, so a nested object is added with another
	 * {@code ObjectInputValidator}.
	 *
	 * <p>
	 * The returned validator also gives the validator of typed arguments of the same
	 * schema with {@link ObjectInputValidator.WithArguments#toArgumentsValidator()},
	 * which is what {@link #apply} builds with the same function.
	 * @param <X> type of the result
	 * @param f function that creates the result from the validated values
	 * @return a new object input validator, which ignores unknown keys unless it is told
	 * to reject them and gives the validator of typed arguments
	 * @throws IllegalStateException if an argument has no name, or if it is added with a
	 * value validator that does not know its input type
	 * @throws IllegalArgumentException if two arguments define a property of the same
	 * name
	 * @since 0.18.0
	 */
	@SuppressWarnings("unchecked")
	public <X extends @Nullable Object> ObjectInputValidator.WithArguments<Arguments15Validator<A1, A2, A3, A4, A5, A6, A7, A8, A9, A10, A11, A12, A13, A14, A15, X>, X> fromMap(
			Function15<? super R1, ? super R2, ? super R3, ? super R4, ? super R5, ? super R6, ? super R7, ? super R8, ? super R9, ? super R10, ? super R11, ? super R12, ? super R13, ? super R14, ? super R15, ? extends X> f) {
		return ObjectInputValidator.WithArguments.of(
				ObjectInputValidator.of(List.of(this.d1.part(1), this.d2.part(2), this.d3.part(3), this.d4.part(4),
						this.d5.part(5), this.d6.part(6), this.d7.part(7), this.d8.part(8), this.d9
							.part(9),
						this.d10.part(10), this.d11.part(11), this.d12.part(12), this.d13.part(13), this.d14.part(14),
						this.d15.part(15)),
						values -> f.apply((R1) values.get(0), (R2) values.get(1), (R3) values.get(2),
								(R4) values.get(3), (R5) values.get(4), (R6) values.get(5), (R7) values.get(6),
								(R8) values.get(7), (R9) values.get(8), (R10) values.get(9), (R11) values.get(10),
								(R12) values.get(11), (R13) values.get(12), (R14) values.get(13),
								(R15) values.get(14))),
				this.apply(f), (validator, constraints) -> ArgumentsValidators.constrained(validator, constraints));
	}

	/**
	 * Builds a {@link ObjectInputValidator} that reads the added arguments like
	 * {@link #fromMap} and creates the result with the given function, which validates
	 * the arguments together and returns the result or the violations. This is
	 * {@code fromMap} for a function that can fail, such as a factory method that checks
	 * a rule across the properties.
	 *
	 * <p>
	 * The function is applied only when all arguments are valid. A violation it reports
	 * is located relative to the map: one with an empty name, as
	 * {@link Validated#failureWith(am.ik.yavi.core.ViolationMessage, Object...)} creates,
	 * is reported on the map itself and takes the name of the property the validator is
	 * applied to. Read another tree model with
	 * {@code flatFromMap(f).readingWith(reader)}. The function is not given the locale of
	 * the validation, so its violations are reported with that locale, whichever locale
	 * they were created with.
	 *
	 * <p>
	 * The returned validator also gives the validator of typed arguments of the same
	 * schema with {@link ObjectInputValidator.WithArguments#toArgumentsValidator()},
	 * which is what {@link #flatApply} builds with the same function.
	 * @param <X> type of the result
	 * @param f function that creates the result from the validated values or reports
	 * violations
	 * @return a new object input validator that gives the validator of typed arguments
	 * @throws IllegalStateException as {@link #fromMap} does
	 * @throws IllegalArgumentException as {@link #fromMap} does
	 * @since 0.18.0
	 */
	@SuppressWarnings("unchecked")
	public <X extends @Nullable Object> ObjectInputValidator.WithArguments<Arguments15Validator<A1, A2, A3, A4, A5, A6, A7, A8, A9, A10, A11, A12, A13, A14, A15, X>, X> flatFromMap(
			Function15<? super R1, ? super R2, ? super R3, ? super R4, ? super R5, ? super R6, ? super R7, ? super R8, ? super R9, ? super R10, ? super R11, ? super R12, ? super R13, ? super R14, ? super R15, ? extends Validated<? extends X>> f) {
		return ObjectInputValidator.WithArguments.of(
				ObjectInputValidator.flatOf(List.of(this.d1.part(1), this.d2.part(2), this.d3.part(3), this.d4.part(4),
						this.d5.part(5), this.d6.part(6), this.d7.part(7), this.d8.part(8), this.d9
							.part(9),
						this.d10.part(10), this.d11.part(11), this.d12.part(12), this.d13.part(13), this.d14.part(14),
						this.d15.part(15)),
						values -> f.apply((R1) values.get(0), (R2) values.get(1), (R3) values.get(2),
								(R4) values.get(3), (R5) values.get(4), (R6) values.get(5), (R7) values.get(6),
								(R8) values.get(7), (R9) values.get(8), (R10) values.get(9), (R11) values.get(10),
								(R12) values.get(11), (R13) values.get(12), (R14) values.get(13),
								(R15) values.get(14))),
				this.flatApply(f), (validator, constraints) -> ArgumentsValidators.constrained(validator, constraints));
	}

	/**
	 * Builds a validator that reads the added arguments from an object of the given
	 * reader, such as a node of the tree model of a JSON library, by their names and
	 * creates the result with the given function. The tree is read as it is, without
	 * being copied to a map.
	 *
	 * <p>
	 * This is {@code fromMap(f).readingWith(reader)}: the rules are those of
	 * {@link #fromMap}, and the reader is applied to the nested validators too, whatever
	 * input they were built for.
	 * @param <N> the type of the nodes
	 * @param <X> type of the result
	 * @param reader the reader of the nodes
	 * @param f function that creates the result from the validated values
	 * @return a new validator of a node
	 * @throws IllegalStateException if an argument has no name, or if its input type is
	 * unknown
	 * @throws UnsupportedOperationException if a nested validator does not know its input
	 * type
	 * @since 0.18.0
	 * @see ValueValidator#readingWith(InputReader)
	 */
	public <N, X extends @Nullable Object> ValueValidator<N, X> from(InputReader<N> reader,
			Function15<? super R1, ? super R2, ? super R3, ? super R4, ? super R5, ? super R6, ? super R7, ? super R8, ? super R9, ? super R10, ? super R11, ? super R12, ? super R13, ? super R14, ? super R15, ? extends X> f) {
		return this.<X>fromMap(f).readingWith(reader);
	}

	/**
	 * Builds a {@link ObjectInputValidator.Reversible} that reads the added arguments
	 * like {@link #fromMap} and also writes the result back as the map that it is read
	 * from, with {@link ObjectInputValidator.Reversible#toMap(Object) toMap}. Each
	 * accessor returns the validated value of the argument at its position from the
	 * result, so a record is given its constructor and its accessors:
	 *
	 * <pre>{@code
	 * ObjectInputValidator.Reversible<User> validator = Yavi.reversibleSchema()
	 *     ._string("name", c -> c.notBlank())
	 *     ._integer("age").optional()
	 *     .fromMapReversible(User::new, User::name, User::age);
	 * validator.toMap(new User("Taro", Optional.empty())); // {name=Taro, age=null}
	 * }</pre>
	 *
	 * <p>
	 * Every argument of this builder can be written back, because only an argument of
	 * constraints or of a {@link ReversibleValueValidator} can be added to it. What is
	 * written for an argument is stated in {@link ObjectInputValidator.Reversible}.
	 *
	 * <p>
	 * The returned validator also gives the validator of typed arguments of the same
	 * schema with
	 * {@link ObjectInputValidator.Reversible.WithArguments#toArgumentsValidator()}, which
	 * is what {@link #apply} builds with the same function.
	 * @param <X> type of the result
	 * @param f function that creates the result from the validated values
	 * @param accessor1 returns the validated value of the argument at position 1 from the
	 * result
	 * @param accessor2 returns the validated value of the argument at position 2 from the
	 * result
	 * @param accessor3 returns the validated value of the argument at position 3 from the
	 * result
	 * @param accessor4 returns the validated value of the argument at position 4 from the
	 * result
	 * @param accessor5 returns the validated value of the argument at position 5 from the
	 * result
	 * @param accessor6 returns the validated value of the argument at position 6 from the
	 * result
	 * @param accessor7 returns the validated value of the argument at position 7 from the
	 * result
	 * @param accessor8 returns the validated value of the argument at position 8 from the
	 * result
	 * @param accessor9 returns the validated value of the argument at position 9 from the
	 * result
	 * @param accessor10 returns the validated value of the argument at position 10 from
	 * the result
	 * @param accessor11 returns the validated value of the argument at position 11 from
	 * the result
	 * @param accessor12 returns the validated value of the argument at position 12 from
	 * the result
	 * @param accessor13 returns the validated value of the argument at position 13 from
	 * the result
	 * @param accessor14 returns the validated value of the argument at position 14 from
	 * the result
	 * @param accessor15 returns the validated value of the argument at position 15 from
	 * the result
	 * @return a new object input validator that also writes the result back and gives the
	 * validator of typed arguments
	 * @throws IllegalStateException as {@link #fromMap} does
	 * @throws IllegalArgumentException as {@link #fromMap} does
	 * @since 0.18.0
	 */
	@SuppressWarnings("unchecked")
	public <X> ObjectInputValidator.Reversible.WithArguments<Arguments15Validator<A1, A2, A3, A4, A5, A6, A7, A8, A9, A10, A11, A12, A13, A14, A15, X>, X> fromMapReversible(
			Function15<? super R1, ? super R2, ? super R3, ? super R4, ? super R5, ? super R6, ? super R7, ? super R8, ? super R9, ? super R10, ? super R11, ? super R12, ? super R13, ? super R14, ? super R15, ? extends X> f,
			Function<? super X, ? extends R1> accessor1, Function<? super X, ? extends R2> accessor2,
			Function<? super X, ? extends R3> accessor3, Function<? super X, ? extends R4> accessor4,
			Function<? super X, ? extends R5> accessor5, Function<? super X, ? extends R6> accessor6,
			Function<? super X, ? extends R7> accessor7, Function<? super X, ? extends R8> accessor8,
			Function<? super X, ? extends R9> accessor9, Function<? super X, ? extends R10> accessor10,
			Function<? super X, ? extends R11> accessor11, Function<? super X, ? extends R12> accessor12,
			Function<? super X, ? extends R13> accessor13, Function<? super X, ? extends R14> accessor14,
			Function<? super X, ? extends R15> accessor15) {
		return ObjectInputValidator.Reversible.WithArguments.of(ObjectInputValidator.ofReversible(
				List.of(this.d1.part(1, accessor1), this.d2.part(2, accessor2), this.d3.part(3, accessor3),
						this.d4.part(4, accessor4), this.d5.part(5, accessor5), this.d6.part(6, accessor6),
						this.d7.part(7, accessor7), this.d8.part(8, accessor8), this.d9.part(9, accessor9), this.d10
							.part(10, accessor10),
						this.d11.part(11, accessor11), this.d12.part(12, accessor12), this.d13.part(13, accessor13),
						this.d14.part(14, accessor14), this.d15.part(15, accessor15)),
				values -> f.apply((R1) values.get(0), (R2) values.get(1), (R3) values.get(2), (R4) values.get(3),
						(R5) values.get(4), (R6) values.get(5), (R7) values.get(6), (R8) values.get(7),
						(R9) values.get(8), (R10) values.get(9), (R11) values.get(10), (R12) values.get(11),
						(R13) values.get(12), (R14) values.get(13), (R15) values.get(14))),
				this.apply(f), (validator, constraints) -> ArgumentsValidators.constrained(validator, constraints));
	}

	/**
	 * Builds a {@link ObjectInputValidator.Reversible} like {@link #fromMapReversible}
	 * that creates the result with the given function that can fail, as
	 * {@link #flatFromMap} does.
	 *
	 * <p>
	 * The returned validator also gives the validator of typed arguments of the same
	 * schema with
	 * {@link ObjectInputValidator.Reversible.WithArguments#toArgumentsValidator()}, which
	 * is what {@link #flatApply} builds with the same function.
	 * @param <X> type of the result
	 * @param f function that creates the result from the validated values or reports
	 * violations
	 * @param accessor1 returns the validated value of the argument at position 1 from the
	 * result
	 * @param accessor2 returns the validated value of the argument at position 2 from the
	 * result
	 * @param accessor3 returns the validated value of the argument at position 3 from the
	 * result
	 * @param accessor4 returns the validated value of the argument at position 4 from the
	 * result
	 * @param accessor5 returns the validated value of the argument at position 5 from the
	 * result
	 * @param accessor6 returns the validated value of the argument at position 6 from the
	 * result
	 * @param accessor7 returns the validated value of the argument at position 7 from the
	 * result
	 * @param accessor8 returns the validated value of the argument at position 8 from the
	 * result
	 * @param accessor9 returns the validated value of the argument at position 9 from the
	 * result
	 * @param accessor10 returns the validated value of the argument at position 10 from
	 * the result
	 * @param accessor11 returns the validated value of the argument at position 11 from
	 * the result
	 * @param accessor12 returns the validated value of the argument at position 12 from
	 * the result
	 * @param accessor13 returns the validated value of the argument at position 13 from
	 * the result
	 * @param accessor14 returns the validated value of the argument at position 14 from
	 * the result
	 * @param accessor15 returns the validated value of the argument at position 15 from
	 * the result
	 * @return a new object input validator that also writes the result back and gives the
	 * validator of typed arguments
	 * @throws IllegalStateException as {@link #fromMap} does
	 * @throws IllegalArgumentException as {@link #fromMap} does
	 * @since 0.18.0
	 */
	@SuppressWarnings("unchecked")
	public <X> ObjectInputValidator.Reversible.WithArguments<Arguments15Validator<A1, A2, A3, A4, A5, A6, A7, A8, A9, A10, A11, A12, A13, A14, A15, X>, X> flatFromMapReversible(
			Function15<? super R1, ? super R2, ? super R3, ? super R4, ? super R5, ? super R6, ? super R7, ? super R8, ? super R9, ? super R10, ? super R11, ? super R12, ? super R13, ? super R14, ? super R15, ? extends Validated<? extends X>> f,
			Function<? super X, ? extends R1> accessor1, Function<? super X, ? extends R2> accessor2,
			Function<? super X, ? extends R3> accessor3, Function<? super X, ? extends R4> accessor4,
			Function<? super X, ? extends R5> accessor5, Function<? super X, ? extends R6> accessor6,
			Function<? super X, ? extends R7> accessor7, Function<? super X, ? extends R8> accessor8,
			Function<? super X, ? extends R9> accessor9, Function<? super X, ? extends R10> accessor10,
			Function<? super X, ? extends R11> accessor11, Function<? super X, ? extends R12> accessor12,
			Function<? super X, ? extends R13> accessor13, Function<? super X, ? extends R14> accessor14,
			Function<? super X, ? extends R15> accessor15) {
		return ObjectInputValidator.Reversible.WithArguments.of(ObjectInputValidator.flatOfReversible(
				List.of(this.d1.part(1, accessor1), this.d2.part(2, accessor2), this.d3.part(3, accessor3),
						this.d4.part(4, accessor4), this.d5.part(5, accessor5), this.d6.part(6, accessor6),
						this.d7.part(7, accessor7), this.d8.part(8, accessor8), this.d9.part(9, accessor9), this.d10
							.part(10, accessor10),
						this.d11.part(11, accessor11), this.d12.part(12, accessor12), this.d13.part(13, accessor13),
						this.d14.part(14, accessor14), this.d15.part(15, accessor15)),
				values -> f.apply((R1) values.get(0), (R2) values.get(1), (R3) values.get(2), (R4) values.get(3),
						(R5) values.get(4), (R6) values.get(5), (R7) values.get(6), (R8) values.get(7),
						(R9) values.get(8), (R10) values.get(9), (R11) values.get(10), (R12) values.get(11),
						(R13) values.get(12), (R14) values.get(13), (R15) values.get(14))),
				this.flatApply(f), (validator, constraints) -> ArgumentsValidators.constrained(validator, constraints));
	}

	/**
	 * The builder after an argument that reads the same map as the other arguments is
	 * added with {@code _embedded}: the modifiers apply to that argument.
	 *
	 * <p>
	 * Each of {@code optional()}, {@code nullable()}, {@code defaultValue},
	 * {@code recover} and {@code recoverWith} decides what {@code null} produces, before
	 * the argument is validated, so only the last one written would. The builders
	 * returned by the modifiers therefore offer only what still has an effect:
	 * {@code recover} after {@code optional()} or {@code nullable()}, to replace an
	 * invalid value with an empty {@code Optional} or {@code null}, and
	 * {@code optional()}, {@code nullable()} or {@code defaultValue} after
	 * {@code recover}, to produce something else than the fallback for {@code null}.
	 *
	 * @param <A1> type of the first argument
	 * @param <A2> type of argument at position 2
	 * @param <A3> type of argument at position 3
	 * @param <A4> type of argument at position 4
	 * @param <A5> type of argument at position 5
	 * @param <A6> type of argument at position 6
	 * @param <A7> type of argument at position 7
	 * @param <A8> type of argument at position 8
	 * @param <A9> type of argument at position 9
	 * @param <A10> type of argument at position 10
	 * @param <A11> type of argument at position 11
	 * @param <A12> type of argument at position 12
	 * @param <A13> type of argument at position 13
	 * @param <A14> type of argument at position 14
	 * @param <A15> type of argument at position 15
	 * @param <R1> type of the validated value of the first argument
	 * @param <R2> type of the validated value of argument at position 2
	 * @param <R3> type of the validated value of argument at position 3
	 * @param <R4> type of the validated value of argument at position 4
	 * @param <R5> type of the validated value of argument at position 5
	 * @param <R6> type of the validated value of argument at position 6
	 * @param <R7> type of the validated value of argument at position 7
	 * @param <R8> type of the validated value of argument at position 8
	 * @param <R9> type of the validated value of argument at position 9
	 * @param <R10> type of the validated value of argument at position 10
	 * @param <R11> type of the validated value of argument at position 11
	 * @param <R12> type of the validated value of argument at position 12
	 * @param <R13> type of the validated value of argument at position 13
	 * @param <R14> type of the validated value of argument at position 14
	 * @param <R15> type of the validated value of argument at position 15
	 * @since 0.18.0
	 */
	public static final class Modifiable<A1, A2, A3, A4, A5, A6, A7, A8, A9, A10, A11, A12, A13, A14, A15, R1 extends @Nullable Object, R2 extends @Nullable Object, R3 extends @Nullable Object, R4 extends @Nullable Object, R5 extends @Nullable Object, R6 extends @Nullable Object, R7 extends @Nullable Object, R8 extends @Nullable Object, R9 extends @Nullable Object, R10 extends @Nullable Object, R11 extends @Nullable Object, R12 extends @Nullable Object, R13 extends @Nullable Object, R14 extends @Nullable Object, R15 extends @Nullable Object>
			extends
			ReversibleArguments15ValidatorBuilder<A1, A2, A3, A4, A5, A6, A7, A8, A9, A10, A11, A12, A13, A14, A15, R1, R2, R3, R4, R5, R6, R7, R8, R9, R10, R11, R12, R13, R14, R15> {

		Modifiable(ReversibleArgumentDefinition<A1, R1> d1, ReversibleArgumentDefinition<A2, R2> d2,
				ReversibleArgumentDefinition<A3, R3> d3, ReversibleArgumentDefinition<A4, R4> d4,
				ReversibleArgumentDefinition<A5, R5> d5, ReversibleArgumentDefinition<A6, R6> d6,
				ReversibleArgumentDefinition<A7, R7> d7, ReversibleArgumentDefinition<A8, R8> d8,
				ReversibleArgumentDefinition<A9, R9> d9, ReversibleArgumentDefinition<A10, R10> d10,
				ReversibleArgumentDefinition<A11, R11> d11, ReversibleArgumentDefinition<A12, R12> d12,
				ReversibleArgumentDefinition<A13, R13> d13, ReversibleArgumentDefinition<A14, R14> d14,
				ReversibleArgumentDefinition<A15, R15> d15) {
			super(d1, d2, d3, d4, d5, d6, d7, d8, d9, d10, d11, d12, d13, d14, d15);
		}

		/**
		 * Accepts a {@code null} value for the last added argument as an absent value.
		 *
		 * <p>
		 * A {@code null} value succeeds with an empty {@link Optional} and the
		 * constraints of the argument, such as {@code notNull()}, are not applied to it.
		 * Any other value is validated as before and wrapped in an {@link Optional}.
		 * @return a builder whose last argument produces an optional value
		 * @since 0.18.0
		 * @see ValueValidator#optional()
		 */
		public Recoverable<A1, A2, A3, A4, A5, A6, A7, A8, A9, A10, A11, A12, A13, A14, A15, R1, R2, R3, R4, R5, R6, R7, R8, R9, R10, R11, R12, R13, R14, Optional<@NonNull R15>> optional() {
			return new Recoverable<>(this.d1, this.d2, this.d3, this.d4, this.d5, this.d6, this.d7, this.d8, this.d9,
					this.d10, this.d11, this.d12, this.d13, this.d14, this.d15.asOptional());
		}

		/**
		 * Accepts a {@code null} value for the last added argument and produces
		 * {@code null} for it.
		 *
		 * <p>
		 * A {@code null} value succeeds with {@code null} and the constraints of the
		 * argument, such as {@code notNull()}, are not applied to it. Any other value is
		 * validated as before. The type of the validated value becomes nullable, so a
		 * nullness checker requires the function given to {@code apply} to accept
		 * {@code null} for this argument.
		 * @return a builder whose last argument accepts {@code null}
		 * @since 0.18.0
		 * @see ValueValidator#nullable()
		 */
		public Recoverable<A1, A2, A3, A4, A5, A6, A7, A8, A9, A10, A11, A12, A13, A14, A15, R1, R2, R3, R4, R5, R6, R7, R8, R9, R10, R11, R12, R13, R14, @Nullable R15> nullable() {
			return new Recoverable<>(this.d1, this.d2, this.d3, this.d4, this.d5, this.d6, this.d7, this.d8, this.d9,
					this.d10, this.d11, this.d12, this.d13, this.d14, this.d15.asNullable());
		}

		/**
		 * Produces the given value when the value of the last added argument is
		 * {@code null}.
		 *
		 * <p>
		 * A {@code null} value succeeds with the default value and the constraints of the
		 * argument are not applied to it; the default value itself is not validated. Any
		 * other value is validated as before.
		 * @param defaultValue the value produced for a {@code null} value
		 * @return a builder whose last argument falls back to the default value
		 * @throws NullPointerException if {@code defaultValue} is {@code null} although
		 * the validated value is never {@code null}, as that of constraints, a list or a
		 * map is; {@code nullable()} is what produces {@code null}
		 * @since 0.18.0
		 * @see ValueValidator#defaultValue(Object)
		 */
		public ReversibleArguments15ValidatorBuilder<A1, A2, A3, A4, A5, A6, A7, A8, A9, A10, A11, A12, A13, A14, A15, R1, R2, R3, R4, R5, R6, R7, R8, R9, R10, R11, R12, R13, R14, R15> defaultValue(
				R15 defaultValue) {
			return new ReversibleArguments15ValidatorBuilder<>(this.d1, this.d2, this.d3, this.d4, this.d5, this.d6,
					this.d7, this.d8, this.d9, this.d10, this.d11, this.d12, this.d13, this.d14,
					this.d15.withDefault(defaultValue));
		}

		/**
		 * Produces the given value when the value of the last added argument is
		 * {@code null} or invalid, so that the argument never fails.
		 *
		 * <p>
		 * A {@code null} value succeeds with the fallback and the constraints of the
		 * argument are not applied to it; the fallback itself is not validated. Every
		 * violation of any other value is replaced with the fallback, including the one
		 * of a value read from a map that does not represent the type of the argument.
		 * @param fallback the value produced instead of a failure
		 * @return a builder whose last argument falls back to the given value
		 * @throws NullPointerException if {@code fallback} is {@code null} although the
		 * validated value is never {@code null}, as that of constraints, a list, a map or
		 * {@code optional()} is; write {@code nullable()} before to recover with
		 * {@code null}
		 * @since 0.18.0
		 * @see ValueValidator#recover(Object)
		 */
		public Recovered<A1, A2, A3, A4, A5, A6, A7, A8, A9, A10, A11, A12, A13, A14, A15, R1, R2, R3, R4, R5, R6, R7, R8, R9, R10, R11, R12, R13, R14, R15> recover(
				R15 fallback) {
			return new Recovered<>(this.d1, this.d2, this.d3, this.d4, this.d5, this.d6, this.d7, this.d8, this.d9,
					this.d10, this.d11, this.d12, this.d13, this.d14, this.d15.recovering(fallback));
		}

		/**
		 * Produces the result of the given function when the value of the last added
		 * argument is {@code null} or invalid, so that the argument never fails.
		 *
		 * <p>
		 * The function is given the violations of the invalid value, and no violation for
		 * a {@code null} value, to which the constraints of the argument are not applied.
		 * It must not return {@code null} for a validated value that is never
		 * {@code null}, as that of constraints, a list, a map or {@code optional()} is:
		 * the validation then fails with {@code NullPointerException}. Write
		 * {@code nullable()} before to recover with {@code null}.
		 * @param fallback the function that produces a value from the violations
		 * @return a builder whose last argument falls back to the result of the function
		 * @since 0.18.0
		 * @see ValueValidator#recoverWith(Function)
		 */
		public Recovered<A1, A2, A3, A4, A5, A6, A7, A8, A9, A10, A11, A12, A13, A14, A15, R1, R2, R3, R4, R5, R6, R7, R8, R9, R10, R11, R12, R13, R14, R15> recoverWith(
				Function<? super ConstraintViolations, ? extends R15> fallback) {
			return new Recovered<>(this.d1, this.d2, this.d3, this.d4, this.d5, this.d6, this.d7, this.d8, this.d9,
					this.d10, this.d11, this.d12, this.d13, this.d14, this.d15.recoveringWith(fallback));
		}

	}

	/**
	 * The builder after {@code optional()} or {@code nullable()} of an argument that is
	 * not read from a key: an invalid value can still be replaced with {@code recover}.
	 *
	 * @param <A1> type of the first argument
	 * @param <A2> type of argument at position 2
	 * @param <A3> type of argument at position 3
	 * @param <A4> type of argument at position 4
	 * @param <A5> type of argument at position 5
	 * @param <A6> type of argument at position 6
	 * @param <A7> type of argument at position 7
	 * @param <A8> type of argument at position 8
	 * @param <A9> type of argument at position 9
	 * @param <A10> type of argument at position 10
	 * @param <A11> type of argument at position 11
	 * @param <A12> type of argument at position 12
	 * @param <A13> type of argument at position 13
	 * @param <A14> type of argument at position 14
	 * @param <A15> type of argument at position 15
	 * @param <R1> type of the validated value of the first argument
	 * @param <R2> type of the validated value of argument at position 2
	 * @param <R3> type of the validated value of argument at position 3
	 * @param <R4> type of the validated value of argument at position 4
	 * @param <R5> type of the validated value of argument at position 5
	 * @param <R6> type of the validated value of argument at position 6
	 * @param <R7> type of the validated value of argument at position 7
	 * @param <R8> type of the validated value of argument at position 8
	 * @param <R9> type of the validated value of argument at position 9
	 * @param <R10> type of the validated value of argument at position 10
	 * @param <R11> type of the validated value of argument at position 11
	 * @param <R12> type of the validated value of argument at position 12
	 * @param <R13> type of the validated value of argument at position 13
	 * @param <R14> type of the validated value of argument at position 14
	 * @param <R15> type of the validated value of argument at position 15
	 * @since 0.18.0
	 */
	public static final class Recoverable<A1, A2, A3, A4, A5, A6, A7, A8, A9, A10, A11, A12, A13, A14, A15, R1 extends @Nullable Object, R2 extends @Nullable Object, R3 extends @Nullable Object, R4 extends @Nullable Object, R5 extends @Nullable Object, R6 extends @Nullable Object, R7 extends @Nullable Object, R8 extends @Nullable Object, R9 extends @Nullable Object, R10 extends @Nullable Object, R11 extends @Nullable Object, R12 extends @Nullable Object, R13 extends @Nullable Object, R14 extends @Nullable Object, R15 extends @Nullable Object>
			extends
			ReversibleArguments15ValidatorBuilder<A1, A2, A3, A4, A5, A6, A7, A8, A9, A10, A11, A12, A13, A14, A15, R1, R2, R3, R4, R5, R6, R7, R8, R9, R10, R11, R12, R13, R14, R15> {

		Recoverable(ReversibleArgumentDefinition<A1, R1> d1, ReversibleArgumentDefinition<A2, R2> d2,
				ReversibleArgumentDefinition<A3, R3> d3, ReversibleArgumentDefinition<A4, R4> d4,
				ReversibleArgumentDefinition<A5, R5> d5, ReversibleArgumentDefinition<A6, R6> d6,
				ReversibleArgumentDefinition<A7, R7> d7, ReversibleArgumentDefinition<A8, R8> d8,
				ReversibleArgumentDefinition<A9, R9> d9, ReversibleArgumentDefinition<A10, R10> d10,
				ReversibleArgumentDefinition<A11, R11> d11, ReversibleArgumentDefinition<A12, R12> d12,
				ReversibleArgumentDefinition<A13, R13> d13, ReversibleArgumentDefinition<A14, R14> d14,
				ReversibleArgumentDefinition<A15, R15> d15) {
			super(d1, d2, d3, d4, d5, d6, d7, d8, d9, d10, d11, d12, d13, d14, d15);
		}

		/**
		 * Produces the given value when the value of the last added argument is
		 * {@code null} or invalid, so that the argument never fails.
		 *
		 * <p>
		 * A {@code null} value succeeds with the fallback and the constraints of the
		 * argument are not applied to it; the fallback itself is not validated. Every
		 * violation of any other value is replaced with the fallback, including the one
		 * of a value read from a map that does not represent the type of the argument.
		 * @param fallback the value produced instead of a failure
		 * @return a builder whose last argument falls back to the given value
		 * @throws NullPointerException if {@code fallback} is {@code null} although the
		 * validated value is never {@code null}, as that of constraints, a list, a map or
		 * {@code optional()} is; write {@code nullable()} before to recover with
		 * {@code null}
		 * @since 0.18.0
		 * @see ValueValidator#recover(Object)
		 */
		public ReversibleArguments15ValidatorBuilder<A1, A2, A3, A4, A5, A6, A7, A8, A9, A10, A11, A12, A13, A14, A15, R1, R2, R3, R4, R5, R6, R7, R8, R9, R10, R11, R12, R13, R14, R15> recover(
				R15 fallback) {
			return new ReversibleArguments15ValidatorBuilder<>(this.d1, this.d2, this.d3, this.d4, this.d5, this.d6,
					this.d7, this.d8, this.d9, this.d10, this.d11, this.d12, this.d13, this.d14,
					this.d15.recovering(fallback));
		}

		/**
		 * Produces the result of the given function when the value of the last added
		 * argument is {@code null} or invalid, so that the argument never fails.
		 *
		 * <p>
		 * The function is given the violations of the invalid value, and no violation for
		 * a {@code null} value, to which the constraints of the argument are not applied.
		 * It must not return {@code null} for a validated value that is never
		 * {@code null}, as that of constraints, a list, a map or {@code optional()} is:
		 * the validation then fails with {@code NullPointerException}. Write
		 * {@code nullable()} before to recover with {@code null}.
		 * @param fallback the function that produces a value from the violations
		 * @return a builder whose last argument falls back to the result of the function
		 * @since 0.18.0
		 * @see ValueValidator#recoverWith(Function)
		 */
		public ReversibleArguments15ValidatorBuilder<A1, A2, A3, A4, A5, A6, A7, A8, A9, A10, A11, A12, A13, A14, A15, R1, R2, R3, R4, R5, R6, R7, R8, R9, R10, R11, R12, R13, R14, R15> recoverWith(
				Function<? super ConstraintViolations, ? extends R15> fallback) {
			return new ReversibleArguments15ValidatorBuilder<>(this.d1, this.d2, this.d3, this.d4, this.d5, this.d6,
					this.d7, this.d8, this.d9, this.d10, this.d11, this.d12, this.d13, this.d14,
					this.d15.recoveringWith(fallback));
		}

	}

	/**
	 * The builder after {@code recover} or {@code recoverWith} of an argument that is not
	 * read from a key: what {@code null} produces can still be changed, while an invalid
	 * value is replaced with the fallback.
	 *
	 * @param <A1> type of the first argument
	 * @param <A2> type of argument at position 2
	 * @param <A3> type of argument at position 3
	 * @param <A4> type of argument at position 4
	 * @param <A5> type of argument at position 5
	 * @param <A6> type of argument at position 6
	 * @param <A7> type of argument at position 7
	 * @param <A8> type of argument at position 8
	 * @param <A9> type of argument at position 9
	 * @param <A10> type of argument at position 10
	 * @param <A11> type of argument at position 11
	 * @param <A12> type of argument at position 12
	 * @param <A13> type of argument at position 13
	 * @param <A14> type of argument at position 14
	 * @param <A15> type of argument at position 15
	 * @param <R1> type of the validated value of the first argument
	 * @param <R2> type of the validated value of argument at position 2
	 * @param <R3> type of the validated value of argument at position 3
	 * @param <R4> type of the validated value of argument at position 4
	 * @param <R5> type of the validated value of argument at position 5
	 * @param <R6> type of the validated value of argument at position 6
	 * @param <R7> type of the validated value of argument at position 7
	 * @param <R8> type of the validated value of argument at position 8
	 * @param <R9> type of the validated value of argument at position 9
	 * @param <R10> type of the validated value of argument at position 10
	 * @param <R11> type of the validated value of argument at position 11
	 * @param <R12> type of the validated value of argument at position 12
	 * @param <R13> type of the validated value of argument at position 13
	 * @param <R14> type of the validated value of argument at position 14
	 * @param <R15> type of the validated value of argument at position 15
	 * @since 0.18.0
	 */
	public static final class Recovered<A1, A2, A3, A4, A5, A6, A7, A8, A9, A10, A11, A12, A13, A14, A15, R1 extends @Nullable Object, R2 extends @Nullable Object, R3 extends @Nullable Object, R4 extends @Nullable Object, R5 extends @Nullable Object, R6 extends @Nullable Object, R7 extends @Nullable Object, R8 extends @Nullable Object, R9 extends @Nullable Object, R10 extends @Nullable Object, R11 extends @Nullable Object, R12 extends @Nullable Object, R13 extends @Nullable Object, R14 extends @Nullable Object, R15 extends @Nullable Object>
			extends
			ReversibleArguments15ValidatorBuilder<A1, A2, A3, A4, A5, A6, A7, A8, A9, A10, A11, A12, A13, A14, A15, R1, R2, R3, R4, R5, R6, R7, R8, R9, R10, R11, R12, R13, R14, R15> {

		Recovered(ReversibleArgumentDefinition<A1, R1> d1, ReversibleArgumentDefinition<A2, R2> d2,
				ReversibleArgumentDefinition<A3, R3> d3, ReversibleArgumentDefinition<A4, R4> d4,
				ReversibleArgumentDefinition<A5, R5> d5, ReversibleArgumentDefinition<A6, R6> d6,
				ReversibleArgumentDefinition<A7, R7> d7, ReversibleArgumentDefinition<A8, R8> d8,
				ReversibleArgumentDefinition<A9, R9> d9, ReversibleArgumentDefinition<A10, R10> d10,
				ReversibleArgumentDefinition<A11, R11> d11, ReversibleArgumentDefinition<A12, R12> d12,
				ReversibleArgumentDefinition<A13, R13> d13, ReversibleArgumentDefinition<A14, R14> d14,
				ReversibleArgumentDefinition<A15, R15> d15) {
			super(d1, d2, d3, d4, d5, d6, d7, d8, d9, d10, d11, d12, d13, d14, d15);
		}

		/**
		 * Accepts a {@code null} value for the last added argument as an absent value.
		 *
		 * <p>
		 * A {@code null} value succeeds with an empty {@link Optional} and the
		 * constraints of the argument, such as {@code notNull()}, are not applied to it.
		 * Any other value is validated as before and wrapped in an {@link Optional}.
		 * @return a builder whose last argument produces an optional value
		 * @since 0.18.0
		 * @see ValueValidator#optional()
		 */
		public ReversibleArguments15ValidatorBuilder<A1, A2, A3, A4, A5, A6, A7, A8, A9, A10, A11, A12, A13, A14, A15, R1, R2, R3, R4, R5, R6, R7, R8, R9, R10, R11, R12, R13, R14, Optional<@NonNull R15>> optional() {
			return new ReversibleArguments15ValidatorBuilder<>(this.d1, this.d2, this.d3, this.d4, this.d5, this.d6,
					this.d7, this.d8, this.d9, this.d10, this.d11, this.d12, this.d13, this.d14, this.d15.asOptional());
		}

		/**
		 * Accepts a {@code null} value for the last added argument and produces
		 * {@code null} for it.
		 *
		 * <p>
		 * A {@code null} value succeeds with {@code null} and the constraints of the
		 * argument, such as {@code notNull()}, are not applied to it. Any other value is
		 * validated as before. The type of the validated value becomes nullable, so a
		 * nullness checker requires the function given to {@code apply} to accept
		 * {@code null} for this argument.
		 * @return a builder whose last argument accepts {@code null}
		 * @since 0.18.0
		 * @see ValueValidator#nullable()
		 */
		public ReversibleArguments15ValidatorBuilder<A1, A2, A3, A4, A5, A6, A7, A8, A9, A10, A11, A12, A13, A14, A15, R1, R2, R3, R4, R5, R6, R7, R8, R9, R10, R11, R12, R13, R14, @Nullable R15> nullable() {
			return new ReversibleArguments15ValidatorBuilder<>(this.d1, this.d2, this.d3, this.d4, this.d5, this.d6,
					this.d7, this.d8, this.d9, this.d10, this.d11, this.d12, this.d13, this.d14, this.d15.asNullable());
		}

		/**
		 * Produces the given value when the value of the last added argument is
		 * {@code null}.
		 *
		 * <p>
		 * A {@code null} value succeeds with the default value and the constraints of the
		 * argument are not applied to it; the default value itself is not validated. Any
		 * other value is validated as before.
		 * @param defaultValue the value produced for a {@code null} value
		 * @return a builder whose last argument falls back to the default value
		 * @throws NullPointerException if {@code defaultValue} is {@code null} although
		 * the validated value is never {@code null}, as that of constraints, a list or a
		 * map is; {@code nullable()} is what produces {@code null}
		 * @since 0.18.0
		 * @see ValueValidator#defaultValue(Object)
		 */
		public ReversibleArguments15ValidatorBuilder<A1, A2, A3, A4, A5, A6, A7, A8, A9, A10, A11, A12, A13, A14, A15, R1, R2, R3, R4, R5, R6, R7, R8, R9, R10, R11, R12, R13, R14, R15> defaultValue(
				R15 defaultValue) {
			return new ReversibleArguments15ValidatorBuilder<>(this.d1, this.d2, this.d3, this.d4, this.d5, this.d6,
					this.d7, this.d8, this.d9, this.d10, this.d11, this.d12, this.d13, this.d14,
					this.d15.withDefault(defaultValue));
		}

	}

	/**
	 * The builder after an argument that is read from a key is added: the modifiers apply
	 * to that argument. Its absence can be told from {@code null} with
	 * {@link #presence()}, and with {@link NullAccepting#required()} and
	 * {@link NullAccepting#rejectingNull()} once the argument accepts {@code null}.
	 *
	 * <p>
	 * Each of {@code optional()}, {@code nullable()}, {@code defaultValue},
	 * {@code recover} and {@code recoverWith} decides what {@code null} produces, before
	 * the argument is validated, so only the last one written would. The builders
	 * returned by the modifiers therefore offer only what still has an effect:
	 * {@code recover} after {@code optional()} or {@code nullable()}, to replace an
	 * invalid value with an empty {@code Optional} or {@code null}, and
	 * {@code optional()}, {@code nullable()} or {@code defaultValue} after
	 * {@code recover}, to produce something else than the fallback for {@code null}.
	 *
	 * @param <A1> type of the first argument
	 * @param <A2> type of argument at position 2
	 * @param <A3> type of argument at position 3
	 * @param <A4> type of argument at position 4
	 * @param <A5> type of argument at position 5
	 * @param <A6> type of argument at position 6
	 * @param <A7> type of argument at position 7
	 * @param <A8> type of argument at position 8
	 * @param <A9> type of argument at position 9
	 * @param <A10> type of argument at position 10
	 * @param <A11> type of argument at position 11
	 * @param <A12> type of argument at position 12
	 * @param <A13> type of argument at position 13
	 * @param <A14> type of argument at position 14
	 * @param <A15> type of argument at position 15
	 * @param <R1> type of the validated value of the first argument
	 * @param <R2> type of the validated value of argument at position 2
	 * @param <R3> type of the validated value of argument at position 3
	 * @param <R4> type of the validated value of argument at position 4
	 * @param <R5> type of the validated value of argument at position 5
	 * @param <R6> type of the validated value of argument at position 6
	 * @param <R7> type of the validated value of argument at position 7
	 * @param <R8> type of the validated value of argument at position 8
	 * @param <R9> type of the validated value of argument at position 9
	 * @param <R10> type of the validated value of argument at position 10
	 * @param <R11> type of the validated value of argument at position 11
	 * @param <R12> type of the validated value of argument at position 12
	 * @param <R13> type of the validated value of argument at position 13
	 * @param <R14> type of the validated value of argument at position 14
	 * @param <R15> type of the validated value of argument at position 15
	 * @since 0.18.0
	 */
	public static sealed class Keyed<A1, A2, A3, A4, A5, A6, A7, A8, A9, A10, A11, A12, A13, A14, A15, R1 extends @Nullable Object, R2 extends @Nullable Object, R3 extends @Nullable Object, R4 extends @Nullable Object, R5 extends @Nullable Object, R6 extends @Nullable Object, R7 extends @Nullable Object, R8 extends @Nullable Object, R9 extends @Nullable Object, R10 extends @Nullable Object, R11 extends @Nullable Object, R12 extends @Nullable Object, R13 extends @Nullable Object, R14 extends @Nullable Object, R15 extends @Nullable Object>
			extends
			ReversibleArguments15ValidatorBuilder<A1, A2, A3, A4, A5, A6, A7, A8, A9, A10, A11, A12, A13, A14, A15, R1, R2, R3, R4, R5, R6, R7, R8, R9, R10, R11, R12, R13, R14, R15>
			implements
			MessageModifiers<Keyed<A1, A2, A3, A4, A5, A6, A7, A8, A9, A10, A11, A12, A13, A14, A15, R1, R2, R3, R4, R5, R6, R7, R8, R9, R10, R11, R12, R13, R14, R15>>permits Added {

		Keyed(ReversibleArgumentDefinition<A1, R1> d1, ReversibleArgumentDefinition<A2, R2> d2,
				ReversibleArgumentDefinition<A3, R3> d3, ReversibleArgumentDefinition<A4, R4> d4,
				ReversibleArgumentDefinition<A5, R5> d5, ReversibleArgumentDefinition<A6, R6> d6,
				ReversibleArgumentDefinition<A7, R7> d7, ReversibleArgumentDefinition<A8, R8> d8,
				ReversibleArgumentDefinition<A9, R9> d9, ReversibleArgumentDefinition<A10, R10> d10,
				ReversibleArgumentDefinition<A11, R11> d11, ReversibleArgumentDefinition<A12, R12> d12,
				ReversibleArgumentDefinition<A13, R13> d13, ReversibleArgumentDefinition<A14, R14> d14,
				ReversibleArgumentDefinition<A15, R15> d15) {
			super(d1, d2, d3, d4, d5, d6, d7, d8, d9, d10, d11, d12, d13, d14, d15);
		}

		@Override
		public Keyed<A1, A2, A3, A4, A5, A6, A7, A8, A9, A10, A11, A12, A13, A14, A15, R1, R2, R3, R4, R5, R6, R7, R8, R9, R10, R11, R12, R13, R14, R15> label(
				String label) {
			return new Keyed<>(this.d1, this.d2, this.d3, this.d4, this.d5, this.d6, this.d7, this.d8, this.d9,
					this.d10, this.d11, this.d12, this.d13, this.d14,
					this.d15.withMessages(this.d15.messages().withLabel(label)));
		}

		@Override
		public Keyed<A1, A2, A3, A4, A5, A6, A7, A8, A9, A10, A11, A12, A13, A14, A15, R1, R2, R3, R4, R5, R6, R7, R8, R9, R10, R11, R12, R13, R14, R15> typeMessage(
				ViolationMessage message) {
			return new Keyed<>(this.d1, this.d2, this.d3, this.d4, this.d5, this.d6, this.d7, this.d8, this.d9,
					this.d10, this.d11, this.d12, this.d13, this.d14,
					this.d15.withMessages(this.d15.messages().withType(message)));
		}

		/**
		 * Maps the validated value of the last added argument with the given function,
		 * for example to a value object, and goes back from the mapped value with the
		 * other function when the argument is written:
		 *
		 * <pre>{@code
		 * ._string("email", c -> c.notBlank().email()).map(Email::new, Email::value)
		 * }</pre>
		 *
		 * <p>
		 * The function is applied to a value that satisfies what the argument is added
		 * with, and not to an invalid one. The argument is read, reported and described
		 * as before: only the type of its validated value changes. The modifiers that
		 * decide what {@code null} produces are written after it and apply to the mapped
		 * value, so the function is not given the {@code null} that they accept:
		 * {@code map(Nickname::new, Nickname::value).optional()} produces an
		 * {@code Optional<Nickname>}, and a default value is a mapped value. Their
		 * builders do not have this modifier.
		 *
		 * <p>
		 * The reverse returns the value that the function is given, from which the
		 * argument is written as it was before. For every mapped value {@code x},
		 * {@code mapper.apply(reverse.apply(x))} must be equal to {@code x}. A function
		 * without a reverse is not a modifier of this builder: the argument could not be
		 * written back.
		 * @param <X> type of the mapped value
		 * @param mapper function that transforms the validated value
		 * @param reverse function that returns the validated value that the mapped value
		 * is created from
		 * @return a builder whose last argument produces the mapped value
		 * @since 0.18.0
		 * @see ValueValidator#map(Function, Function)
		 */
		public <X extends @Nullable Object> Keyed<A1, A2, A3, A4, A5, A6, A7, A8, A9, A10, A11, A12, A13, A14, A15, R1, R2, R3, R4, R5, R6, R7, R8, R9, R10, R11, R12, R13, R14, X> map(
				Function<? super R15, ? extends X> mapper, Function<? super X, ? extends R15> reverse) {
			return new Keyed<>(this.d1, this.d2, this.d3, this.d4, this.d5, this.d6, this.d7, this.d8, this.d9,
					this.d10, this.d11, this.d12, this.d13, this.d14, this.d15.mapped(mapper, reverse));
		}

		/**
		 * Requires the last added argument, which it is unless a modifier accepts
		 * {@code null} and reports a missing value with the given text instead of the
		 * message of {@code object.required}, for a value that only a person can tell how
		 * to give, such as a group of checkboxes that sends no key when no box is
		 * checked.
		 *
		 * <pre>{@code
		 * ._list("roles", Yavi._string()).required("Select at least one role")
		 * }</pre>
		 *
		 * <p>
		 * The text is the message: a message formatter that has a message for
		 * {@code object.required} does not replace it (see
		 * {@link ViolationMessage#withText(String)}). The message key
		 * {@code object.required} and the arguments are kept: <code>{0}</code> is the
		 * name or the label of the argument. With {@code fromMap}, the message is
		 * reported for an absent key and for text without a value. An explicit
		 * {@code null} is not missing: it is reported by a constraint that rejects it, or
		 * else with {@code object.notNull}.
		 *
		 * <p>
		 * With {@code apply}, the argument has no absent state and is validated as
		 * before. This is the last modifier of an argument: the returned builder has
		 * none, so one that would accept a missing value cannot follow.
		 * @param messageFormat the text of the message of a missing value
		 * @return a builder whose last argument requires its key
		 * @since 0.18.0
		 */
		public ReversibleArguments15ValidatorBuilder<A1, A2, A3, A4, A5, A6, A7, A8, A9, A10, A11, A12, A13, A14, A15, R1, R2, R3, R4, R5, R6, R7, R8, R9, R10, R11, R12, R13, R14, R15> required(
				String messageFormat) {
			return this.required(ViolationMessage.Default.OBJECT_REQUIRED.withText(messageFormat));
		}

		/**
		 * Requires the last added argument, which it is unless a modifier accepts
		 * {@code null} and reports a missing value with the given message instead of the
		 * one of {@code object.required}. Both the message key and the message format are
		 * replaced, so that a resource bundle can hold the message of this argument.
		 * @param message the message of a missing value
		 * @return a builder whose last argument requires its key
		 * @since 0.18.0
		 * @see #required(String)
		 */
		public ReversibleArguments15ValidatorBuilder<A1, A2, A3, A4, A5, A6, A7, A8, A9, A10, A11, A12, A13, A14, A15, R1, R2, R3, R4, R5, R6, R7, R8, R9, R10, R11, R12, R13, R14, R15> required(
				ViolationMessage message) {
			return new ReversibleArguments15ValidatorBuilder<>(this.d1, this.d2, this.d3, this.d4, this.d5, this.d6,
					this.d7, this.d8, this.d9, this.d10, this.d11, this.d12, this.d13, this.d14,
					this.d15.withMessages(this.d15.messages().withRequired(message)));
		}

		/**
		 * Accepts a {@code null} value for the last added argument as an absent value.
		 *
		 * <p>
		 * A {@code null} value succeeds with an empty {@link Optional} and the
		 * constraints of the argument, such as {@code notNull()}, are not applied to it.
		 * Any other value is validated as before and wrapped in an {@link Optional}.
		 * @return a builder whose last argument produces an optional value
		 * @since 0.18.0
		 * @see ValueValidator#optional()
		 */
		public KeyedOptional<A1, A2, A3, A4, A5, A6, A7, A8, A9, A10, A11, A12, A13, A14, A15, R1, R2, R3, R4, R5, R6, R7, R8, R9, R10, R11, R12, R13, R14, Optional<@NonNull R15>> optional() {
			return new KeyedOptional<>(this.d1, this.d2, this.d3, this.d4, this.d5, this.d6, this.d7, this.d8, this.d9,
					this.d10, this.d11, this.d12, this.d13, this.d14, this.d15.asOptional());
		}

		/**
		 * Accepts a {@code null} value for the last added argument and produces
		 * {@code null} for it.
		 *
		 * <p>
		 * A {@code null} value succeeds with {@code null} and the constraints of the
		 * argument, such as {@code notNull()}, are not applied to it. Any other value is
		 * validated as before. The type of the validated value becomes nullable, so a
		 * nullness checker requires the function given to {@code apply} to accept
		 * {@code null} for this argument.
		 * @return a builder whose last argument accepts {@code null}
		 * @since 0.18.0
		 * @see ValueValidator#nullable()
		 */
		public KeyedRecoverable<A1, A2, A3, A4, A5, A6, A7, A8, A9, A10, A11, A12, A13, A14, A15, R1, R2, R3, R4, R5, R6, R7, R8, R9, R10, R11, R12, R13, R14, @Nullable R15> nullable() {
			return new KeyedRecoverable<>(this.d1, this.d2, this.d3, this.d4, this.d5, this.d6, this.d7, this.d8,
					this.d9, this.d10, this.d11, this.d12, this.d13, this.d14, this.d15.asNullable());
		}

		/**
		 * Produces the given value when the value of the last added argument is
		 * {@code null}.
		 *
		 * <p>
		 * A {@code null} value succeeds with the default value and the constraints of the
		 * argument are not applied to it; the default value itself is not validated. Any
		 * other value is validated as before.
		 * @param defaultValue the value produced for a {@code null} value
		 * @return a builder whose last argument falls back to the default value
		 * @throws NullPointerException if {@code defaultValue} is {@code null} although
		 * the validated value is never {@code null}, as that of constraints, a list or a
		 * map is; {@code nullable()} is what produces {@code null}
		 * @since 0.18.0
		 * @see ValueValidator#defaultValue(Object)
		 */
		public NullAccepting<A1, A2, A3, A4, A5, A6, A7, A8, A9, A10, A11, A12, A13, A14, A15, R1, R2, R3, R4, R5, R6, R7, R8, R9, R10, R11, R12, R13, R14, R15> defaultValue(
				R15 defaultValue) {
			return new NullAccepting<>(this.d1, this.d2, this.d3, this.d4, this.d5, this.d6, this.d7, this.d8, this.d9,
					this.d10, this.d11, this.d12, this.d13, this.d14, this.d15.withDefault(defaultValue));
		}

		/**
		 * Produces the given value when the value of the last added argument is
		 * {@code null} or invalid, so that the argument never fails.
		 *
		 * <p>
		 * A {@code null} value succeeds with the fallback and the constraints of the
		 * argument are not applied to it; the fallback itself is not validated. Every
		 * violation of any other value is replaced with the fallback, including the one
		 * of a value read from a map that does not represent the type of the argument.
		 * @param fallback the value produced instead of a failure
		 * @return a builder whose last argument falls back to the given value
		 * @throws NullPointerException if {@code fallback} is {@code null} although the
		 * validated value is never {@code null}, as that of constraints, a list, a map or
		 * {@code optional()} is; write {@code nullable()} before to recover with
		 * {@code null}
		 * @since 0.18.0
		 * @see ValueValidator#recover(Object)
		 */
		public KeyedRecovered<A1, A2, A3, A4, A5, A6, A7, A8, A9, A10, A11, A12, A13, A14, A15, R1, R2, R3, R4, R5, R6, R7, R8, R9, R10, R11, R12, R13, R14, R15> recover(
				R15 fallback) {
			return new KeyedRecovered<>(this.d1, this.d2, this.d3, this.d4, this.d5, this.d6, this.d7, this.d8, this.d9,
					this.d10, this.d11, this.d12, this.d13, this.d14, this.d15.recovering(fallback));
		}

		/**
		 * Produces the result of the given function when the value of the last added
		 * argument is {@code null} or invalid, so that the argument never fails.
		 *
		 * <p>
		 * The function is given the violations of the invalid value, and no violation for
		 * a {@code null} value, to which the constraints of the argument are not applied.
		 * It must not return {@code null} for a validated value that is never
		 * {@code null}, as that of constraints, a list, a map or {@code optional()} is:
		 * the validation then fails with {@code NullPointerException}. Write
		 * {@code nullable()} before to recover with {@code null}.
		 * @param fallback the function that produces a value from the violations
		 * @return a builder whose last argument falls back to the result of the function
		 * @since 0.18.0
		 * @see ValueValidator#recoverWith(Function)
		 */
		public KeyedRecovered<A1, A2, A3, A4, A5, A6, A7, A8, A9, A10, A11, A12, A13, A14, A15, R1, R2, R3, R4, R5, R6, R7, R8, R9, R10, R11, R12, R13, R14, R15> recoverWith(
				Function<? super ConstraintViolations, ? extends R15> fallback) {
			return new KeyedRecovered<>(this.d1, this.d2, this.d3, this.d4, this.d5, this.d6, this.d7, this.d8, this.d9,
					this.d10, this.d11, this.d12, this.d13, this.d14, this.d15.recoveringWith(fallback));
		}

		/**
		 * Tells an absent value of the last added argument from {@code null}, which a
		 * partial update such as a PATCH request needs to leave a property unchanged or
		 * to clear it.
		 *
		 * <p>
		 * With {@code fromMap}, an absent key succeeds with {@link Presence.Absent} and
		 * the argument is not validated, so the key is not required. A key that is
		 * present is validated as before, an explicit {@code null} included, and its
		 * value is given as {@link Presence#ofNullable(Object)}: an explicit {@code null}
		 * is a violation unless the argument is {@code nullable()}. An argument that is
		 * {@code optional()} has no {@code presence()}, which would wrap its
		 * {@code Optional}: {@code nullable()} gives the three states. A parameter with
		 * an empty value, which is read as {@code null}, is present.
		 *
		 * <p>
		 * With {@code apply}, the argument is a {@link Presence} that is validated in the
		 * same way. This is the last modifier of an argument: the returned builder has
		 * none, so {@code optional()}, {@code nullable()}, {@code defaultValue} and
		 * {@code recover} are written before it and apply to the value of a key that is
		 * present.
		 * @return a builder whose last argument is a value that may be absent
		 * @since 0.18.0
		 * @see ValueValidator#liftPresence()
		 */
		public ReversibleArguments15ValidatorBuilder<A1, A2, A3, A4, A5, A6, A7, A8, A9, A10, A11, A12, A13, A14, Presence<? extends A15>, R1, R2, R3, R4, R5, R6, R7, R8, R9, R10, R11, R12, R13, R14, Presence<@NonNull R15>> presence() {
			return new ReversibleArguments15ValidatorBuilder<>(this.d1, this.d2, this.d3, this.d4, this.d5, this.d6,
					this.d7, this.d8, this.d9, this.d10, this.d11, this.d12, this.d13, this.d14,
					this.d15.withPresence());
		}

	}

	/**
	 * The builder after an argument that is read from a key is added, until a modifier
	 * other than {@code label} and {@code typeMessage} is written: before the other
	 * modifiers of {@link Keyed}, {@link #withheld()} holds the value of the argument
	 * back from what shows the values of an object again. It is said once, so the builder
	 * that it returns does not have it.
	 *
	 * @param <A1> type of the first argument
	 * @param <A2> type of argument at position 2
	 * @param <A3> type of argument at position 3
	 * @param <A4> type of argument at position 4
	 * @param <A5> type of argument at position 5
	 * @param <A6> type of argument at position 6
	 * @param <A7> type of argument at position 7
	 * @param <A8> type of argument at position 8
	 * @param <A9> type of argument at position 9
	 * @param <A10> type of argument at position 10
	 * @param <A11> type of argument at position 11
	 * @param <A12> type of argument at position 12
	 * @param <A13> type of argument at position 13
	 * @param <A14> type of argument at position 14
	 * @param <A15> type of argument at position 15
	 * @param <R1> type of the validated value of the first argument
	 * @param <R2> type of the validated value of argument at position 2
	 * @param <R3> type of the validated value of argument at position 3
	 * @param <R4> type of the validated value of argument at position 4
	 * @param <R5> type of the validated value of argument at position 5
	 * @param <R6> type of the validated value of argument at position 6
	 * @param <R7> type of the validated value of argument at position 7
	 * @param <R8> type of the validated value of argument at position 8
	 * @param <R9> type of the validated value of argument at position 9
	 * @param <R10> type of the validated value of argument at position 10
	 * @param <R11> type of the validated value of argument at position 11
	 * @param <R12> type of the validated value of argument at position 12
	 * @param <R13> type of the validated value of argument at position 13
	 * @param <R14> type of the validated value of argument at position 14
	 * @param <R15> type of the validated value of argument at position 15
	 * @since 0.18.0
	 */
	public static sealed class Added<A1, A2, A3, A4, A5, A6, A7, A8, A9, A10, A11, A12, A13, A14, A15, R1 extends @Nullable Object, R2 extends @Nullable Object, R3 extends @Nullable Object, R4 extends @Nullable Object, R5 extends @Nullable Object, R6 extends @Nullable Object, R7 extends @Nullable Object, R8 extends @Nullable Object, R9 extends @Nullable Object, R10 extends @Nullable Object, R11 extends @Nullable Object, R12 extends @Nullable Object, R13 extends @Nullable Object, R14 extends @Nullable Object, R15 extends @Nullable Object>
			extends
			Keyed<A1, A2, A3, A4, A5, A6, A7, A8, A9, A10, A11, A12, A13, A14, A15, R1, R2, R3, R4, R5, R6, R7, R8, R9, R10, R11, R12, R13, R14, R15>
			implements
			Withholdable<Keyed<A1, A2, A3, A4, A5, A6, A7, A8, A9, A10, A11, A12, A13, A14, A15, R1, R2, R3, R4, R5, R6, R7, R8, R9, R10, R11, R12, R13, R14, R15>>permits KeyedList {

		Added(ReversibleArgumentDefinition<A1, R1> d1, ReversibleArgumentDefinition<A2, R2> d2,
				ReversibleArgumentDefinition<A3, R3> d3, ReversibleArgumentDefinition<A4, R4> d4,
				ReversibleArgumentDefinition<A5, R5> d5, ReversibleArgumentDefinition<A6, R6> d6,
				ReversibleArgumentDefinition<A7, R7> d7, ReversibleArgumentDefinition<A8, R8> d8,
				ReversibleArgumentDefinition<A9, R9> d9, ReversibleArgumentDefinition<A10, R10> d10,
				ReversibleArgumentDefinition<A11, R11> d11, ReversibleArgumentDefinition<A12, R12> d12,
				ReversibleArgumentDefinition<A13, R13> d13, ReversibleArgumentDefinition<A14, R14> d14,
				ReversibleArgumentDefinition<A15, R15> d15) {
			super(d1, d2, d3, d4, d5, d6, d7, d8, d9, d10, d11, d12, d13, d14, d15);
		}

		@Override
		public Keyed<A1, A2, A3, A4, A5, A6, A7, A8, A9, A10, A11, A12, A13, A14, A15, R1, R2, R3, R4, R5, R6, R7, R8, R9, R10, R11, R12, R13, R14, R15> withheld() {
			return new Keyed<>(this.d1, this.d2, this.d3, this.d4, this.d5, this.d6, this.d7, this.d8, this.d9,
					this.d10, this.d11, this.d12, this.d13, this.d14, this.d15.asWithheld());
		}

		@Override
		public Added<A1, A2, A3, A4, A5, A6, A7, A8, A9, A10, A11, A12, A13, A14, A15, R1, R2, R3, R4, R5, R6, R7, R8, R9, R10, R11, R12, R13, R14, R15> label(
				String label) {
			return new Added<>(this.d1, this.d2, this.d3, this.d4, this.d5, this.d6, this.d7, this.d8, this.d9,
					this.d10, this.d11, this.d12, this.d13, this.d14,
					this.d15.withMessages(this.d15.messages().withLabel(label)));
		}

		@Override
		public Added<A1, A2, A3, A4, A5, A6, A7, A8, A9, A10, A11, A12, A13, A14, A15, R1, R2, R3, R4, R5, R6, R7, R8, R9, R10, R11, R12, R13, R14, R15> typeMessage(
				ViolationMessage message) {
			return new Added<>(this.d1, this.d2, this.d3, this.d4, this.d5, this.d6, this.d7, this.d8, this.d9,
					this.d10, this.d11, this.d12, this.d13, this.d14,
					this.d15.withMessages(this.d15.messages().withType(message)));
		}

		@Override
		public <X extends @Nullable Object> Added<A1, A2, A3, A4, A5, A6, A7, A8, A9, A10, A11, A12, A13, A14, A15, R1, R2, R3, R4, R5, R6, R7, R8, R9, R10, R11, R12, R13, R14, X> map(
				Function<? super R15, ? extends X> mapper, Function<? super X, ? extends R15> reverse) {
			return new Added<>(this.d1, this.d2, this.d3, this.d4, this.d5, this.d6, this.d7, this.d8, this.d9,
					this.d10, this.d11, this.d12, this.d13, this.d14, this.d15.mapped(mapper, reverse));
		}

	}

	/**
	 * The builder after a list that is read from a key is added, until a modifier other
	 * than {@code label} and {@code typeMessage} is written: the modifiers of
	 * {@link Added} apply to the list, and before them {@code splitBy} tells that the
	 * list may be given as one text, such as the request parameter
	 * {@code tags=java,yavi}.
	 *
	 * @param <A1> type of argument at position 1
	 * @param <R1> type of the validated value of argument at position 1
	 * @param <A2> type of argument at position 2
	 * @param <R2> type of the validated value of argument at position 2
	 * @param <A3> type of argument at position 3
	 * @param <R3> type of the validated value of argument at position 3
	 * @param <A4> type of argument at position 4
	 * @param <R4> type of the validated value of argument at position 4
	 * @param <A5> type of argument at position 5
	 * @param <R5> type of the validated value of argument at position 5
	 * @param <A6> type of argument at position 6
	 * @param <R6> type of the validated value of argument at position 6
	 * @param <A7> type of argument at position 7
	 * @param <R7> type of the validated value of argument at position 7
	 * @param <A8> type of argument at position 8
	 * @param <R8> type of the validated value of argument at position 8
	 * @param <A9> type of argument at position 9
	 * @param <R9> type of the validated value of argument at position 9
	 * @param <A10> type of argument at position 10
	 * @param <R10> type of the validated value of argument at position 10
	 * @param <A11> type of argument at position 11
	 * @param <R11> type of the validated value of argument at position 11
	 * @param <A12> type of argument at position 12
	 * @param <R12> type of the validated value of argument at position 12
	 * @param <A13> type of argument at position 13
	 * @param <R13> type of the validated value of argument at position 13
	 * @param <A14> type of argument at position 14
	 * @param <R14> type of the validated value of argument at position 14
	 * @param <E> type of the elements of the list
	 * @param <T> type of the validated elements of the list
	 * @since 0.18.0
	 */
	public static final class KeyedList<A1, A2, A3, A4, A5, A6, A7, A8, A9, A10, A11, A12, A13, A14, E, R1 extends @Nullable Object, R2 extends @Nullable Object, R3 extends @Nullable Object, R4 extends @Nullable Object, R5 extends @Nullable Object, R6 extends @Nullable Object, R7 extends @Nullable Object, R8 extends @Nullable Object, R9 extends @Nullable Object, R10 extends @Nullable Object, R11 extends @Nullable Object, R12 extends @Nullable Object, R13 extends @Nullable Object, R14 extends @Nullable Object, T extends @Nullable Object>
			extends
			Added<A1, A2, A3, A4, A5, A6, A7, A8, A9, A10, A11, A12, A13, A14, List<? extends @Nullable E>, R1, R2, R3, R4, R5, R6, R7, R8, R9, R10, R11, R12, R13, R14, List<T>> {

		KeyedList(ReversibleArgumentDefinition<A1, R1> d1, ReversibleArgumentDefinition<A2, R2> d2,
				ReversibleArgumentDefinition<A3, R3> d3, ReversibleArgumentDefinition<A4, R4> d4,
				ReversibleArgumentDefinition<A5, R5> d5, ReversibleArgumentDefinition<A6, R6> d6,
				ReversibleArgumentDefinition<A7, R7> d7, ReversibleArgumentDefinition<A8, R8> d8,
				ReversibleArgumentDefinition<A9, R9> d9, ReversibleArgumentDefinition<A10, R10> d10,
				ReversibleArgumentDefinition<A11, R11> d11, ReversibleArgumentDefinition<A12, R12> d12,
				ReversibleArgumentDefinition<A13, R13> d13, ReversibleArgumentDefinition<A14, R14> d14,
				ReversibleArgumentDefinition<List<? extends @Nullable E>, List<T>> d15) {
			super(d1, d2, d3, d4, d5, d6, d7, d8, d9, d10, d11, d12, d13, d14, d15);
		}

		@Override
		public KeyedList<A1, A2, A3, A4, A5, A6, A7, A8, A9, A10, A11, A12, A13, A14, E, R1, R2, R3, R4, R5, R6, R7, R8, R9, R10, R11, R12, R13, R14, T> label(
				String label) {
			return new KeyedList<>(this.d1, this.d2, this.d3, this.d4, this.d5, this.d6, this.d7, this.d8, this.d9,
					this.d10, this.d11, this.d12, this.d13, this.d14,
					this.d15.withMessages(this.d15.messages().withLabel(label)));
		}

		@Override
		public KeyedList<A1, A2, A3, A4, A5, A6, A7, A8, A9, A10, A11, A12, A13, A14, E, R1, R2, R3, R4, R5, R6, R7, R8, R9, R10, R11, R12, R13, R14, T> typeMessage(
				ViolationMessage message) {
			return new KeyedList<>(this.d1, this.d2, this.d3, this.d4, this.d5, this.d6, this.d7, this.d8, this.d9,
					this.d10, this.d11, this.d12, this.d13, this.d14,
					this.d15.withMessages(this.d15.messages().withType(message)));
		}

		/**
		 * Reads the last added list also from text whose elements are separated by the
		 * given separator, as {@link #splitBy(Pattern, String)} states. A validator built
		 * with {@code fromMapReversible} writes the list back as that text: the texts of
		 * the elements, joined by the separator. An empty list is written as
		 * {@code null}, because text without an element is not sent, so it is read back
		 * only if the list accepts {@code null} ({@code defaultValue(List.of())},
		 * {@code nullable()}). An element whose text contains the separator is not read
		 * back as one element.
		 *
		 * <pre>{@code
		 * ._list("tags", Yavi._string(c -> c.notBlank())).splitBy(",") // tags=java,yavi
		 * }</pre>
		 * @param separator the text that separates the elements, taken literally
		 * @return a builder whose last argument may be given as text
		 * @throws IllegalArgumentException if the separator is empty
		 * @since 0.18.0
		 */
		public Added<A1, A2, A3, A4, A5, A6, A7, A8, A9, A10, A11, A12, A13, A14, List<? extends @Nullable E>, R1, R2, R3, R4, R5, R6, R7, R8, R9, R10, R11, R12, R13, R14, List<T>> splitBy(
				String separator) {
			return this.splitBy(Pattern.compile(Pattern.quote(separator)), separator);
		}

		/**
		 * Reads the last added list also from text whose elements are separated by the
		 * given pattern, such as one element per line of a {@code textarea}, and writes
		 * it back as text whose elements are joined by the given delimiter.
		 *
		 * <pre>{@code
		 * ._list("urls", Yavi._string(c -> c.url())).splitBy(Pattern.compile("\\s*\\R\\s*"), "\n")
		 * }</pre>
		 *
		 * <p>
		 * With {@code fromMap}, the value of the key is read as
		 * {@link ValueValidator#liftList(Pattern)} states: a text is split and so is
		 * every text of a list, so {@code tags=a,b&tags=c} is {@code [a, b, c]}; an
		 * element that was split off is text that stands for a value, so that
		 * {@code 1,2,3} is a list of {@code Integer}; and no element is dropped or
		 * trimmed, except that a separator at the end of the text starts no element. The
		 * violations of an element are located under its index, as those of a list that
		 * is not split are ({@code tags[1]}).
		 *
		 * <p>
		 * A validator built with {@code fromMapReversible} writes the list back as the
		 * text of one field, as it does after {@link #splitBy(String)}: the texts of the
		 * elements joined by the delimiter, and {@code null} for an empty list. A pattern
		 * does not tell the text that it separates, so the delimiter is given with it. A
		 * list that is read from one text and written as a list is not what a field
		 * shows, so this builder has no {@code splitBy} of a pattern alone. An element
		 * whose text contains what the pattern matches is not read back as one element.
		 *
		 * <p>
		 * With {@code apply}, the argument is a list that holds the elements already and
		 * is validated as before. This is written directly after {@code _list}, or after
		 * its {@code label} and {@code typeMessage}: the returned builder has the other
		 * modifiers of the argument.
		 * @param separator the pattern that separates the elements in a text
		 * @param delimiter the text that joins the elements when the list is written,
		 * which the pattern matches as a whole
		 * @return a builder whose last argument may be given as text
		 * @throws IllegalArgumentException if the pattern matches the empty string, or if
		 * it does not match the delimiter, so that the written text would not be split
		 * where it was joined
		 * @since 0.18.0
		 */
		public Added<A1, A2, A3, A4, A5, A6, A7, A8, A9, A10, A11, A12, A13, A14, List<? extends @Nullable E>, R1, R2, R3, R4, R5, R6, R7, R8, R9, R10, R11, R12, R13, R14, List<T>> splitBy(
				Pattern separator, String delimiter) {
			return new Added<>(this.d1, this.d2, this.d3, this.d4, this.d5, this.d6, this.d7, this.d8, this.d9,
					this.d10, this.d11, this.d12, this.d13, this.d14, this.d15.separatedBy(separator, delimiter));
		}

	}

	/**
	 * The builder after {@code nullable()} of an argument that is read from a key: an
	 * invalid value can still be replaced with {@code recover}.
	 *
	 * @param <A1> type of the first argument
	 * @param <A2> type of argument at position 2
	 * @param <A3> type of argument at position 3
	 * @param <A4> type of argument at position 4
	 * @param <A5> type of argument at position 5
	 * @param <A6> type of argument at position 6
	 * @param <A7> type of argument at position 7
	 * @param <A8> type of argument at position 8
	 * @param <A9> type of argument at position 9
	 * @param <A10> type of argument at position 10
	 * @param <A11> type of argument at position 11
	 * @param <A12> type of argument at position 12
	 * @param <A13> type of argument at position 13
	 * @param <A14> type of argument at position 14
	 * @param <A15> type of argument at position 15
	 * @param <R1> type of the validated value of the first argument
	 * @param <R2> type of the validated value of argument at position 2
	 * @param <R3> type of the validated value of argument at position 3
	 * @param <R4> type of the validated value of argument at position 4
	 * @param <R5> type of the validated value of argument at position 5
	 * @param <R6> type of the validated value of argument at position 6
	 * @param <R7> type of the validated value of argument at position 7
	 * @param <R8> type of the validated value of argument at position 8
	 * @param <R9> type of the validated value of argument at position 9
	 * @param <R10> type of the validated value of argument at position 10
	 * @param <R11> type of the validated value of argument at position 11
	 * @param <R12> type of the validated value of argument at position 12
	 * @param <R13> type of the validated value of argument at position 13
	 * @param <R14> type of the validated value of argument at position 14
	 * @param <R15> type of the validated value of argument at position 15
	 * @since 0.18.0
	 */
	public static final class KeyedRecoverable<A1, A2, A3, A4, A5, A6, A7, A8, A9, A10, A11, A12, A13, A14, A15, R1 extends @Nullable Object, R2 extends @Nullable Object, R3 extends @Nullable Object, R4 extends @Nullable Object, R5 extends @Nullable Object, R6 extends @Nullable Object, R7 extends @Nullable Object, R8 extends @Nullable Object, R9 extends @Nullable Object, R10 extends @Nullable Object, R11 extends @Nullable Object, R12 extends @Nullable Object, R13 extends @Nullable Object, R14 extends @Nullable Object, R15 extends @Nullable Object>
			extends
			NullAccepting<A1, A2, A3, A4, A5, A6, A7, A8, A9, A10, A11, A12, A13, A14, A15, R1, R2, R3, R4, R5, R6, R7, R8, R9, R10, R11, R12, R13, R14, R15> {

		KeyedRecoverable(ReversibleArgumentDefinition<A1, R1> d1, ReversibleArgumentDefinition<A2, R2> d2,
				ReversibleArgumentDefinition<A3, R3> d3, ReversibleArgumentDefinition<A4, R4> d4,
				ReversibleArgumentDefinition<A5, R5> d5, ReversibleArgumentDefinition<A6, R6> d6,
				ReversibleArgumentDefinition<A7, R7> d7, ReversibleArgumentDefinition<A8, R8> d8,
				ReversibleArgumentDefinition<A9, R9> d9, ReversibleArgumentDefinition<A10, R10> d10,
				ReversibleArgumentDefinition<A11, R11> d11, ReversibleArgumentDefinition<A12, R12> d12,
				ReversibleArgumentDefinition<A13, R13> d13, ReversibleArgumentDefinition<A14, R14> d14,
				ReversibleArgumentDefinition<A15, R15> d15) {
			super(d1, d2, d3, d4, d5, d6, d7, d8, d9, d10, d11, d12, d13, d14, d15);
		}

		/**
		 * Produces the given value when the value of the last added argument is
		 * {@code null} or invalid, so that the argument never fails.
		 *
		 * <p>
		 * A {@code null} value succeeds with the fallback and the constraints of the
		 * argument are not applied to it; the fallback itself is not validated. Every
		 * violation of any other value is replaced with the fallback, including the one
		 * of a value read from a map that does not represent the type of the argument.
		 * @param fallback the value produced instead of a failure
		 * @return a builder whose last argument falls back to the given value
		 * @throws NullPointerException if {@code fallback} is {@code null} although the
		 * validated value is never {@code null}, as that of constraints, a list, a map or
		 * {@code optional()} is; write {@code nullable()} before to recover with
		 * {@code null}
		 * @since 0.18.0
		 * @see ValueValidator#recover(Object)
		 */
		public NullAccepting<A1, A2, A3, A4, A5, A6, A7, A8, A9, A10, A11, A12, A13, A14, A15, R1, R2, R3, R4, R5, R6, R7, R8, R9, R10, R11, R12, R13, R14, R15> recover(
				R15 fallback) {
			return new NullAccepting<>(this.d1, this.d2, this.d3, this.d4, this.d5, this.d6, this.d7, this.d8, this.d9,
					this.d10, this.d11, this.d12, this.d13, this.d14, this.d15.recovering(fallback));
		}

		/**
		 * Produces the result of the given function when the value of the last added
		 * argument is {@code null} or invalid, so that the argument never fails.
		 *
		 * <p>
		 * The function is given the violations of the invalid value, and no violation for
		 * a {@code null} value, to which the constraints of the argument are not applied.
		 * It must not return {@code null} for a validated value that is never
		 * {@code null}, as that of constraints, a list, a map or {@code optional()} is:
		 * the validation then fails with {@code NullPointerException}. Write
		 * {@code nullable()} before to recover with {@code null}.
		 * @param fallback the function that produces a value from the violations
		 * @return a builder whose last argument falls back to the result of the function
		 * @since 0.18.0
		 * @see ValueValidator#recoverWith(Function)
		 */
		public NullAccepting<A1, A2, A3, A4, A5, A6, A7, A8, A9, A10, A11, A12, A13, A14, A15, R1, R2, R3, R4, R5, R6, R7, R8, R9, R10, R11, R12, R13, R14, R15> recoverWith(
				Function<? super ConstraintViolations, ? extends R15> fallback) {
			return new NullAccepting<>(this.d1, this.d2, this.d3, this.d4, this.d5, this.d6, this.d7, this.d8, this.d9,
					this.d10, this.d11, this.d12, this.d13, this.d14, this.d15.recoveringWith(fallback));
		}

	}

	/**
	 * The builder after {@code optional()} of an argument that is read from a key: an
	 * invalid value can still be replaced with {@code recover}.
	 *
	 * @param <A1> type of the first argument
	 * @param <A2> type of argument at position 2
	 * @param <A3> type of argument at position 3
	 * @param <A4> type of argument at position 4
	 * @param <A5> type of argument at position 5
	 * @param <A6> type of argument at position 6
	 * @param <A7> type of argument at position 7
	 * @param <A8> type of argument at position 8
	 * @param <A9> type of argument at position 9
	 * @param <A10> type of argument at position 10
	 * @param <A11> type of argument at position 11
	 * @param <A12> type of argument at position 12
	 * @param <A13> type of argument at position 13
	 * @param <A14> type of argument at position 14
	 * @param <A15> type of argument at position 15
	 * @param <R1> type of the validated value of the first argument
	 * @param <R2> type of the validated value of argument at position 2
	 * @param <R3> type of the validated value of argument at position 3
	 * @param <R4> type of the validated value of argument at position 4
	 * @param <R5> type of the validated value of argument at position 5
	 * @param <R6> type of the validated value of argument at position 6
	 * @param <R7> type of the validated value of argument at position 7
	 * @param <R8> type of the validated value of argument at position 8
	 * @param <R9> type of the validated value of argument at position 9
	 * @param <R10> type of the validated value of argument at position 10
	 * @param <R11> type of the validated value of argument at position 11
	 * @param <R12> type of the validated value of argument at position 12
	 * @param <R13> type of the validated value of argument at position 13
	 * @param <R14> type of the validated value of argument at position 14
	 * @param <R15> type of the validated value of argument at position 15
	 * @since 0.18.0
	 */
	public static final class KeyedOptional<A1, A2, A3, A4, A5, A6, A7, A8, A9, A10, A11, A12, A13, A14, A15, R1 extends @Nullable Object, R2 extends @Nullable Object, R3 extends @Nullable Object, R4 extends @Nullable Object, R5 extends @Nullable Object, R6 extends @Nullable Object, R7 extends @Nullable Object, R8 extends @Nullable Object, R9 extends @Nullable Object, R10 extends @Nullable Object, R11 extends @Nullable Object, R12 extends @Nullable Object, R13 extends @Nullable Object, R14 extends @Nullable Object, R15 extends @Nullable Object>
			extends
			OptionalAccepting<A1, A2, A3, A4, A5, A6, A7, A8, A9, A10, A11, A12, A13, A14, A15, R1, R2, R3, R4, R5, R6, R7, R8, R9, R10, R11, R12, R13, R14, R15> {

		KeyedOptional(ReversibleArgumentDefinition<A1, R1> d1, ReversibleArgumentDefinition<A2, R2> d2,
				ReversibleArgumentDefinition<A3, R3> d3, ReversibleArgumentDefinition<A4, R4> d4,
				ReversibleArgumentDefinition<A5, R5> d5, ReversibleArgumentDefinition<A6, R6> d6,
				ReversibleArgumentDefinition<A7, R7> d7, ReversibleArgumentDefinition<A8, R8> d8,
				ReversibleArgumentDefinition<A9, R9> d9, ReversibleArgumentDefinition<A10, R10> d10,
				ReversibleArgumentDefinition<A11, R11> d11, ReversibleArgumentDefinition<A12, R12> d12,
				ReversibleArgumentDefinition<A13, R13> d13, ReversibleArgumentDefinition<A14, R14> d14,
				ReversibleArgumentDefinition<A15, R15> d15) {
			super(d1, d2, d3, d4, d5, d6, d7, d8, d9, d10, d11, d12, d13, d14, d15);
		}

		/**
		 * Produces the given value when the value of the last added argument is
		 * {@code null} or invalid, so that the argument never fails.
		 *
		 * <p>
		 * A {@code null} value succeeds with the fallback and the constraints of the
		 * argument are not applied to it; the fallback itself is not validated. Every
		 * violation of any other value is replaced with the fallback, including the one
		 * of a value read from a map that does not represent the type of the argument.
		 * @param fallback the value produced instead of a failure
		 * @return a builder whose last argument falls back to the given value
		 * @throws NullPointerException if {@code fallback} is {@code null} although the
		 * validated value is never {@code null}, as that of constraints, a list, a map or
		 * {@code optional()} is; write {@code nullable()} before to recover with
		 * {@code null}
		 * @since 0.18.0
		 * @see ValueValidator#recover(Object)
		 */
		public OptionalAccepting<A1, A2, A3, A4, A5, A6, A7, A8, A9, A10, A11, A12, A13, A14, A15, R1, R2, R3, R4, R5, R6, R7, R8, R9, R10, R11, R12, R13, R14, R15> recover(
				R15 fallback) {
			return new OptionalAccepting<>(this.d1, this.d2, this.d3, this.d4, this.d5, this.d6, this.d7, this.d8,
					this.d9, this.d10, this.d11, this.d12, this.d13, this.d14, this.d15.recovering(fallback));
		}

		/**
		 * Produces the result of the given function when the value of the last added
		 * argument is {@code null} or invalid, so that the argument never fails.
		 *
		 * <p>
		 * The function is given the violations of the invalid value, and no violation for
		 * a {@code null} value, to which the constraints of the argument are not applied.
		 * It must not return {@code null} for a validated value that is never
		 * {@code null}, as that of constraints, a list, a map or {@code optional()} is:
		 * the validation then fails with {@code NullPointerException}. Write
		 * {@code nullable()} before to recover with {@code null}.
		 * @param fallback the function that produces a value from the violations
		 * @return a builder whose last argument falls back to the result of the function
		 * @since 0.18.0
		 * @see ValueValidator#recoverWith(Function)
		 */
		public OptionalAccepting<A1, A2, A3, A4, A5, A6, A7, A8, A9, A10, A11, A12, A13, A14, A15, R1, R2, R3, R4, R5, R6, R7, R8, R9, R10, R11, R12, R13, R14, R15> recoverWith(
				Function<? super ConstraintViolations, ? extends R15> fallback) {
			return new OptionalAccepting<>(this.d1, this.d2, this.d3, this.d4, this.d5, this.d6, this.d7, this.d8,
					this.d9, this.d10, this.d11, this.d12, this.d13, this.d14, this.d15.recoveringWith(fallback));
		}

	}

	/**
	 * The builder after an argument that is read from a key produces an {@code Optional}:
	 * an absent key and an explicit {@code null}, which are both accepted, can be told
	 * apart with {@link #required()} and {@link #rejectingNull()}. There is no
	 * {@code presence()}, which would wrap the {@code Optional} in a {@code Presence}:
	 * {@code nullable().presence()} gives the three states.
	 *
	 * @param <A1> type of the first argument
	 * @param <A2> type of argument at position 2
	 * @param <A3> type of argument at position 3
	 * @param <A4> type of argument at position 4
	 * @param <A5> type of argument at position 5
	 * @param <A6> type of argument at position 6
	 * @param <A7> type of argument at position 7
	 * @param <A8> type of argument at position 8
	 * @param <A9> type of argument at position 9
	 * @param <A10> type of argument at position 10
	 * @param <A11> type of argument at position 11
	 * @param <A12> type of argument at position 12
	 * @param <A13> type of argument at position 13
	 * @param <A14> type of argument at position 14
	 * @param <A15> type of argument at position 15
	 * @param <R1> type of the validated value of the first argument
	 * @param <R2> type of the validated value of argument at position 2
	 * @param <R3> type of the validated value of argument at position 3
	 * @param <R4> type of the validated value of argument at position 4
	 * @param <R5> type of the validated value of argument at position 5
	 * @param <R6> type of the validated value of argument at position 6
	 * @param <R7> type of the validated value of argument at position 7
	 * @param <R8> type of the validated value of argument at position 8
	 * @param <R9> type of the validated value of argument at position 9
	 * @param <R10> type of the validated value of argument at position 10
	 * @param <R11> type of the validated value of argument at position 11
	 * @param <R12> type of the validated value of argument at position 12
	 * @param <R13> type of the validated value of argument at position 13
	 * @param <R14> type of the validated value of argument at position 14
	 * @param <R15> type of the validated value of argument at position 15
	 * @since 0.18.0
	 */
	public static sealed class OptionalAccepting<A1, A2, A3, A4, A5, A6, A7, A8, A9, A10, A11, A12, A13, A14, A15, R1 extends @Nullable Object, R2 extends @Nullable Object, R3 extends @Nullable Object, R4 extends @Nullable Object, R5 extends @Nullable Object, R6 extends @Nullable Object, R7 extends @Nullable Object, R8 extends @Nullable Object, R9 extends @Nullable Object, R10 extends @Nullable Object, R11 extends @Nullable Object, R12 extends @Nullable Object, R13 extends @Nullable Object, R14 extends @Nullable Object, R15 extends @Nullable Object>
			extends
			ReversibleArguments15ValidatorBuilder<A1, A2, A3, A4, A5, A6, A7, A8, A9, A10, A11, A12, A13, A14, A15, R1, R2, R3, R4, R5, R6, R7, R8, R9, R10, R11, R12, R13, R14, R15>
			implements
			MessageModifiers<OptionalAccepting<A1, A2, A3, A4, A5, A6, A7, A8, A9, A10, A11, A12, A13, A14, A15, R1, R2, R3, R4, R5, R6, R7, R8, R9, R10, R11, R12, R13, R14, R15>>permits KeyedOptional {

		OptionalAccepting(ReversibleArgumentDefinition<A1, R1> d1, ReversibleArgumentDefinition<A2, R2> d2,
				ReversibleArgumentDefinition<A3, R3> d3, ReversibleArgumentDefinition<A4, R4> d4,
				ReversibleArgumentDefinition<A5, R5> d5, ReversibleArgumentDefinition<A6, R6> d6,
				ReversibleArgumentDefinition<A7, R7> d7, ReversibleArgumentDefinition<A8, R8> d8,
				ReversibleArgumentDefinition<A9, R9> d9, ReversibleArgumentDefinition<A10, R10> d10,
				ReversibleArgumentDefinition<A11, R11> d11, ReversibleArgumentDefinition<A12, R12> d12,
				ReversibleArgumentDefinition<A13, R13> d13, ReversibleArgumentDefinition<A14, R14> d14,
				ReversibleArgumentDefinition<A15, R15> d15) {
			super(d1, d2, d3, d4, d5, d6, d7, d8, d9, d10, d11, d12, d13, d14, d15);
		}

		@Override
		public OptionalAccepting<A1, A2, A3, A4, A5, A6, A7, A8, A9, A10, A11, A12, A13, A14, A15, R1, R2, R3, R4, R5, R6, R7, R8, R9, R10, R11, R12, R13, R14, R15> label(
				String label) {
			return new OptionalAccepting<>(this.d1, this.d2, this.d3, this.d4, this.d5, this.d6, this.d7, this.d8,
					this.d9, this.d10, this.d11, this.d12, this.d13, this.d14,
					this.d15.withMessages(this.d15.messages().withLabel(label)));
		}

		@Override
		public OptionalAccepting<A1, A2, A3, A4, A5, A6, A7, A8, A9, A10, A11, A12, A13, A14, A15, R1, R2, R3, R4, R5, R6, R7, R8, R9, R10, R11, R12, R13, R14, R15> typeMessage(
				ViolationMessage message) {
			return new OptionalAccepting<>(this.d1, this.d2, this.d3, this.d4, this.d5, this.d6, this.d7, this.d8,
					this.d9, this.d10, this.d11, this.d12, this.d13, this.d14,
					this.d15.withMessages(this.d15.messages().withType(message)));
		}

		/**
		 * Requires the key of the last added argument although its value may be
		 * {@code null}, for a contract such as "{@code deletedAt} must be sent, as
		 * {@code null} if there is none".
		 *
		 * <pre>{@code
		 * ._instant("deletedAt").nullable().required()
		 * }</pre>
		 *
		 * <p>
		 * With {@code fromMap}, an absent key is rejected with {@code object.required}
		 * and the argument is not validated. A key that is present is validated as
		 * before, so an explicit {@code null} is accepted by {@code optional()},
		 * {@code nullable()}, {@code defaultValue} and {@code recover}, which are written
		 * before this modifier. The argument is described as a
		 * {@link am.ik.yavi.core.ValueDescription.Required}, so its JSON Schema is
		 * {@code required} and allows the type {@code null}. An argument that does not
		 * accept {@code null} requires its key anyway, so its builder does not have this
		 * modifier.
		 *
		 * <p>
		 * With {@code apply}, the argument has no absent state and is validated as
		 * before. This is the last modifier of an argument: the returned builder has
		 * none.
		 * @return a builder whose last argument requires its key
		 * @since 0.18.0
		 * @see #rejectingNull()
		 */
		public ReversibleArguments15ValidatorBuilder<A1, A2, A3, A4, A5, A6, A7, A8, A9, A10, A11, A12, A13, A14, A15, R1, R2, R3, R4, R5, R6, R7, R8, R9, R10, R11, R12, R13, R14, R15> required() {
			return new ReversibleArguments15ValidatorBuilder<>(this.d1, this.d2, this.d3, this.d4, this.d5, this.d6,
					this.d7, this.d8, this.d9, this.d10, this.d11, this.d12, this.d13, this.d14,
					this.d15.withStrictness(ObjectInputValidator.Strictness.REQUIRED));
		}

		/**
		 * Requires the key of the last added argument, as {@link #required()} does and
		 * reports a missing value with the given text instead of the message of
		 * {@code object.required}, for a value that only a person can tell how to give,
		 * such as a group of checkboxes that sends no key when no box is checked.
		 *
		 * <pre>{@code
		 * ._list("roles", Yavi._string()).required("Select at least one role")
		 * }</pre>
		 *
		 * <p>
		 * The text is the message: a message formatter that has a message for
		 * {@code object.required} does not replace it (see
		 * {@link ViolationMessage#withText(String)}). The message key
		 * {@code object.required} and the arguments are kept: <code>{0}</code> is the
		 * name or the label of the argument. With {@code fromMap}, the message is
		 * reported for an absent key and for text without a value. An explicit
		 * {@code null} is not missing: it is reported by a constraint that rejects it, or
		 * else with {@code object.notNull}.
		 *
		 * <p>
		 * With {@code apply}, the argument has no absent state and is validated as
		 * before. This is the last modifier of an argument: the returned builder has
		 * none, so one that would accept a missing value cannot follow.
		 * @param messageFormat the text of the message of a missing value
		 * @return a builder whose last argument requires its key
		 * @since 0.18.0
		 */
		public ReversibleArguments15ValidatorBuilder<A1, A2, A3, A4, A5, A6, A7, A8, A9, A10, A11, A12, A13, A14, A15, R1, R2, R3, R4, R5, R6, R7, R8, R9, R10, R11, R12, R13, R14, R15> required(
				String messageFormat) {
			return this.required(ViolationMessage.Default.OBJECT_REQUIRED.withText(messageFormat));
		}

		/**
		 * Requires the key of the last added argument, as {@link #required()} does and
		 * reports a missing value with the given message instead of the one of
		 * {@code object.required}. Both the message key and the message format are
		 * replaced, so that a resource bundle can hold the message of this argument.
		 * @param message the message of a missing value
		 * @return a builder whose last argument requires its key
		 * @since 0.18.0
		 * @see #required(String)
		 */
		public ReversibleArguments15ValidatorBuilder<A1, A2, A3, A4, A5, A6, A7, A8, A9, A10, A11, A12, A13, A14, A15, R1, R2, R3, R4, R5, R6, R7, R8, R9, R10, R11, R12, R13, R14, R15> required(
				ViolationMessage message) {
			return new ReversibleArguments15ValidatorBuilder<>(this.d1, this.d2, this.d3, this.d4, this.d5, this.d6,
					this.d7, this.d8, this.d9, this.d10, this.d11, this.d12, this.d13, this.d14,
					this.d15.withStrictness(ObjectInputValidator.Strictness.REQUIRED)
						.withMessages(this.d15.messages().withRequired(message)));
		}

		/**
		 * Rejects an explicit {@code null} for the last added argument although its key
		 * may be absent, for a contract such as "{@code bio} may be omitted, and is a
		 * text if it is sent".
		 *
		 * <pre>{@code
		 * ._string("bio").optional().rejectingNull() // Optional.empty() only for an absent key
		 * ._integer("page").defaultValue(1).rejectingNull() // 1 only for an absent key
		 * }</pre>
		 *
		 * <p>
		 * With {@code fromMap}, an explicit {@code null} is rejected with
		 * {@code object.notNull} and the argument is not validated. An absent key is
		 * validated as {@code null}, as before, so it is what {@code optional()},
		 * {@code nullable()}, {@code defaultValue} and {@code recover}, which are written
		 * before this modifier, accept: the empty {@code Optional}, the {@code null} or
		 * the default value of the validated argument stands for an absent key only. The
		 * argument is described as a {@link am.ik.yavi.core.ValueDescription.Presence},
		 * so its JSON Schema is not {@code required} and does not allow the type
		 * {@code null}. A parameter with an empty value, which is read as {@code null},
		 * is present and therefore rejected.
		 *
		 * <p>
		 * With {@code apply}, the argument has no absent state and is validated as
		 * before: {@code null} is the absent value. This is the last modifier of an
		 * argument: the returned builder has none. To be given the three states, use
		 * {@code presence()} of an argument that is {@code nullable()}.
		 * @return a builder whose last argument rejects an explicit {@code null}
		 * @since 0.18.0
		 * @see #required()
		 */
		public ReversibleArguments15ValidatorBuilder<A1, A2, A3, A4, A5, A6, A7, A8, A9, A10, A11, A12, A13, A14, A15, R1, R2, R3, R4, R5, R6, R7, R8, R9, R10, R11, R12, R13, R14, R15> rejectingNull() {
			return new ReversibleArguments15ValidatorBuilder<>(this.d1, this.d2, this.d3, this.d4, this.d5, this.d6,
					this.d7, this.d8, this.d9, this.d10, this.d11, this.d12, this.d13, this.d14,
					this.d15.withStrictness(ObjectInputValidator.Strictness.REJECTING_NULL));
		}

	}

	/**
	 * The builder after {@code recover} or {@code recoverWith} of an argument that is
	 * read from a key: what {@code null} produces can still be changed, while an invalid
	 * value is replaced with the fallback.
	 *
	 * @param <A1> type of the first argument
	 * @param <A2> type of argument at position 2
	 * @param <A3> type of argument at position 3
	 * @param <A4> type of argument at position 4
	 * @param <A5> type of argument at position 5
	 * @param <A6> type of argument at position 6
	 * @param <A7> type of argument at position 7
	 * @param <A8> type of argument at position 8
	 * @param <A9> type of argument at position 9
	 * @param <A10> type of argument at position 10
	 * @param <A11> type of argument at position 11
	 * @param <A12> type of argument at position 12
	 * @param <A13> type of argument at position 13
	 * @param <A14> type of argument at position 14
	 * @param <A15> type of argument at position 15
	 * @param <R1> type of the validated value of the first argument
	 * @param <R2> type of the validated value of argument at position 2
	 * @param <R3> type of the validated value of argument at position 3
	 * @param <R4> type of the validated value of argument at position 4
	 * @param <R5> type of the validated value of argument at position 5
	 * @param <R6> type of the validated value of argument at position 6
	 * @param <R7> type of the validated value of argument at position 7
	 * @param <R8> type of the validated value of argument at position 8
	 * @param <R9> type of the validated value of argument at position 9
	 * @param <R10> type of the validated value of argument at position 10
	 * @param <R11> type of the validated value of argument at position 11
	 * @param <R12> type of the validated value of argument at position 12
	 * @param <R13> type of the validated value of argument at position 13
	 * @param <R14> type of the validated value of argument at position 14
	 * @param <R15> type of the validated value of argument at position 15
	 * @since 0.18.0
	 */
	public static final class KeyedRecovered<A1, A2, A3, A4, A5, A6, A7, A8, A9, A10, A11, A12, A13, A14, A15, R1 extends @Nullable Object, R2 extends @Nullable Object, R3 extends @Nullable Object, R4 extends @Nullable Object, R5 extends @Nullable Object, R6 extends @Nullable Object, R7 extends @Nullable Object, R8 extends @Nullable Object, R9 extends @Nullable Object, R10 extends @Nullable Object, R11 extends @Nullable Object, R12 extends @Nullable Object, R13 extends @Nullable Object, R14 extends @Nullable Object, R15 extends @Nullable Object>
			extends
			NullAccepting<A1, A2, A3, A4, A5, A6, A7, A8, A9, A10, A11, A12, A13, A14, A15, R1, R2, R3, R4, R5, R6, R7, R8, R9, R10, R11, R12, R13, R14, R15> {

		KeyedRecovered(ReversibleArgumentDefinition<A1, R1> d1, ReversibleArgumentDefinition<A2, R2> d2,
				ReversibleArgumentDefinition<A3, R3> d3, ReversibleArgumentDefinition<A4, R4> d4,
				ReversibleArgumentDefinition<A5, R5> d5, ReversibleArgumentDefinition<A6, R6> d6,
				ReversibleArgumentDefinition<A7, R7> d7, ReversibleArgumentDefinition<A8, R8> d8,
				ReversibleArgumentDefinition<A9, R9> d9, ReversibleArgumentDefinition<A10, R10> d10,
				ReversibleArgumentDefinition<A11, R11> d11, ReversibleArgumentDefinition<A12, R12> d12,
				ReversibleArgumentDefinition<A13, R13> d13, ReversibleArgumentDefinition<A14, R14> d14,
				ReversibleArgumentDefinition<A15, R15> d15) {
			super(d1, d2, d3, d4, d5, d6, d7, d8, d9, d10, d11, d12, d13, d14, d15);
		}

		/**
		 * Accepts a {@code null} value for the last added argument as an absent value.
		 *
		 * <p>
		 * A {@code null} value succeeds with an empty {@link Optional} and the
		 * constraints of the argument, such as {@code notNull()}, are not applied to it.
		 * Any other value is validated as before and wrapped in an {@link Optional}.
		 * @return a builder whose last argument produces an optional value
		 * @since 0.18.0
		 * @see ValueValidator#optional()
		 */
		public OptionalAccepting<A1, A2, A3, A4, A5, A6, A7, A8, A9, A10, A11, A12, A13, A14, A15, R1, R2, R3, R4, R5, R6, R7, R8, R9, R10, R11, R12, R13, R14, Optional<@NonNull R15>> optional() {
			return new OptionalAccepting<>(this.d1, this.d2, this.d3, this.d4, this.d5, this.d6, this.d7, this.d8,
					this.d9, this.d10, this.d11, this.d12, this.d13, this.d14, this.d15.asOptional());
		}

		/**
		 * Accepts a {@code null} value for the last added argument and produces
		 * {@code null} for it.
		 *
		 * <p>
		 * A {@code null} value succeeds with {@code null} and the constraints of the
		 * argument, such as {@code notNull()}, are not applied to it. Any other value is
		 * validated as before. The type of the validated value becomes nullable, so a
		 * nullness checker requires the function given to {@code apply} to accept
		 * {@code null} for this argument.
		 * @return a builder whose last argument accepts {@code null}
		 * @since 0.18.0
		 * @see ValueValidator#nullable()
		 */
		public NullAccepting<A1, A2, A3, A4, A5, A6, A7, A8, A9, A10, A11, A12, A13, A14, A15, R1, R2, R3, R4, R5, R6, R7, R8, R9, R10, R11, R12, R13, R14, @Nullable R15> nullable() {
			return new NullAccepting<>(this.d1, this.d2, this.d3, this.d4, this.d5, this.d6, this.d7, this.d8, this.d9,
					this.d10, this.d11, this.d12, this.d13, this.d14, this.d15.asNullable());
		}

		/**
		 * Produces the given value when the value of the last added argument is
		 * {@code null}.
		 *
		 * <p>
		 * A {@code null} value succeeds with the default value and the constraints of the
		 * argument are not applied to it; the default value itself is not validated. Any
		 * other value is validated as before.
		 * @param defaultValue the value produced for a {@code null} value
		 * @return a builder whose last argument falls back to the default value
		 * @throws NullPointerException if {@code defaultValue} is {@code null} although
		 * the validated value is never {@code null}, as that of constraints, a list or a
		 * map is; {@code nullable()} is what produces {@code null}
		 * @since 0.18.0
		 * @see ValueValidator#defaultValue(Object)
		 */
		public NullAccepting<A1, A2, A3, A4, A5, A6, A7, A8, A9, A10, A11, A12, A13, A14, A15, R1, R2, R3, R4, R5, R6, R7, R8, R9, R10, R11, R12, R13, R14, R15> defaultValue(
				R15 defaultValue) {
			return new NullAccepting<>(this.d1, this.d2, this.d3, this.d4, this.d5, this.d6, this.d7, this.d8, this.d9,
					this.d10, this.d11, this.d12, this.d13, this.d14, this.d15.withDefault(defaultValue));
		}

	}

	/**
	 * The builder after an argument that is read from a key accepts {@code null}, with
	 * {@code nullable()}, {@code defaultValue} or {@code recover}, or with a
	 * {@link NullAcceptingValueValidator}: an absent key and an explicit {@code null},
	 * which are both accepted, can be told apart with {@link #required()},
	 * {@link #rejectingNull()} and {@link #presence()}.
	 *
	 * @param <A1> type of the first argument
	 * @param <A2> type of argument at position 2
	 * @param <A3> type of argument at position 3
	 * @param <A4> type of argument at position 4
	 * @param <A5> type of argument at position 5
	 * @param <A6> type of argument at position 6
	 * @param <A7> type of argument at position 7
	 * @param <A8> type of argument at position 8
	 * @param <A9> type of argument at position 9
	 * @param <A10> type of argument at position 10
	 * @param <A11> type of argument at position 11
	 * @param <A12> type of argument at position 12
	 * @param <A13> type of argument at position 13
	 * @param <A14> type of argument at position 14
	 * @param <A15> type of argument at position 15
	 * @param <R1> type of the validated value of the first argument
	 * @param <R2> type of the validated value of argument at position 2
	 * @param <R3> type of the validated value of argument at position 3
	 * @param <R4> type of the validated value of argument at position 4
	 * @param <R5> type of the validated value of argument at position 5
	 * @param <R6> type of the validated value of argument at position 6
	 * @param <R7> type of the validated value of argument at position 7
	 * @param <R8> type of the validated value of argument at position 8
	 * @param <R9> type of the validated value of argument at position 9
	 * @param <R10> type of the validated value of argument at position 10
	 * @param <R11> type of the validated value of argument at position 11
	 * @param <R12> type of the validated value of argument at position 12
	 * @param <R13> type of the validated value of argument at position 13
	 * @param <R14> type of the validated value of argument at position 14
	 * @param <R15> type of the validated value of argument at position 15
	 * @since 0.18.0
	 */
	public static sealed class NullAccepting<A1, A2, A3, A4, A5, A6, A7, A8, A9, A10, A11, A12, A13, A14, A15, R1 extends @Nullable Object, R2 extends @Nullable Object, R3 extends @Nullable Object, R4 extends @Nullable Object, R5 extends @Nullable Object, R6 extends @Nullable Object, R7 extends @Nullable Object, R8 extends @Nullable Object, R9 extends @Nullable Object, R10 extends @Nullable Object, R11 extends @Nullable Object, R12 extends @Nullable Object, R13 extends @Nullable Object, R14 extends @Nullable Object, R15 extends @Nullable Object>
			extends
			ReversibleArguments15ValidatorBuilder<A1, A2, A3, A4, A5, A6, A7, A8, A9, A10, A11, A12, A13, A14, A15, R1, R2, R3, R4, R5, R6, R7, R8, R9, R10, R11, R12, R13, R14, R15>
			implements
			MessageModifiers<NullAccepting<A1, A2, A3, A4, A5, A6, A7, A8, A9, A10, A11, A12, A13, A14, A15, R1, R2, R3, R4, R5, R6, R7, R8, R9, R10, R11, R12, R13, R14, R15>>permits KeyedRecoverable,KeyedRecovered,AddedNullAccepting {

		NullAccepting(ReversibleArgumentDefinition<A1, R1> d1, ReversibleArgumentDefinition<A2, R2> d2,
				ReversibleArgumentDefinition<A3, R3> d3, ReversibleArgumentDefinition<A4, R4> d4,
				ReversibleArgumentDefinition<A5, R5> d5, ReversibleArgumentDefinition<A6, R6> d6,
				ReversibleArgumentDefinition<A7, R7> d7, ReversibleArgumentDefinition<A8, R8> d8,
				ReversibleArgumentDefinition<A9, R9> d9, ReversibleArgumentDefinition<A10, R10> d10,
				ReversibleArgumentDefinition<A11, R11> d11, ReversibleArgumentDefinition<A12, R12> d12,
				ReversibleArgumentDefinition<A13, R13> d13, ReversibleArgumentDefinition<A14, R14> d14,
				ReversibleArgumentDefinition<A15, R15> d15) {
			super(d1, d2, d3, d4, d5, d6, d7, d8, d9, d10, d11, d12, d13, d14, d15);
		}

		@Override
		public NullAccepting<A1, A2, A3, A4, A5, A6, A7, A8, A9, A10, A11, A12, A13, A14, A15, R1, R2, R3, R4, R5, R6, R7, R8, R9, R10, R11, R12, R13, R14, R15> label(
				String label) {
			return new NullAccepting<>(this.d1, this.d2, this.d3, this.d4, this.d5, this.d6, this.d7, this.d8, this.d9,
					this.d10, this.d11, this.d12, this.d13, this.d14,
					this.d15.withMessages(this.d15.messages().withLabel(label)));
		}

		@Override
		public NullAccepting<A1, A2, A3, A4, A5, A6, A7, A8, A9, A10, A11, A12, A13, A14, A15, R1, R2, R3, R4, R5, R6, R7, R8, R9, R10, R11, R12, R13, R14, R15> typeMessage(
				ViolationMessage message) {
			return new NullAccepting<>(this.d1, this.d2, this.d3, this.d4, this.d5, this.d6, this.d7, this.d8, this.d9,
					this.d10, this.d11, this.d12, this.d13, this.d14,
					this.d15.withMessages(this.d15.messages().withType(message)));
		}

		/**
		 * Requires the key of the last added argument although its value may be
		 * {@code null}, for a contract such as "{@code deletedAt} must be sent, as
		 * {@code null} if there is none".
		 *
		 * <pre>{@code
		 * ._instant("deletedAt").nullable().required()
		 * }</pre>
		 *
		 * <p>
		 * With {@code fromMap}, an absent key is rejected with {@code object.required}
		 * and the argument is not validated. A key that is present is validated as
		 * before, so an explicit {@code null} is accepted by {@code optional()},
		 * {@code nullable()}, {@code defaultValue} and {@code recover}, which are written
		 * before this modifier. The argument is described as a
		 * {@link am.ik.yavi.core.ValueDescription.Required}, so its JSON Schema is
		 * {@code required} and allows the type {@code null}. An argument that does not
		 * accept {@code null} requires its key anyway, so its builder does not have this
		 * modifier.
		 *
		 * <p>
		 * With {@code apply}, the argument has no absent state and is validated as
		 * before. This is the last modifier of an argument: the returned builder has
		 * none.
		 * @return a builder whose last argument requires its key
		 * @since 0.18.0
		 * @see #rejectingNull()
		 */
		public ReversibleArguments15ValidatorBuilder<A1, A2, A3, A4, A5, A6, A7, A8, A9, A10, A11, A12, A13, A14, A15, R1, R2, R3, R4, R5, R6, R7, R8, R9, R10, R11, R12, R13, R14, R15> required() {
			return new ReversibleArguments15ValidatorBuilder<>(this.d1, this.d2, this.d3, this.d4, this.d5, this.d6,
					this.d7, this.d8, this.d9, this.d10, this.d11, this.d12, this.d13, this.d14,
					this.d15.withStrictness(ObjectInputValidator.Strictness.REQUIRED));
		}

		/**
		 * Requires the key of the last added argument, as {@link #required()} does and
		 * reports a missing value with the given text instead of the message of
		 * {@code object.required}, for a value that only a person can tell how to give,
		 * such as a group of checkboxes that sends no key when no box is checked.
		 *
		 * <pre>{@code
		 * ._list("roles", Yavi._string()).required("Select at least one role")
		 * }</pre>
		 *
		 * <p>
		 * The text is the message: a message formatter that has a message for
		 * {@code object.required} does not replace it (see
		 * {@link ViolationMessage#withText(String)}). The message key
		 * {@code object.required} and the arguments are kept: <code>{0}</code> is the
		 * name or the label of the argument. With {@code fromMap}, the message is
		 * reported for an absent key and for text without a value. An explicit
		 * {@code null} is not missing: it is reported by a constraint that rejects it, or
		 * else with {@code object.notNull}.
		 *
		 * <p>
		 * With {@code apply}, the argument has no absent state and is validated as
		 * before. This is the last modifier of an argument: the returned builder has
		 * none, so one that would accept a missing value cannot follow.
		 * @param messageFormat the text of the message of a missing value
		 * @return a builder whose last argument requires its key
		 * @since 0.18.0
		 */
		public ReversibleArguments15ValidatorBuilder<A1, A2, A3, A4, A5, A6, A7, A8, A9, A10, A11, A12, A13, A14, A15, R1, R2, R3, R4, R5, R6, R7, R8, R9, R10, R11, R12, R13, R14, R15> required(
				String messageFormat) {
			return this.required(ViolationMessage.Default.OBJECT_REQUIRED.withText(messageFormat));
		}

		/**
		 * Requires the key of the last added argument, as {@link #required()} does and
		 * reports a missing value with the given message instead of the one of
		 * {@code object.required}. Both the message key and the message format are
		 * replaced, so that a resource bundle can hold the message of this argument.
		 * @param message the message of a missing value
		 * @return a builder whose last argument requires its key
		 * @since 0.18.0
		 * @see #required(String)
		 */
		public ReversibleArguments15ValidatorBuilder<A1, A2, A3, A4, A5, A6, A7, A8, A9, A10, A11, A12, A13, A14, A15, R1, R2, R3, R4, R5, R6, R7, R8, R9, R10, R11, R12, R13, R14, R15> required(
				ViolationMessage message) {
			return new ReversibleArguments15ValidatorBuilder<>(this.d1, this.d2, this.d3, this.d4, this.d5, this.d6,
					this.d7, this.d8, this.d9, this.d10, this.d11, this.d12, this.d13, this.d14,
					this.d15.withStrictness(ObjectInputValidator.Strictness.REQUIRED)
						.withMessages(this.d15.messages().withRequired(message)));
		}

		/**
		 * Rejects an explicit {@code null} for the last added argument although its key
		 * may be absent, for a contract such as "{@code bio} may be omitted, and is a
		 * text if it is sent".
		 *
		 * <pre>{@code
		 * ._string("bio").optional().rejectingNull() // Optional.empty() only for an absent key
		 * ._integer("page").defaultValue(1).rejectingNull() // 1 only for an absent key
		 * }</pre>
		 *
		 * <p>
		 * With {@code fromMap}, an explicit {@code null} is rejected with
		 * {@code object.notNull} and the argument is not validated. An absent key is
		 * validated as {@code null}, as before, so it is what {@code optional()},
		 * {@code nullable()}, {@code defaultValue} and {@code recover}, which are written
		 * before this modifier, accept: the empty {@code Optional}, the {@code null} or
		 * the default value of the validated argument stands for an absent key only. The
		 * argument is described as a {@link am.ik.yavi.core.ValueDescription.Presence},
		 * so its JSON Schema is not {@code required} and does not allow the type
		 * {@code null}. A parameter with an empty value, which is read as {@code null},
		 * is present and therefore rejected.
		 *
		 * <p>
		 * With {@code apply}, the argument has no absent state and is validated as
		 * before: {@code null} is the absent value. This is the last modifier of an
		 * argument: the returned builder has none. To be given the three states, use
		 * {@code presence()} of an argument that is {@code nullable()}.
		 * @return a builder whose last argument rejects an explicit {@code null}
		 * @since 0.18.0
		 * @see #required()
		 */
		public ReversibleArguments15ValidatorBuilder<A1, A2, A3, A4, A5, A6, A7, A8, A9, A10, A11, A12, A13, A14, A15, R1, R2, R3, R4, R5, R6, R7, R8, R9, R10, R11, R12, R13, R14, R15> rejectingNull() {
			return new ReversibleArguments15ValidatorBuilder<>(this.d1, this.d2, this.d3, this.d4, this.d5, this.d6,
					this.d7, this.d8, this.d9, this.d10, this.d11, this.d12, this.d13, this.d14,
					this.d15.withStrictness(ObjectInputValidator.Strictness.REJECTING_NULL));
		}

		/**
		 * Tells an absent value of the last added argument from {@code null}, which a
		 * partial update such as a PATCH request needs to leave a property unchanged or
		 * to clear it.
		 *
		 * <p>
		 * With {@code fromMap}, an absent key succeeds with {@link Presence.Absent} and
		 * the argument is not validated, so the key is not required. A key that is
		 * present is validated as before, an explicit {@code null} included, and its
		 * value is given as {@link Presence#ofNullable(Object)}: an explicit {@code null}
		 * is a violation unless the argument is {@code nullable()}. An argument that is
		 * {@code optional()} has no {@code presence()}, which would wrap its
		 * {@code Optional}: {@code nullable()} gives the three states. A parameter with
		 * an empty value, which is read as {@code null}, is present.
		 *
		 * <p>
		 * With {@code apply}, the argument is a {@link Presence} that is validated in the
		 * same way. This is the last modifier of an argument: the returned builder has
		 * none, so {@code optional()}, {@code nullable()}, {@code defaultValue} and
		 * {@code recover} are written before it and apply to the value of a key that is
		 * present.
		 * @return a builder whose last argument is a value that may be absent
		 * @since 0.18.0
		 * @see ValueValidator#liftPresence()
		 */
		public ReversibleArguments15ValidatorBuilder<A1, A2, A3, A4, A5, A6, A7, A8, A9, A10, A11, A12, A13, A14, Presence<? extends A15>, R1, R2, R3, R4, R5, R6, R7, R8, R9, R10, R11, R12, R13, R14, Presence<@NonNull R15>> presence() {
			return new ReversibleArguments15ValidatorBuilder<>(this.d1, this.d2, this.d3, this.d4, this.d5, this.d6,
					this.d7, this.d8, this.d9, this.d10, this.d11, this.d12, this.d13, this.d14,
					this.d15.withPresence());
		}

	}

	/**
	 * The builder directly after an argument that is read from a key is added with a
	 * validator that accepts {@code null}: before the modifiers of {@link NullAccepting},
	 * {@link #withheld()} holds the value of the argument back from what shows the values
	 * of an object again. It is said once, so the builder that it returns does not have
	 * it; {@code label} and {@code typeMessage} return this builder.
	 *
	 * @param <A1> type of the first argument
	 * @param <A2> type of argument at position 2
	 * @param <A3> type of argument at position 3
	 * @param <A4> type of argument at position 4
	 * @param <A5> type of argument at position 5
	 * @param <A6> type of argument at position 6
	 * @param <A7> type of argument at position 7
	 * @param <A8> type of argument at position 8
	 * @param <A9> type of argument at position 9
	 * @param <A10> type of argument at position 10
	 * @param <A11> type of argument at position 11
	 * @param <A12> type of argument at position 12
	 * @param <A13> type of argument at position 13
	 * @param <A14> type of argument at position 14
	 * @param <A15> type of argument at position 15
	 * @param <R1> type of the validated value of the first argument
	 * @param <R2> type of the validated value of argument at position 2
	 * @param <R3> type of the validated value of argument at position 3
	 * @param <R4> type of the validated value of argument at position 4
	 * @param <R5> type of the validated value of argument at position 5
	 * @param <R6> type of the validated value of argument at position 6
	 * @param <R7> type of the validated value of argument at position 7
	 * @param <R8> type of the validated value of argument at position 8
	 * @param <R9> type of the validated value of argument at position 9
	 * @param <R10> type of the validated value of argument at position 10
	 * @param <R11> type of the validated value of argument at position 11
	 * @param <R12> type of the validated value of argument at position 12
	 * @param <R13> type of the validated value of argument at position 13
	 * @param <R14> type of the validated value of argument at position 14
	 * @param <R15> type of the validated value of argument at position 15
	 * @since 0.18.0
	 */
	public static final class AddedNullAccepting<A1, A2, A3, A4, A5, A6, A7, A8, A9, A10, A11, A12, A13, A14, A15, R1 extends @Nullable Object, R2 extends @Nullable Object, R3 extends @Nullable Object, R4 extends @Nullable Object, R5 extends @Nullable Object, R6 extends @Nullable Object, R7 extends @Nullable Object, R8 extends @Nullable Object, R9 extends @Nullable Object, R10 extends @Nullable Object, R11 extends @Nullable Object, R12 extends @Nullable Object, R13 extends @Nullable Object, R14 extends @Nullable Object, R15 extends @Nullable Object>
			extends
			NullAccepting<A1, A2, A3, A4, A5, A6, A7, A8, A9, A10, A11, A12, A13, A14, A15, R1, R2, R3, R4, R5, R6, R7, R8, R9, R10, R11, R12, R13, R14, R15>
			implements
			Withholdable<NullAccepting<A1, A2, A3, A4, A5, A6, A7, A8, A9, A10, A11, A12, A13, A14, A15, R1, R2, R3, R4, R5, R6, R7, R8, R9, R10, R11, R12, R13, R14, R15>> {

		AddedNullAccepting(ReversibleArgumentDefinition<A1, R1> d1, ReversibleArgumentDefinition<A2, R2> d2,
				ReversibleArgumentDefinition<A3, R3> d3, ReversibleArgumentDefinition<A4, R4> d4,
				ReversibleArgumentDefinition<A5, R5> d5, ReversibleArgumentDefinition<A6, R6> d6,
				ReversibleArgumentDefinition<A7, R7> d7, ReversibleArgumentDefinition<A8, R8> d8,
				ReversibleArgumentDefinition<A9, R9> d9, ReversibleArgumentDefinition<A10, R10> d10,
				ReversibleArgumentDefinition<A11, R11> d11, ReversibleArgumentDefinition<A12, R12> d12,
				ReversibleArgumentDefinition<A13, R13> d13, ReversibleArgumentDefinition<A14, R14> d14,
				ReversibleArgumentDefinition<A15, R15> d15) {
			super(d1, d2, d3, d4, d5, d6, d7, d8, d9, d10, d11, d12, d13, d14, d15);
		}

		@Override
		public NullAccepting<A1, A2, A3, A4, A5, A6, A7, A8, A9, A10, A11, A12, A13, A14, A15, R1, R2, R3, R4, R5, R6, R7, R8, R9, R10, R11, R12, R13, R14, R15> withheld() {
			return new NullAccepting<>(this.d1, this.d2, this.d3, this.d4, this.d5, this.d6, this.d7, this.d8, this.d9,
					this.d10, this.d11, this.d12, this.d13, this.d14, this.d15.asWithheld());
		}

		@Override
		public AddedNullAccepting<A1, A2, A3, A4, A5, A6, A7, A8, A9, A10, A11, A12, A13, A14, A15, R1, R2, R3, R4, R5, R6, R7, R8, R9, R10, R11, R12, R13, R14, R15> label(
				String label) {
			return new AddedNullAccepting<>(this.d1, this.d2, this.d3, this.d4, this.d5, this.d6, this.d7, this.d8,
					this.d9, this.d10, this.d11, this.d12, this.d13, this.d14,
					this.d15.withMessages(this.d15.messages().withLabel(label)));
		}

		@Override
		public AddedNullAccepting<A1, A2, A3, A4, A5, A6, A7, A8, A9, A10, A11, A12, A13, A14, A15, R1, R2, R3, R4, R5, R6, R7, R8, R9, R10, R11, R12, R13, R14, R15> typeMessage(
				ViolationMessage message) {
			return new AddedNullAccepting<>(this.d1, this.d2, this.d3, this.d4, this.d5, this.d6, this.d7, this.d8,
					this.d9, this.d10, this.d11, this.d12, this.d13, this.d14,
					this.d15.withMessages(this.d15.messages().withType(message)));
		}

	}

	/**
	 * The builder after the last argument, which {@code _rest} adds: it creates the
	 * validator as {@link ReversibleArguments15ValidatorBuilder} does and adds no
	 * argument, so the rest is defined once.
	 *
	 * @param <A1> type of the first argument
	 * @param <A2> type of argument at position 2
	 * @param <A3> type of argument at position 3
	 * @param <A4> type of argument at position 4
	 * @param <A5> type of argument at position 5
	 * @param <A6> type of argument at position 6
	 * @param <A7> type of argument at position 7
	 * @param <A8> type of argument at position 8
	 * @param <A9> type of argument at position 9
	 * @param <A10> type of argument at position 10
	 * @param <A11> type of argument at position 11
	 * @param <A12> type of argument at position 12
	 * @param <A13> type of argument at position 13
	 * @param <A14> type of argument at position 14
	 * @param <A15> type of argument at position 15
	 * @param <R1> type of the validated value of the first argument
	 * @param <R2> type of the validated value of argument at position 2
	 * @param <R3> type of the validated value of argument at position 3
	 * @param <R4> type of the validated value of argument at position 4
	 * @param <R5> type of the validated value of argument at position 5
	 * @param <R6> type of the validated value of argument at position 6
	 * @param <R7> type of the validated value of argument at position 7
	 * @param <R8> type of the validated value of argument at position 8
	 * @param <R9> type of the validated value of argument at position 9
	 * @param <R10> type of the validated value of argument at position 10
	 * @param <R11> type of the validated value of argument at position 11
	 * @param <R12> type of the validated value of argument at position 12
	 * @param <R13> type of the validated value of argument at position 13
	 * @param <R14> type of the validated value of argument at position 14
	 * @param <R15> type of the validated value of argument at position 15
	 * @since 0.18.0
	 */
	public static sealed class Complete<A1, A2, A3, A4, A5, A6, A7, A8, A9, A10, A11, A12, A13, A14, A15, R1 extends @Nullable Object, R2 extends @Nullable Object, R3 extends @Nullable Object, R4 extends @Nullable Object, R5 extends @Nullable Object, R6 extends @Nullable Object, R7 extends @Nullable Object, R8 extends @Nullable Object, R9 extends @Nullable Object, R10 extends @Nullable Object, R11 extends @Nullable Object, R12 extends @Nullable Object, R13 extends @Nullable Object, R14 extends @Nullable Object, R15 extends @Nullable Object> permits Rest {

		final ReversibleArguments15ValidatorBuilder<A1, A2, A3, A4, A5, A6, A7, A8, A9, A10, A11, A12, A13, A14, A15, R1, R2, R3, R4, R5, R6, R7, R8, R9, R10, R11, R12, R13, R14, R15> builder;

		Complete(
				ReversibleArguments15ValidatorBuilder<A1, A2, A3, A4, A5, A6, A7, A8, A9, A10, A11, A12, A13, A14, A15, R1, R2, R3, R4, R5, R6, R7, R8, R9, R10, R11, R12, R13, R14, R15> builder) {
			this.builder = builder;
		}

		/**
		 * Builds an {@link Arguments15Validator} from the added arguments and the given
		 * function, as {@link ReversibleArguments15ValidatorBuilder#apply} does. The rest
		 * is an argument: a map whose values are validated, and an empty map if it is
		 * {@code null}.
		 * @param <X> type of the result
		 * @param f function that creates the result from the validated values
		 * @return a new arguments validator
		 * @throws IllegalArgumentException if two arguments have the same name
		 */
		public <X extends @Nullable Object> Arguments15Validator<A1, A2, A3, A4, A5, A6, A7, A8, A9, A10, A11, A12, A13, A14, A15, X> apply(
				Function15<? super R1, ? super R2, ? super R3, ? super R4, ? super R5, ? super R6, ? super R7, ? super R8, ? super R9, ? super R10, ? super R11, ? super R12, ? super R13, ? super R14, ? super R15, ? extends X> f) {
			return this.builder.apply(f);
		}

		/**
		 * Builds an {@link Arguments15Validator} from the added arguments and the given
		 * function that can fail, as
		 * {@link ReversibleArguments15ValidatorBuilder#flatApply} does.
		 * @param <X> type of the result
		 * @param f function that creates the result from the validated values or reports
		 * violations
		 * @return a new arguments validator
		 * @throws IllegalArgumentException if two arguments have the same name
		 */
		public <X extends @Nullable Object> Arguments15Validator<A1, A2, A3, A4, A5, A6, A7, A8, A9, A10, A11, A12, A13, A14, A15, X> flatApply(
				Function15<? super R1, ? super R2, ? super R3, ? super R4, ? super R5, ? super R6, ? super R7, ? super R8, ? super R9, ? super R10, ? super R11, ? super R12, ? super R13, ? super R14, ? super R15, ? extends Validated<? extends X>> f) {
			return this.builder.flatApply(f);
		}

		/**
		 * Builds a {@link ObjectInputValidator} that reads the added arguments from a
		 * {@code Map<String, Object>}, as
		 * {@link ReversibleArguments15ValidatorBuilder#fromMap} does. The rest is read
		 * from the keys that no other argument defines, so no key is unknown: the
		 * validator has no {@code rejectingUnknownProperties()}.
		 *
		 * <p>
		 * The returned validator also gives the validator of typed arguments of the same
		 * schema with
		 * {@link ObjectInputValidator.WithArgumentsAndRest#toArgumentsValidator()}, which
		 * is what {@link #apply} builds with the same function.
		 * @param <X> type of the result
		 * @param f function that creates the result from the validated values
		 * @return a new object input validator that gives the validator of typed
		 * arguments
		 * @throws IllegalStateException as
		 * {@link ReversibleArguments15ValidatorBuilder#fromMap} does, and if an embedded
		 * validator does not describe its properties, so that the rest cannot be told
		 * @throws IllegalArgumentException as
		 * {@link ReversibleArguments15ValidatorBuilder#fromMap} does
		 */
		public <X extends @Nullable Object> ObjectInputValidator.WithArgumentsAndRest<Arguments15Validator<A1, A2, A3, A4, A5, A6, A7, A8, A9, A10, A11, A12, A13, A14, A15, X>, X> fromMap(
				Function15<? super R1, ? super R2, ? super R3, ? super R4, ? super R5, ? super R6, ? super R7, ? super R8, ? super R9, ? super R10, ? super R11, ? super R12, ? super R13, ? super R14, ? super R15, ? extends X> f) {
			return ObjectInputValidator.WithArgumentsAndRest.of(
					ObjectInputValidator.of(List.of(this.builder.d1.part(1), this.builder.d2.part(2),
							this.builder.d3.part(3), this.builder.d4.part(4), this.builder.d5.part(5),
							this.builder.d6.part(6), this.builder.d7.part(7), this.builder.d8.part(8),
							this.builder.d9.part(9), this.builder.d10.part(10), this.builder.d11.part(11),
							this.builder.d12.part(12), this.builder.d13.part(13), this.builder.d14.part(14),
							this.builder.d15.part(15)),
							values -> f.apply((R1) values.get(0), (R2) values.get(1), (R3) values.get(2),
									(R4) values.get(3), (R5) values.get(4), (R6) values.get(5), (R7) values.get(6),
									(R8) values.get(7), (R9) values.get(8), (R10) values.get(9), (R11) values.get(10),
									(R12) values.get(11), (R13) values.get(12), (R14) values.get(13),
									(R15) values.get(14))),
					this.builder.apply(f),
					(validator, constraints) -> ArgumentsValidators.constrained(validator, constraints));
		}

		/**
		 * Builds a {@link ObjectInputValidator} that reads the added arguments like
		 * {@link #fromMap} and creates the result with the given function that can fail,
		 * as {@link ReversibleArguments15ValidatorBuilder#flatFromMap} does.
		 *
		 * <p>
		 * The returned validator also gives the validator of typed arguments of the same
		 * schema with
		 * {@link ObjectInputValidator.WithArgumentsAndRest#toArgumentsValidator()}, which
		 * is what {@link #flatApply} builds with the same function.
		 * @param <X> type of the result
		 * @param f function that creates the result from the validated values or reports
		 * violations
		 * @return a new object input validator that gives the validator of typed
		 * arguments
		 * @throws IllegalStateException as {@link #fromMap} does
		 * @throws IllegalArgumentException as {@link #fromMap} does
		 */
		public <X extends @Nullable Object> ObjectInputValidator.WithArgumentsAndRest<Arguments15Validator<A1, A2, A3, A4, A5, A6, A7, A8, A9, A10, A11, A12, A13, A14, A15, X>, X> flatFromMap(
				Function15<? super R1, ? super R2, ? super R3, ? super R4, ? super R5, ? super R6, ? super R7, ? super R8, ? super R9, ? super R10, ? super R11, ? super R12, ? super R13, ? super R14, ? super R15, ? extends Validated<? extends X>> f) {
			return ObjectInputValidator.WithArgumentsAndRest.of(ObjectInputValidator.flatOf(
					List.of(this.builder.d1.part(1), this.builder.d2.part(2), this.builder.d3.part(3),
							this.builder.d4.part(4), this.builder.d5.part(5), this.builder.d6
								.part(6),
							this.builder.d7.part(7), this.builder.d8.part(8), this.builder.d9.part(9),
							this.builder.d10.part(10), this.builder.d11.part(11), this.builder.d12.part(12),
							this.builder.d13.part(13), this.builder.d14.part(14), this.builder.d15.part(15)),
					values -> f.apply((R1) values.get(0), (R2) values.get(1), (R3) values.get(2), (R4) values.get(3),
							(R5) values.get(4), (R6) values.get(5), (R7) values.get(6), (R8) values.get(7),
							(R9) values.get(8), (R10) values.get(9), (R11) values.get(10), (R12) values.get(11),
							(R13) values.get(12), (R14) values.get(13), (R15) values.get(14))),
					this.builder.flatApply(f),
					(validator, constraints) -> ArgumentsValidators.constrained(validator, constraints));
		}

		/**
		 * Builds a validator that reads the added arguments from an object of the given
		 * reader, as {@link ReversibleArguments15ValidatorBuilder#from} does.
		 * @param <N> the type of the nodes
		 * @param <X> type of the result
		 * @param reader the reader of the nodes
		 * @param f function that creates the result from the validated values
		 * @return a new validator of a node
		 * @throws IllegalStateException as {@link #fromMap} does
		 * @throws UnsupportedOperationException if a nested validator does not know its
		 * input type
		 */
		public <N, X extends @Nullable Object> ValueValidator<N, X> from(InputReader<N> reader,
				Function15<? super R1, ? super R2, ? super R3, ? super R4, ? super R5, ? super R6, ? super R7, ? super R8, ? super R9, ? super R10, ? super R11, ? super R12, ? super R13, ? super R14, ? super R15, ? extends X> f) {
			return this.builder.from(reader, f);
		}

		/**
		 * Builds a {@link ObjectInputValidator.Reversible} that reads the added arguments
		 * and also writes the result back, as
		 * {@link ReversibleArguments15ValidatorBuilder#fromMapReversible} does. The rest
		 * is written into the same map as the other arguments.
		 *
		 * <p>
		 * The returned validator also gives the validator of typed arguments of the same
		 * schema with
		 * {@link ObjectInputValidator.Reversible.WithArgumentsAndRest#toArgumentsValidator()},
		 * which is what {@link #apply} builds with the same function.
		 * @param <X> type of the result
		 * @param f function that creates the result from the validated values
		 * @param accessor1 returns the validated value of the argument at position 1 from
		 * the result
		 * @param accessor2 returns the validated value of the argument at position 2 from
		 * the result
		 * @param accessor3 returns the validated value of the argument at position 3 from
		 * the result
		 * @param accessor4 returns the validated value of the argument at position 4 from
		 * the result
		 * @param accessor5 returns the validated value of the argument at position 5 from
		 * the result
		 * @param accessor6 returns the validated value of the argument at position 6 from
		 * the result
		 * @param accessor7 returns the validated value of the argument at position 7 from
		 * the result
		 * @param accessor8 returns the validated value of the argument at position 8 from
		 * the result
		 * @param accessor9 returns the validated value of the argument at position 9 from
		 * the result
		 * @param accessor10 returns the validated value of the argument at position 10
		 * from the result
		 * @param accessor11 returns the validated value of the argument at position 11
		 * from the result
		 * @param accessor12 returns the validated value of the argument at position 12
		 * from the result
		 * @param accessor13 returns the validated value of the argument at position 13
		 * from the result
		 * @param accessor14 returns the validated value of the argument at position 14
		 * from the result
		 * @param accessor15 returns the validated value of the argument at position 15
		 * from the result
		 * @return a new object input validator that also writes the result back and gives
		 * the validator of typed arguments
		 * @throws IllegalStateException as {@link #fromMap} does
		 * @throws IllegalArgumentException as {@link #fromMap} does
		 */
		public <X> ObjectInputValidator.Reversible.WithArgumentsAndRest<Arguments15Validator<A1, A2, A3, A4, A5, A6, A7, A8, A9, A10, A11, A12, A13, A14, A15, X>, X> fromMapReversible(
				Function15<? super R1, ? super R2, ? super R3, ? super R4, ? super R5, ? super R6, ? super R7, ? super R8, ? super R9, ? super R10, ? super R11, ? super R12, ? super R13, ? super R14, ? super R15, ? extends X> f,
				Function<? super X, ? extends R1> accessor1, Function<? super X, ? extends R2> accessor2,
				Function<? super X, ? extends R3> accessor3, Function<? super X, ? extends R4> accessor4,
				Function<? super X, ? extends R5> accessor5, Function<? super X, ? extends R6> accessor6,
				Function<? super X, ? extends R7> accessor7, Function<? super X, ? extends R8> accessor8,
				Function<? super X, ? extends R9> accessor9, Function<? super X, ? extends R10> accessor10,
				Function<? super X, ? extends R11> accessor11, Function<? super X, ? extends R12> accessor12,
				Function<? super X, ? extends R13> accessor13, Function<? super X, ? extends R14> accessor14,
				Function<? super X, ? extends R15> accessor15) {
			return ObjectInputValidator.Reversible.WithArgumentsAndRest.of(
					ObjectInputValidator.ofReversible(List.of(this.builder.d1.part(1, accessor1),
							this.builder.d2.part(2, accessor2), this.builder.d3.part(3, accessor3),
							this.builder.d4.part(4, accessor4), this.builder.d5.part(5, accessor5),
							this.builder.d6.part(6, accessor6), this.builder.d7.part(7, accessor7),
							this.builder.d8.part(8, accessor8), this.builder.d9.part(9, accessor9),
							this.builder.d10.part(10, accessor10), this.builder.d11.part(11, accessor11),
							this.builder.d12.part(12, accessor12), this.builder.d13.part(13, accessor13),
							this.builder.d14.part(14, accessor14), this.builder.d15.part(15, accessor15)),
							values -> f.apply((R1) values.get(0), (R2) values.get(1), (R3) values.get(2),
									(R4) values.get(3), (R5) values.get(4), (R6) values.get(5), (R7) values.get(6),
									(R8) values.get(7), (R9) values.get(8), (R10) values.get(9), (R11) values.get(10),
									(R12) values.get(11), (R13) values.get(12), (R14) values.get(13),
									(R15) values.get(14))),
					this.builder.apply(f),
					(validator, constraints) -> ArgumentsValidators.constrained(validator, constraints));
		}

		/**
		 * Builds a {@link ObjectInputValidator.Reversible} like
		 * {@link #fromMapReversible} that creates the result with the given function that
		 * can fail, as
		 * {@link ReversibleArguments15ValidatorBuilder#flatFromMapReversible} does.
		 *
		 * <p>
		 * The returned validator also gives the validator of typed arguments of the same
		 * schema with
		 * {@link ObjectInputValidator.Reversible.WithArgumentsAndRest#toArgumentsValidator()},
		 * which is what {@link #flatApply} builds with the same function.
		 * @param <X> type of the result
		 * @param f function that creates the result from the validated values or reports
		 * violations
		 * @param accessor1 returns the validated value of the argument at position 1 from
		 * the result
		 * @param accessor2 returns the validated value of the argument at position 2 from
		 * the result
		 * @param accessor3 returns the validated value of the argument at position 3 from
		 * the result
		 * @param accessor4 returns the validated value of the argument at position 4 from
		 * the result
		 * @param accessor5 returns the validated value of the argument at position 5 from
		 * the result
		 * @param accessor6 returns the validated value of the argument at position 6 from
		 * the result
		 * @param accessor7 returns the validated value of the argument at position 7 from
		 * the result
		 * @param accessor8 returns the validated value of the argument at position 8 from
		 * the result
		 * @param accessor9 returns the validated value of the argument at position 9 from
		 * the result
		 * @param accessor10 returns the validated value of the argument at position 10
		 * from the result
		 * @param accessor11 returns the validated value of the argument at position 11
		 * from the result
		 * @param accessor12 returns the validated value of the argument at position 12
		 * from the result
		 * @param accessor13 returns the validated value of the argument at position 13
		 * from the result
		 * @param accessor14 returns the validated value of the argument at position 14
		 * from the result
		 * @param accessor15 returns the validated value of the argument at position 15
		 * from the result
		 * @return a new object input validator that also writes the result back and gives
		 * the validator of typed arguments
		 * @throws IllegalStateException as {@link #fromMap} does
		 * @throws IllegalArgumentException as {@link #fromMap} does
		 */
		public <X> ObjectInputValidator.Reversible.WithArgumentsAndRest<Arguments15Validator<A1, A2, A3, A4, A5, A6, A7, A8, A9, A10, A11, A12, A13, A14, A15, X>, X> flatFromMapReversible(
				Function15<? super R1, ? super R2, ? super R3, ? super R4, ? super R5, ? super R6, ? super R7, ? super R8, ? super R9, ? super R10, ? super R11, ? super R12, ? super R13, ? super R14, ? super R15, ? extends Validated<? extends X>> f,
				Function<? super X, ? extends R1> accessor1, Function<? super X, ? extends R2> accessor2,
				Function<? super X, ? extends R3> accessor3, Function<? super X, ? extends R4> accessor4,
				Function<? super X, ? extends R5> accessor5, Function<? super X, ? extends R6> accessor6,
				Function<? super X, ? extends R7> accessor7, Function<? super X, ? extends R8> accessor8,
				Function<? super X, ? extends R9> accessor9, Function<? super X, ? extends R10> accessor10,
				Function<? super X, ? extends R11> accessor11, Function<? super X, ? extends R12> accessor12,
				Function<? super X, ? extends R13> accessor13, Function<? super X, ? extends R14> accessor14,
				Function<? super X, ? extends R15> accessor15) {
			return ObjectInputValidator.Reversible.WithArgumentsAndRest.of(
					ObjectInputValidator.flatOfReversible(List.of(this.builder.d1.part(1, accessor1),
							this.builder.d2.part(2, accessor2), this.builder.d3.part(3, accessor3),
							this.builder.d4.part(4, accessor4), this.builder.d5.part(5, accessor5),
							this.builder.d6.part(6, accessor6), this.builder.d7.part(7, accessor7),
							this.builder.d8.part(8, accessor8), this.builder.d9.part(9, accessor9),
							this.builder.d10.part(10, accessor10), this.builder.d11.part(11, accessor11),
							this.builder.d12.part(12, accessor12), this.builder.d13.part(13, accessor13),
							this.builder.d14.part(14, accessor14), this.builder.d15.part(15, accessor15)),
							values -> f.apply((R1) values.get(0), (R2) values.get(1), (R3) values.get(2),
									(R4) values.get(3), (R5) values.get(4), (R6) values.get(5), (R7) values.get(6),
									(R8) values.get(7), (R9) values.get(8), (R10) values.get(9), (R11) values.get(10),
									(R12) values.get(11), (R13) values.get(12), (R14) values.get(13),
									(R15) values.get(14))),
					this.builder.flatApply(f),
					(validator, constraints) -> ArgumentsValidators.constrained(validator, constraints));
		}

	}

	/**
	 * The builder after {@code _rest}, which is never {@code null}: the rest can be
	 * replaced with {@code recover} when a value is invalid.
	 *
	 * @param <A1> type of the first argument
	 * @param <A2> type of argument at position 2
	 * @param <A3> type of argument at position 3
	 * @param <A4> type of argument at position 4
	 * @param <A5> type of argument at position 5
	 * @param <A6> type of argument at position 6
	 * @param <A7> type of argument at position 7
	 * @param <A8> type of argument at position 8
	 * @param <A9> type of argument at position 9
	 * @param <A10> type of argument at position 10
	 * @param <A11> type of argument at position 11
	 * @param <A12> type of argument at position 12
	 * @param <A13> type of argument at position 13
	 * @param <A14> type of argument at position 14
	 * @param <A15> type of argument at position 15
	 * @param <R1> type of the validated value of the first argument
	 * @param <R2> type of the validated value of argument at position 2
	 * @param <R3> type of the validated value of argument at position 3
	 * @param <R4> type of the validated value of argument at position 4
	 * @param <R5> type of the validated value of argument at position 5
	 * @param <R6> type of the validated value of argument at position 6
	 * @param <R7> type of the validated value of argument at position 7
	 * @param <R8> type of the validated value of argument at position 8
	 * @param <R9> type of the validated value of argument at position 9
	 * @param <R10> type of the validated value of argument at position 10
	 * @param <R11> type of the validated value of argument at position 11
	 * @param <R12> type of the validated value of argument at position 12
	 * @param <R13> type of the validated value of argument at position 13
	 * @param <R14> type of the validated value of argument at position 14
	 * @param <R15> type of the validated value of argument at position 15
	 * @since 0.18.0
	 */
	public static final class Rest<A1, A2, A3, A4, A5, A6, A7, A8, A9, A10, A11, A12, A13, A14, A15, R1 extends @Nullable Object, R2 extends @Nullable Object, R3 extends @Nullable Object, R4 extends @Nullable Object, R5 extends @Nullable Object, R6 extends @Nullable Object, R7 extends @Nullable Object, R8 extends @Nullable Object, R9 extends @Nullable Object, R10 extends @Nullable Object, R11 extends @Nullable Object, R12 extends @Nullable Object, R13 extends @Nullable Object, R14 extends @Nullable Object, R15 extends @Nullable Object>
			extends
			Complete<A1, A2, A3, A4, A5, A6, A7, A8, A9, A10, A11, A12, A13, A14, A15, R1, R2, R3, R4, R5, R6, R7, R8, R9, R10, R11, R12, R13, R14, R15> {

		Rest(ReversibleArguments15ValidatorBuilder<A1, A2, A3, A4, A5, A6, A7, A8, A9, A10, A11, A12, A13, A14, A15, R1, R2, R3, R4, R5, R6, R7, R8, R9, R10, R11, R12, R13, R14, R15> builder) {
			super(builder);
		}

		/**
		 * Produces the given value when a value of the rest is invalid, so that the rest
		 * never fails. With {@code apply}, a {@code null} rest produces it too.
		 * @param fallback the value produced instead of a failure
		 * @return a builder that creates the validator
		 * @throws NullPointerException if {@code fallback} is {@code null}
		 * @see ValueValidator#recover(Object)
		 */
		public Complete<A1, A2, A3, A4, A5, A6, A7, A8, A9, A10, A11, A12, A13, A14, A15, R1, R2, R3, R4, R5, R6, R7, R8, R9, R10, R11, R12, R13, R14, R15> recover(
				R15 fallback) {
			return new Complete<>(new ReversibleArguments15ValidatorBuilder<>(this.builder.d1, this.builder.d2,
					this.builder.d3, this.builder.d4, this.builder.d5, this.builder.d6, this.builder.d7,
					this.builder.d8, this.builder.d9, this.builder.d10, this.builder.d11, this.builder.d12,
					this.builder.d13, this.builder.d14, this.builder.d15.recovering(fallback)));
		}

		/**
		 * Produces the result of the given function when a value of the rest is invalid,
		 * so that the rest never fails. The function is given the violations, and must
		 * not return {@code null}.
		 * @param fallback the function that produces a value from the violations
		 * @return a builder that creates the validator
		 * @see ValueValidator#recoverWith(Function)
		 */
		public Complete<A1, A2, A3, A4, A5, A6, A7, A8, A9, A10, A11, A12, A13, A14, A15, R1, R2, R3, R4, R5, R6, R7, R8, R9, R10, R11, R12, R13, R14, R15> recoverWith(
				Function<? super ConstraintViolations, ? extends R15> fallback) {
			return new Complete<>(new ReversibleArguments15ValidatorBuilder<>(this.builder.d1, this.builder.d2,
					this.builder.d3, this.builder.d4, this.builder.d5, this.builder.d6, this.builder.d7,
					this.builder.d8, this.builder.d9, this.builder.d10, this.builder.d11, this.builder.d12,
					this.builder.d13, this.builder.d14, this.builder.d15.recoveringWith(fallback)));
		}

	}

}
