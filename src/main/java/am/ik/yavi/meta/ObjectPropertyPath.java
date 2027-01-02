/*
 * SPDX-FileCopyrightText: 2018-2026 Toshiaki Maki <makingx@gmail.com>
 * SPDX-License-Identifier: Apache-2.0
 */
package am.ik.yavi.meta;

/**
 * A composed property path to a property of an arbitrary type {@code E}.
 *
 * <p>
 * A path is built with the {@code andThen} methods of {@link ObjectConstraintMeta}, for
 * example {@code _AddressMeta.COUNTRY.andThen(_Address_PostCodeMeta.VALUE)} when the
 * composed property has no dedicated meta interface. As an {@link ObjectConstraintMeta},
 * the path can be composed further and is accepted by the {@code nest} methods of
 * {@link am.ik.yavi.builder.ValidatorBuilder} to select a nested property.
 *
 * @param <T> the type of the root from which the property value is extracted
 * @param <E> the type of the property value
 * @since 0.19.0
 */
public interface ObjectPropertyPath<T, E> extends PropertyPath<T, E>, ObjectConstraintMeta<T, E> {

}
