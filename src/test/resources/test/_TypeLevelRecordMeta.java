/*
 * SPDX-FileCopyrightText: 2018-2026 Toshiaki Maki <makingx@gmail.com>
 * SPDX-License-Identifier: Apache-2.0
 */
package test;

public class _TypeLevelRecordMeta {

	public static final am.ik.yavi.meta.StringConstraintMeta<test.TypeLevelRecord> NAME = new am.ik.yavi.meta.StringConstraintMeta<test.TypeLevelRecord>() {

		@Override
		public String name() {
			return "name";
		}

		@Override
		public java.util.function.Function<test.TypeLevelRecord, java.lang.@org.jspecify.annotations.Nullable String> toValue() {
			return test.TypeLevelRecord::name;
		}
	};

	public static final am.ik.yavi.meta.IntegerConstraintMeta<test.TypeLevelRecord> AGE = new am.ik.yavi.meta.IntegerConstraintMeta<test.TypeLevelRecord>() {

		@Override
		public String name() {
			return "age";
		}

		@Override
		public java.util.function.Function<test.TypeLevelRecord, java.lang.@org.jspecify.annotations.Nullable Integer> toValue() {
			return test.TypeLevelRecord::age;
		}
	};
}
