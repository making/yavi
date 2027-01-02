/*
 * SPDX-FileCopyrightText: 2018-2026 Toshiaki Maki <makingx@gmail.com>
 * SPDX-License-Identifier: Apache-2.0
 */
package am.ik.yavi.meta;

import java.time.LocalDateTime;

/**
 * A composed property path to a property that holds a {@code LocalDateTime} value.
 *
 * <p>
 * A path is built with the {@code andThen} methods of {@link ObjectConstraintMeta}, for
 * example {@code _AddressMeta.COUNTRY.andThen(_Address_CountryMeta.NAME)}. It is accepted
 * wherever a {@link LocalDateTimeConstraintMeta} is accepted, such as the
 * {@code constraint(...)} methods of {@link am.ik.yavi.builder.ValidatorBuilder}.
 *
 * @param <T> the type of the root from which the property value is extracted
 * @since 0.19.0
 */
public interface LocalDateTimePropertyPath<T> extends PropertyPath<T, LocalDateTime>, LocalDateTimeConstraintMeta<T> {

}
