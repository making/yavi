/*
 * SPDX-FileCopyrightText: 2018-2026 Toshiaki Maki <makingx@gmail.com>
 * SPDX-License-Identifier: Apache-2.0
 */
package am.ik.yavi.fn;

import java.util.function.Function;

import org.jspecify.annotations.Nullable;

/**
 * A bidirectional conversion between two types: {@link #to(Object)} converts a value of
 * type {@code A} to a value of type {@code B} and {@link #from(Object)} converts it back.
 * It is an isomorphism in the sense of optics, a pair of functions that are inverse to
 * each other.
 *
 * <p>
 * An implementation must obey the round-trip laws: for every {@code a} of type {@code A},
 * {@code from(to(a))} is equal to {@code a}, and for every {@code b} of type {@code B},
 * {@code to(from(b))} is equal to {@code b}.
 *
 * <p>
 * Nullness follows the type arguments: a function receives and returns {@code null} only
 * if its type argument is nullable. A {@code null} is passed to the function as it is,
 * without a check, as the function passed to
 * {@link am.ik.yavi.core.ValueValidator#compose(java.util.function.Function)} receives
 * its input.
 *
 * @param <A> the type of the value converted from
 * @param <B> the type of the value converted to
 * @since 0.19.0
 */
public interface Iso<A extends @Nullable Object, B extends @Nullable Object> {

	/**
	 * Converts a value of type {@code A} to a value of type {@code B}.
	 * @param a the value to convert
	 * @return the converted value
	 * @since 0.19.0
	 */
	B to(A a);

	/**
	 * Converts a value of type {@code B} back to a value of type {@code A}.
	 * @param b the value to convert back
	 * @return the converted value
	 * @since 0.19.0
	 */
	A from(B b);

	/**
	 * Returns an iso that converts with the given functions. The functions must obey the
	 * round-trip laws: {@code from(to(a))} is {@code a} and {@code to(from(b))} is
	 * {@code b}.
	 * @param to the function that converts from {@code A} to {@code B}
	 * @param from the function that converts from {@code B} to {@code A}
	 * @param <A> the type of the value converted from
	 * @param <B> the type of the value converted to
	 * @return an iso of the given functions
	 * @since 0.19.0
	 */
	static <A extends @Nullable Object, B extends @Nullable Object> Iso<A, B> of(Function<? super A, ? extends B> to,
			Function<? super B, ? extends A> from) {
		return new Iso<A, B>() {
			@Override
			public B to(A a) {
				return to.apply(a);
			}

			@Override
			public A from(B b) {
				return from.apply(b);
			}
		};
	}

	/**
	 * Returns an iso that applies this conversion and then the given one: {@code to}
	 * converts from {@code A} to {@code B} and then to {@code C}, and {@code from}
	 * converts from {@code C} to {@code B} and then to {@code A}.
	 *
	 * <p>
	 * The round-trip laws hold if both isos obey them. A {@code null} that this
	 * conversion produces is given to the next conversion, which receives it if {@code B}
	 * is nullable.
	 * @param next the conversion to apply after this one
	 * @param <C> the type converted to by the returned iso
	 * @return the composed iso
	 * @since 0.19.0
	 */
	default <C extends @Nullable Object> Iso<A, C> andThen(Iso<B, C> next) {
		return Iso.of(a -> next.to(this.to(a)), c -> this.from(next.from(c)));
	}

	/**
	 * Returns the iso that converts in the other direction: its {@link #to(Object)} is
	 * this {@link #from(Object)} and its {@link #from(Object)} is this
	 * {@link #to(Object)}. A reversed iso obeys the round-trip laws if this one does.
	 * @return the reversed iso
	 * @since 0.19.0
	 */
	default Iso<B, A> reverse() {
		return Iso.of(this::from, this::to);
	}

}
