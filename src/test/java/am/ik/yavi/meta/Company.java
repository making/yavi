/*
 * SPDX-FileCopyrightText: 2018-2026 Toshiaki Maki <makingx@gmail.com>
 * SPDX-License-Identifier: Apache-2.0
 */
package am.ik.yavi.meta;

public class Company {

	private final Address address;

	public Company(Address address) {
		this.address = address;
	}

	public Address address() {
		return this.address;
	}

}
