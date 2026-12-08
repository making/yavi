# Breaking changes in 0.18.3

[日本語](BreakingChanges_0.18.3.ja.md)

YAVI 0.18.3 contains the following source-incompatible changes from 0.18.2. Binary
compatibility is kept: code compiled against 0.18.2 keeps running with 0.18.3 until it is
recompiled.

* [The input type of a lifted or built collection or map validator](#the-input-type-of-a-lifted-or-built-collection-or-map-validator)
* [The maps of the untyped input](#the-maps-of-the-untyped-input)

## The input type of a lifted or built collection or map validator

The `liftCollection`, `liftList`, `liftSet` and `liftMap` methods, and the list and map
validators built by `Yavi._list`, `Yavi._map`, `ListValidatorBuilder` and
`MapValidatorBuilder`, accept a collection or map with `null` elements or values. Their
input type is now `Iterable<? extends @Nullable T>` instead of `Iterable<? extends T>`,
and `Map<String, ? extends @Nullable T>` instead of `Map<String, ? extends T>`. A typed
argument added with `_list` or `_map` of the arguments builders takes
`List<? extends @Nullable E>` or `Map<String, ? extends @Nullable V>`.

### Who is affected

Code that is checked with NullAway or with Kotlin's strict JSpecify mode and that names
the old type in a variable, parameter or return type:

```java
ValueValidator<Iterable<? extends String>, List<String>> tags = tagValidator.liftList();
ValueValidator<Map<String, ? extends BigDecimal>, Map<String, BigDecimal>> prices = Yavi._map(valueValidator,
        constraints);
```

Plain javac ignores type-use annotations, so such code compiles unless it is checked. A
class that overrides one of these methods with the old type may be reported by such a
checker as having mismatched type parameter nullability.

### Migration

Add `@Nullable` to the element or value of the declared type, or use `var`.

```java
// before: rejected by NullAway and by Kotlin's strict JSpecify mode
ValueValidator<Iterable<? extends String>, List<String>> tags = tagValidator.liftList();
ValueValidator<Map<String, ? extends BigDecimal>, Map<String, BigDecimal>> prices = Yavi._map(valueValidator,
        constraints);

// after
ValueValidator<Iterable<? extends @Nullable String>, List<String>> tags = tagValidator.liftList();
ValueValidator<Map<String, ? extends @Nullable BigDecimal>, Map<String, BigDecimal>> prices = Yavi._map(
        valueValidator, constraints);
```

Calls that validate a container in place, such as
`tagValidator.liftList().validate(tags)`, are not affected.

### Related pull requests

[#620](https://github.com/making/yavi/pull/620) makes the lifted and built collection
and map validators accept `null` elements and values.
[#613](https://github.com/making/yavi/pull/613) makes `forEach` accept a collection with
`null` elements, and [#615](https://github.com/making/yavi/pull/615),
[#617](https://github.com/making/yavi/pull/617) and
[#619](https://github.com/making/yavi/pull/619) extend the null elements and values to
the container constraints.

## The maps of the untyped input

The validators of an untyped input, `ObjectInputValidator` and
`DiscriminatedUnionValidator`, read a map whose values may be `null`, as a parsed JSON
object may have them. Their input type is now `Map<String, ? extends @Nullable Object>`
instead of `Map<String, Object>`, and an argument added with `_embedded` of the arguments
builders takes that type. `toMap` and `reverse` return `Map<String, @Nullable Object>`
instead of `Map<String, Object>`.

### Who is affected

Code that is checked with NullAway or with Kotlin's strict JSpecify mode and that names
the old type in a variable, parameter or return type:

```java
ValueValidator<Map<String, Object>, Shape> validator = DiscriminatedUnionValidator.<Shape>of("type");
Map<String, Object> written = objectValidator.toMap(object);
ValueValidator<? super Map<String, Object>, User> embedded = userValidator;
```

Plain javac ignores type-use annotations, so such code compiles unless it is checked.

### Migration

Add `? extends @Nullable` to a map that is read, and `@Nullable` to a map that is
written, or use `var`.

```java
ValueValidator<Map<String, ? extends @Nullable Object>, Shape> validator = DiscriminatedUnionValidator.<Shape>of("type");
Map<String, @Nullable Object> written = objectValidator.toMap(object);
ValueValidator<? super Map<String, ? extends @Nullable Object>, User> embedded = userValidator;
```

A map whose values are not null, such as `Map<String, Object>`, is still accepted where a
map is read, so a call that passes one is not affected.

### Related pull requests

[#621](https://github.com/making/yavi/pull/621) makes the maps of the untyped input
accept `null` values.
