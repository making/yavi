/*
 * SPDX-FileCopyrightText: 2018-2026 Toshiaki Maki <makingx@gmail.com>
 * SPDX-License-Identifier: Apache-2.0
 */
package test;

public class _TypeLevelBeanMeta {

	public static final am.ik.yavi.meta.StringConstraintMeta<test.TypeLevelBean> NAME = new am.ik.yavi.meta.StringConstraintMeta<test.TypeLevelBean>() {

		@Override
		public String name() {
			return "name";
		}

		@Override
		public java.util.function.Function<test.TypeLevelBean, java.lang.@org.jspecify.annotations.Nullable String> toValue() {
			return test.TypeLevelBean::getName;
		}
	};

	public static final am.ik.yavi.meta.BooleanConstraintMeta<test.TypeLevelBean> ACTIVE = new am.ik.yavi.meta.BooleanConstraintMeta<test.TypeLevelBean>() {

		@Override
		public String name() {
			return "active";
		}

		@Override
		public java.util.function.Function<test.TypeLevelBean, java.lang.@org.jspecify.annotations.Nullable Boolean> toValue() {
			return test.TypeLevelBean::isActive;
		}
	};

	public static final am.ik.yavi.meta.IntegerConstraintMeta<test.TypeLevelBean> AGE = new am.ik.yavi.meta.IntegerConstraintMeta<test.TypeLevelBean>() {

		@Override
		public String name() {
			return "age";
		}

		@Override
		public java.util.function.Function<test.TypeLevelBean, java.lang.@org.jspecify.annotations.Nullable Integer> toValue() {
			return test.TypeLevelBean::age;
		}
	};

	public static final am.ik.yavi.meta.IntegerConstraintMeta<test.TypeLevelBean> GAS = new am.ik.yavi.meta.IntegerConstraintMeta<test.TypeLevelBean>() {

		@Override
		public String name() {
			return "gas";
		}

		@Override
		public java.util.function.Function<test.TypeLevelBean, java.lang.@org.jspecify.annotations.Nullable Integer> toValue() {
			return test.TypeLevelBean::gas;
		}
	};
}
