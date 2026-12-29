/*
 * SPDX-FileCopyrightText: 2018-2026 Toshiaki Maki <makingx@gmail.com>
 * SPDX-License-Identifier: Apache-2.0
 */
package test;

import am.ik.yavi.meta.ConstraintTarget;
import am.ik.yavi.meta.ConstraintTargets;

@ConstraintTargets
public class TypeLevelBean {

	private final String name;

	private final boolean active;

	private final int gas;

	private final Integer age;

	public TypeLevelBean(String name, boolean active, int gas, Integer age) {
		this.name = name;
		this.active = active;
		this.gas = gas;
		this.age = age;
	}

	public String getName() {
		return this.name;
	}

	public boolean isActive() {
		return this.active;
	}

	public Integer getAge() {
		return this.age;
	}

	public int gas() {
		return this.gas;
	}

	@ConstraintTarget(getter = false)
	public Integer age() {
		return this.age;
	}
}

@ConstraintTargets
record TypeLevelRecord(String name, int age) {
}
