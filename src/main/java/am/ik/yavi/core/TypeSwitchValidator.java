/*
 * SPDX-FileCopyrightText: 2018-2026 Toshiaki Maki <makingx@gmail.com>
 * SPDX-License-Identifier: Apache-2.0
 */
package am.ik.yavi.core;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

import org.jspecify.annotations.Nullable;

/**
 * A {@link ValueValidator} that validates a typed value with the case of its runtime
 * type, a prism in the sense of optics: cases are selected by the shape of the value
 * rather than by a key. This is the way to validate a value whose type is one of several
 * subtypes, such as an implementation of a Java {@code sealed interface}:
 *
 * <pre>{@code
 * sealed interface Payment permits Card, Transfer {}
 * record Card(String number) implements Payment {}
 * record Transfer(String accountNumber) implements Payment {}
 *
 * ValueValidator<Payment, Payment> validator = ValueValidator.<Payment>switchOn()
 *     .caseOf(Card.class, cardValidator)
 *     .caseOf(Transfer.class, transferValidator);
 * }</pre>
 *
 * <p>
 * The cases are tried in the order they were added, and the first case whose type the
 * input is an instance of is applied; later matching cases are not tried. The validated
 * value is returned unchanged when the case succeeds, and the violations of the selected
 * case are reported as they are, with their names, paths and alternatives. A {@code null}
 * input is rejected with {@code object.notNull}, and an input that is not an instance of
 * any case with {@code object.oneOf}, whose last message argument is the list of the
 * simple names of the case types in the order they were added.
 *
 * <p>
 * A switch is immutable: {@link #caseOf(Class, ValueValidator)} and
 * {@link #caseOf(Class, Validator)} return a new switch with the case appended, so cases
 * can be built once and shared. All other combinators of {@link ValueValidator}, such as
 * {@link #named(String)}, {@link #prefixed(String)},
 * {@link #formattingWith(am.ik.yavi.message.MessageFormatter)},
 * {@link #describedAs(ValueDescription)},
 * {@link #preprocess(java.util.function.Function)},
 * {@link #constraintOnTarget(java.util.function.Predicate, String, ViolationMessage)},
 * {@link #map(java.util.function.Function)}, {@link #andThen(ValueValidator)},
 * {@link #optional()}, {@link #nullable()} and the {@code lift*} methods, keep working
 * through their default methods. A switch is not reversible.
 *
 * <p>
 * The {@linkplain #description() description} is the typed input that must be one of the
 * cases: {@link ValueDescription.NotNull} of a {@link ValueDescription.AnyOf} of the
 * descriptions of the case validators in the order they were added. The input is a typed
 * value, so {@link #readingWith(InputReader)} and {@link #untyped()} are not supported
 * and throw {@link UnsupportedOperationException}, as the default methods of
 * {@link ValueValidator} state. An untyped input, such as a map whose discriminator
 * selects the alternative, is validated with
 * {@link am.ik.yavi.input.DiscriminatedUnionValidator}.
 *
 * @param <T> the type of the object to be validated
 * @since 0.19.0
 * @see ValueValidator#switchOn()
 * @see am.ik.yavi.input.DiscriminatedUnionValidator
 */
public final class TypeSwitchValidator<T> implements ValueValidator<T, T> {

	private final List<Case<T, ?>> cases;

	TypeSwitchValidator() {
		this(List.of());
	}

	private TypeSwitchValidator(List<Case<T, ?>> cases) {
		this.cases = cases;
	}

	/**
	 * Returns a new switch with the given case appended. The cases are tried in the order
	 * they were added, so the first case whose type the input is an instance of applies.
	 * @param type the type of the values that the validator of the case validates
	 * @param validator the validator applied to an input that is an instance of
	 * {@code type}
	 * @param <A> the type of the values of the case
	 * @return a new switch with the case
	 * @throws NullPointerException if {@code type} or {@code validator} is {@code null}
	 * @since 0.19.0
	 */
	public <A extends T> TypeSwitchValidator<T> caseOf(Class<A> type,
			ValueValidator<? super A, ? extends T> validator) {
		Objects.requireNonNull(type, "'type' must not be null.");
		Objects.requireNonNull(validator, "'validator' must not be null.");
		final List<Case<T, ?>> cases = new ArrayList<>(this.cases.size() + 1);
		cases.addAll(this.cases);
		cases.add(new Case<>(type, validator));
		return new TypeSwitchValidator<>(List.copyOf(cases));
	}

	/**
	 * Returns a new switch with the given case appended, as
	 * {@link #caseOf(Class, ValueValidator)} does. This is the convenience for a
	 * validator built with {@link am.ik.yavi.builder.ValidatorBuilder}: it delegates to
	 * {@link Validator#applicative()}.
	 * @param type the type of the values that the validator of the case validates
	 * @param validator the validator applied to an input that is an instance of
	 * {@code type}
	 * @param <A> the type of the values of the case
	 * @return a new switch with the case
	 * @throws NullPointerException if {@code type} or {@code validator} is {@code null}
	 * @since 0.19.0
	 */
	public <A extends T> TypeSwitchValidator<T> caseOf(Class<A> type, Validator<A> validator) {
		Objects.requireNonNull(validator, "'validator' must not be null.");
		return this.caseOf(type, validator.applicative());
	}

	/**
	 * Validates a non-{@code null} input with the validator of the first case whose type
	 * the input is an instance of, and returns its validated value or its violations.
	 * <p>
	 * A {@code null} input fails with {@code object.notNull}, and an input that matches
	 * no case fails with {@code object.oneOf}, whose last message argument is the list of
	 * the simple names of the case types in the order they were added. Both violations
	 * have an empty name and the given locale.
	 * @param input the input to validate, possibly {@code null}
	 * @param locale the locale targeted for the violation messages
	 * @param constraintContext constraint context passed to the selected case
	 * @return the validated value or the constraint violations
	 * @since 0.19.0
	 */
	@Override
	public Validated<T> validate(@Nullable T input, Locale locale, ConstraintContext constraintContext) {
		if (input == null) {
			return Validated.<T>failureWith(ViolationMessage.Default.OBJECT_NOT_NULL, null, locale);
		}
		for (Case<T, ?> typeCase : this.cases) {
			if (typeCase.type().isInstance(input)) {
				return typeCase.validate(input, locale, constraintContext);
			}
		}
		final List<String> names = this.cases.stream().map(typeCase -> typeCase.type().getSimpleName()).toList();
		return Validated.<T>failureWith(ViolationMessage.Default.OBJECT_ONE_OF, input, locale, names);
	}

	/**
	 * Returns the description of the typed input: a value that must not be {@code null}
	 * and must satisfy one of the descriptions of the case validators, in the order they
	 * were added.
	 * @return the description of the input
	 * @since 0.19.0
	 */
	@Override
	public ValueDescription description() {
		final List<ValueDescription> descriptions = this.cases.stream()
			.map(typeCase -> typeCase.validator().description())
			.toList();
		return new ValueDescription.NotNull(new ValueDescription.AnyOf(descriptions));
	}

	private record Case<T, A extends T> (Class<A> type, ValueValidator<? super A, ? extends T> validator) {

		private Validated<T> validate(T input, Locale locale, ConstraintContext constraintContext) {
			return Validated.of(this.validator.validate(this.type.cast(input), locale, constraintContext));
		}

	}

}
