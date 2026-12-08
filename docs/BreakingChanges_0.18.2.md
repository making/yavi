# Breaking changes in 0.18.2

[日本語](BreakingChanges_0.18.2.ja.md)

YAVI 0.18.2 contains the following source-incompatible changes from 0.18.1. Binary
compatibility is kept: code compiled against 0.18.1 keeps running with 0.18.2 until it is
recompiled.

* [A subclass of `ValidatorBuilder` that overrides `forEach` with a collection](#a-subclass-of-validatorbuilder-that-overrides-foreach-with-a-collection)
* [The predicates of `MapConstraint` and `ObjectArrayConstraint`](#the-predicates-of-mapconstraint-and-objectarrayconstraint)

## A subclass of `ValidatorBuilder` that overrides `forEach` with a collection

`forEach` and `forEachIfPresent` accept a collection with `null` elements. The bound of
`L` in the protected `forEach(ToCollection, String, ValidatorBuilderConverter, NullAs)`
is now `Collection<? extends @Nullable E>` instead of `Collection<E>`.

### Who is affected

A subclass of `ValidatorBuilder` that overrides that method. Its method has the same
erasure but the old bound, so it no longer overrides the method and the compiler reports
a name clash.

### Migration

Add `? extends @Nullable` to the bound.

```java
// before: does not compile with 0.18.2
@Override
protected <L extends Collection<E>, E> ValidatorBuilder<T> forEach(
        ToCollection<T, L, E> toCollection, String name, ValidatorBuilderConverter<E> converter, NullAs nullAs) {
    ...
}

// after
@Override
protected <L extends Collection<? extends @Nullable E>, E> ValidatorBuilder<T> forEach(
        ToCollection<T, L, E> toCollection, String name, ValidatorBuilderConverter<E> converter, NullAs nullAs) {
    ...
}
```

`CollectionValidator` and `NestedCollectionValidator` take the same bound. Subclasses
that name their type arguments as before keep compiling.

### Related pull request

[#613](https://github.com/making/yavi/pull/613) makes `forEach` accept a collection with
`null` elements.

## The predicates of `MapConstraint` and `ObjectArrayConstraint`

`forEach` and `forEachIfPresent` accept a map with `null` keys and values and an object
array with `null` elements. `MapConstraint` now constrains
`Map<? extends @Nullable K, ? extends @Nullable V>` and `ObjectArrayConstraint`
constrains `@Nullable E[]`, instead of `Map<K, V>` and `E[]`.

### Who is affected

* Code that reads `predicates()` from `MapConstraint` or `ObjectArrayConstraint` and
  names the container type, such as `Predicate<Map<String, String>>` or
  `Predicate<String[]>`.
* A subclass of `MapConstraint` or `ObjectArrayConstraint` that overrides `size()` with
  the old container type. It no longer overrides the method.

### Migration

Add `? extends @Nullable` to a map, and `@Nullable` to the component of an array.

```java
// before: does not compile with 0.18.2
Predicate<Map<String, String>> predicate = constraint.predicates().peekFirst().predicate();
Predicate<String[]> arrayPredicate = arrayConstraint.predicates().peekFirst().predicate();

// after
Predicate<Map<? extends String, ? extends String>> predicate = constraint.predicates().peekFirst().predicate();
Predicate<@Nullable String[]> arrayPredicate = arrayConstraint.predicates().peekFirst().predicate();
```

The constraints themselves, such as `notEmpty()` and `containsValue(...)`, are used as
before.

### Related pull requests

[#615](https://github.com/making/yavi/pull/615) makes `forEach` accept a map with `null`
values and an object array with `null` elements.

[#617](https://github.com/making/yavi/pull/617) makes `forEach` accept a map with `null`
keys.
