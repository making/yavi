/*
 * SPDX-FileCopyrightText: 2018-2026 Toshiaki Maki <makingx@gmail.com>
 * SPDX-License-Identifier: Apache-2.0
 */

/**
 * Yet Another Validation (lambda based type safe validation).
 *
 * <p>
 * The only required module besides {@code java.base} is {@code org.jspecify}, whose jar
 * contains the nullness annotations of the API and no code. The other dependencies are
 * optional and only read when they are present in the module graph: {@code java.sql} for
 * the conversion of JDBC values, {@code java.compiler} for the annotation processor and
 * the Kotlin modules for the Kotlin extensions.
 */
module am.ik.yavi {

	requires static java.compiler;
	requires static java.sql;
	requires transitive org.jspecify;
	requires static kotlin.stdlib;
	requires static kotlin.reflect;

	exports am.ik.yavi.arguments;
	exports am.ik.yavi.builder;
	exports am.ik.yavi.constraint;
	exports am.ik.yavi.constraint.array;
	exports am.ik.yavi.constraint.base;
	exports am.ik.yavi.constraint.charsequence;
	exports am.ik.yavi.constraint.charsequence.codepoints;
	exports am.ik.yavi.constraint.charsequence.variant;
	exports am.ik.yavi.constraint.inetaddress;
	exports am.ik.yavi.constraint.password;
	exports am.ik.yavi.core;
	exports am.ik.yavi.factory;
	exports am.ik.yavi.fn;
	exports am.ik.yavi.input;
	exports am.ik.yavi.jsonschema;
	exports am.ik.yavi.message;
	exports am.ik.yavi.meta;
	exports am.ik.yavi.validator;

	provides javax.annotation.processing.Processor with am.ik.yavi.processor.ConstraintMetaProcessor;

}
