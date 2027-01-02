/*
 * SPDX-FileCopyrightText: 2018-2026 Toshiaki Maki <makingx@gmail.com>
 * SPDX-License-Identifier: Apache-2.0
 */
package am.ik.yavi.meta;

import java.time.ZonedDateTime;

/**
 * A composed property path to a property that holds a {@code ZonedDateTime} value.
 *
 * <p>
 * A path is built with the {@code andThen} methods of {@link ObjectConstraintMeta}, for
 * example {@code _AddressMeta.COUNTRY.andThen(_Address_CountryMeta.NAME)}. It is accepted
 * wherever a {@link ZonedDateTimeConstraintMeta} is accepted, such as the
 * {@code constraint(...)} methods of {@link am.ik.yavi.builder.ValidatorBuilder}.
 *
 * @param <T> the type of the root from which the property value is extracted
 * @since 0.19.0
 */
public interface ZonedDateTimePropertyPath<T> extends PropertyPath<T, ZonedDateTime>, ZonedDateTimeConstraintMeta<T> {

}
