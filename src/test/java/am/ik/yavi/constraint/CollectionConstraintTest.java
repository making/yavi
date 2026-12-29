/*
 * SPDX-FileCopyrightText: 2018-2026 Toshiaki Maki <makingx@gmail.com>
 * SPDX-License-Identifier: Apache-2.0
 */
package am.ik.yavi.constraint;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import java.util.function.Function;
import java.util.function.Predicate;

import am.ik.yavi.core.ConstraintPredicate;
import am.ik.yavi.core.ViolationMessage;
import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class CollectionConstraintTest {

	@Test
	void contains() {
		Predicate<List<@Nullable String>> predicate = retrievePredicate(c -> c.contains("foo"));
		assertThat(predicate.test(Arrays.asList("foo", "bar"))).isTrue();
		assertThat(predicate.test(Arrays.asList("bar", "baz"))).isFalse();
	}

	@Test
	void fixedSize() {
		Predicate<List<@Nullable String>> predicate = retrievePredicate(c -> c.fixedSize(2));
		assertThat(predicate.test(Collections.singletonList("foo"))).isFalse();
		assertThat(predicate.test(Arrays.asList("foo", "bar"))).isTrue();
		assertThat(predicate.test(Arrays.asList("foo", "bar", "baz"))).isFalse();
	}

	@Test
	void greaterThan() {
		Predicate<List<@Nullable String>> predicate = retrievePredicate(c -> c.greaterThan(2));
		assertThat(predicate.test(Arrays.asList("foo", "bar"))).isFalse();
		assertThat(predicate.test(Arrays.asList("foo", "bar", "baz"))).isTrue();
	}

	@Test
	void greaterThanOrEqual() {
		Predicate<List<@Nullable String>> predicate = retrievePredicate(c -> c.greaterThanOrEqual(2));
		assertThat(predicate.test(Collections.singletonList("foo"))).isFalse();
		assertThat(predicate.test(Arrays.asList("foo", "bar"))).isTrue();
		assertThat(predicate.test(Arrays.asList("foo", "bar", "baz"))).isTrue();
	}

	@Test
	void lessThan() {
		Predicate<List<@Nullable String>> predicate = retrievePredicate(c -> c.lessThan(2));
		assertThat(predicate.test(Collections.singletonList("foo"))).isTrue();
		assertThat(predicate.test(Arrays.asList("foo", "bar"))).isFalse();
	}

	@Test
	void lessThanOrEqual() {
		Predicate<List<@Nullable String>> predicate = retrievePredicate(c -> c.lessThanOrEqual(2));
		assertThat(predicate.test(Collections.singletonList("foo"))).isTrue();
		assertThat(predicate.test(Arrays.asList("foo", "bar"))).isTrue();
		assertThat(predicate.test(Arrays.asList("foo", "bar", "baz"))).isFalse();
	}

	@Test
	void notEmpty() {
		Predicate<List<@Nullable String>> predicate = retrievePredicate(c -> c.notEmpty());
		assertThat(predicate.test(Collections.singletonList("foo"))).isTrue();
		assertThat(predicate.test(Collections.emptyList())).isFalse();
	}

	@Test
	void unique() {
		Predicate<List<@Nullable String>> predicate = retrievePredicate(c -> c.unique());
		assertThat(predicate.test(Arrays.asList("a", "b", "c", "d"))).isTrue();
		assertThat(predicate.test(Arrays.asList("a", "b", "c", "b"))).isFalse();
		assertThat(predicate.test(Arrays.asList("a", null))).isTrue();
		assertThat(predicate.test(Arrays.asList("a", null, null))).isFalse();
		// by a key of the elements
		Predicate<List<@Nullable String>> byKey = retrievePredicate(c -> c.unique(String::length));
		assertThat(byKey.test(Arrays.asList("a", "bb", "ccc"))).isTrue();
		assertThat(byKey.test(Arrays.asList("a", "bb", "c"))).isFalse();
		assertThat(byKey.test(Arrays.asList("a", "bb", null))).isTrue();
		assertThat(byKey.test(Arrays.asList("a", null, null))).isFalse();
	}

	@Test
	void containsAll() {
		List<String> mustVisitCities = Arrays.asList("a", "b", "c");
		Predicate<List<@Nullable String>> predicate = retrievePredicate(c -> c.containsAll(mustVisitCities));

		List<String> visitingCities = Arrays.asList("a", "b", "c", "d");
		assertThat(predicate.test(visitingCities)).isTrue();

		visitingCities = Arrays.asList("a", "b", "c");
		assertThat(predicate.test(visitingCities)).isTrue();

		visitingCities = Arrays.asList("a", "b");
		assertThat(predicate.test(visitingCities)).isFalse();

		visitingCities = Arrays.asList("a");
		assertThat(predicate.test(visitingCities)).isFalse();

		visitingCities = Arrays.asList();
		assertThat(predicate.test(visitingCities)).isFalse();

		visitingCities = Arrays.asList("a", "b", "d");
		assertThat(predicate.test(visitingCities)).isFalse();

		visitingCities = Arrays.asList("x", "y");
		assertThat(predicate.test(visitingCities)).isFalse();
	}

	@Test
	void containsAllUsesCollectionComparator() {
		Set<String> values = new TreeSet<>(String.CASE_INSENSITIVE_ORDER);
		values.add("a");
		List<String> required = Arrays.asList("A", "a");
		ConstraintPredicate<Set<String>> predicate = new CollectionConstraint<Set<String>, Set<String>, String>()
			.containsAll(required)
			.predicates()
			.peekFirst();

		assertThat(values.containsAll(required)).isTrue();
		assertThat(predicate.predicate().test(values)).isTrue();
		values.add("b");
		assertThat(predicate.predicate().test(values)).isTrue();
	}

	@Test
	void containsAllReportsOnlyValuesMissingAccordingToCollectionComparator() {
		Set<String> values = new TreeSet<>(String.CASE_INSENSITIVE_ORDER);
		values.add("a");
		List<String> required = Arrays.asList("A", "B");
		ConstraintPredicate<Set<String>> predicate = new CollectionConstraint<Set<String>, Set<String>, String>()
			.containsAll(required)
			.predicates()
			.peekFirst();

		assertThat(values.containsAll(required)).isFalse();
		assertThat(predicate.violatedValue(values).get().value()).isEqualTo(Collections.singleton("B"));
	}

	@Test
	void containsAllPreservesMissingValuesWithCustomViolationMessage() {
		ConstraintPredicate<List<String>> predicate = new CollectionConstraint<List<String>, List<String>, String>()
			.containsAll(Arrays.asList("a", "b", "c"))
			.message(ViolationMessage.of("missing.values", "Missing: {1}"))
			.predicates()
			.peekFirst();

		assertThat(predicate.messageKey()).isEqualTo("missing.values");
		assertThat(predicate.defaultMessageFormat()).isEqualTo("Missing: {1}");
		assertThat(predicate.violatedValue(Arrays.asList("a", "b")).get().value())
			.isEqualTo(Collections.singleton("c"));
		assertThat(predicate.violatedValue(Arrays.asList("a", "b", "c"))).isEmpty();
		assertThat(predicate.overrideMessage("Still missing: {1}").violatedValue(Arrays.asList("a", "b")).get().value())
			.isEqualTo(Collections.singleton("c"));
	}

	private static Predicate<List<@Nullable String>> retrievePredicate(
			Function<CollectionConstraint<List<@Nullable String>, List<@Nullable String>, String>, CollectionConstraint<List<@Nullable String>, List<@Nullable String>, String>> constraint) {
		return constraint.apply(new CollectionConstraint<List<@Nullable String>, List<@Nullable String>, String>())
			.predicates()
			.peekFirst()
			.predicate();
	}

}
