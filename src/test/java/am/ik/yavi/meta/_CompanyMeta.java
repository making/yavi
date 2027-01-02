/*
 * SPDX-FileCopyrightText: 2018-2026 Toshiaki Maki <makingx@gmail.com>
 * SPDX-License-Identifier: Apache-2.0
 */
package am.ik.yavi.meta;

import java.util.function.Function;

import org.jspecify.annotations.Nullable;

public class _CompanyMeta {

	public static final ObjectConstraintMeta<Company, Address> ADDRESS = new ObjectConstraintMeta<Company, Address>() {

		@Override
		public String name() {
			return "address";
		}

		@Override
		public Function<Company, @Nullable Address> toValue() {
			return Company::address;
		}
	};

}
