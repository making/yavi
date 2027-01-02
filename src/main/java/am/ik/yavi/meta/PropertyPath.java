/*
 * SPDX-FileCopyrightText: 2018-2026 Toshiaki Maki <makingx@gmail.com>
 * SPDX-License-Identifier: Apache-2.0
 */
package am.ik.yavi.meta;

import java.util.List;

/**
 * A composed, read-only property path from a root object to a property.
 *
 * <p>
 * A path is built from {@link ConstraintMeta} constants with the {@code andThen} methods
 * of {@link ObjectConstraintMeta}. For example: <pre>{@code
 * StringPropertyPath<Address> countryName = _AddressMeta.COUNTRY.andThen(_Address_CountryMeta.NAME);
 * }</pre>
 *
 * <p>
 * The {@link #names()} of a path are the property names from the root object to the
 * property, in order. The {@link #name()} joins them with {@code .}; the flat name is for
 * display and for consumers without a message key separator, while the structured path of
 * a violation is derived from {@link #names()}. The returned path is immutable, and
 * composing a path further returns a new path.
 *
 * @param <T> the type of the root from which the property value is extracted
 * @param <V> the type of the property value
 * @since 0.19.0
 * @see ObjectConstraintMeta
 */
public interface PropertyPath<T, V> extends ConstraintMeta<T, V> {

	/**
	 * Returns the property names from the root object to the property, in order.
	 *
	 * <p>
	 * An implementation must return the full list of names; it must not fall back to
	 * {@link ConstraintMeta#names()}, which returns only the flat {@link #name()}.
	 * @return the unmodifiable property names in order
	 * @since 0.19.0
	 */
	@Override
	List<String> names();

	/**
	 * Returns the flat name of this path: the property names joined with {@code .}.
	 *
	 * <p>
	 * The flat name is for display and for consumers without a message key separator,
	 * such as a mapper of an error response. The structured path of a violation is
	 * derived from {@link #names()} and does not depend on the separator.
	 * @return the property names joined with {@code .}
	 * @since 0.19.0
	 */
	@Override
	default String name() {
		return String.join(".", this.names());
	}

}
