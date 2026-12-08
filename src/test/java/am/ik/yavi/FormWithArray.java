/*
 * SPDX-FileCopyrightText: 2018-2026 Toshiaki Maki <makingx@gmail.com>
 * SPDX-License-Identifier: Apache-2.0
 */
package am.ik.yavi;

import org.jspecify.annotations.Nullable;

public class FormWithArray {

	private final @Nullable Address @Nullable [] addresses;

	public FormWithArray(@Nullable Address @Nullable [] addresses) {
		this.addresses = addresses;
	}

	public @Nullable Address @Nullable [] getAddresses() {
		return addresses;
	}

}
