/*
 * SPDX-FileCopyrightText: 2018-2026 Toshiaki Maki <makingx@gmail.com>
 * SPDX-License-Identifier: Apache-2.0
 */
package am.ik.yavi.meta;

import java.time.OffsetDateTime;

/**
 * A composed property path to a property that holds an {@code OffsetDateTime} value.
 *
 * <p>
 * A path is built with the {@code andThen} methods of {@link ObjectConstraintMeta}, for
 * example {@code _AddressMeta.COUNTRY.andThen(_Address_CountryMeta.NAME)}. It is accepted
 * wherever a {@link OffsetDateTimeConstraintMeta} is accepted, such as the
 * {@code constraint(...)} methods of {@link am.ik.yavi.builder.ValidatorBuilder}.
 *
 * @param <T> the type of the root from which the property value is extracted
 * @since 0.19.0
 */
public interface OffsetDateTimePropertyPath<T>
		extends PropertyPath<T, OffsetDateTime>, OffsetDateTimeConstraintMeta<T> {

}
