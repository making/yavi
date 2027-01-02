# Partial focus into maps and lists (Optional optic: at / index)

Difficulty: Low

## Background

`liftList`, `liftSet`, `liftMap` and the schema's `_list` / `_rest` validate every
element of a container, and `Presence` / `presence()` model a property that may be
absent in a schema. There is no combinator that focuses a single entry of a typed map or
a single element of a list and validates it only when it exists, with the violation
located at the key or the index. In optics terms this is an Optional (partial) focus.

Goal: two combinators on `ValueValidator<T, X>`:

```java
default ValueValidator<Map<String, ? extends @Nullable T>, Presence<X>> at(String key)
default ValueValidator<List<? extends @Nullable T>, Presence<X>> index(int index)
```

validating the focused value when present and returning `Presence.absent()` when it is
not, both for typed inputs and through `readingWith(InputReader)` for untyped input.

## API design

All new public API carries `@since 0.19.0` and full Javadoc.

### `ValueValidator.at(String key)`

- `Objects.requireNonNull(key, ...)`.
- Typed input `Map<String, ? extends @Nullable T>`:
  - A `null` map is treated like an empty map (absent, success), as `liftMap()` does.
  - If the map does not contain the key (`containsKey`, not `get`), return
    `Validated.successWith(Presence.absent())`.
  - If the key is present, validate the value (which may be `null`) with `this`. On
    success return `Presence.ofNullable(validated.value())` (a present `null` is
    `Presence.presentNull()`). On failure prefix every violation with the key using
    `prefixed(key)`: the flat name is `key` + the violation name (for example
    `admin.email`), the structured path starts with `PathSegment.Property(key)`.
- Untyped input through `readingWith(InputReader)`:
  - A `null` node is absent (success).
  - A node that is not an object fails with `UntypedInput.mismatch("object", reader,
    object, locale)` (empty name, like `liftMap`).
  - Use `reader.hasProperty(object, key)` to tell an absent property from a present
    `null`; an absent property is `Presence.absent()`, a present one is validated with
    `this.readingWith(reader)` on the node converted with `UntypedInput.orNull`; on
    success return `Presence.ofNullable(value)`, on failure prefix the violations with
    the key.
- `description()` describes an object with the property `key` of `this.description()`
  and no other property described, and accepts `null` like `liftMap` does:
  `new ValueDescription.Optional(new ValueDescription.Properties(List.of(new
  ValueDescription.Property(key, this.description())), null), null)` (the `Properties`
  rest is `null`, i.e. other properties are not read/described).
- Standard `described(...)` hooks like `liftMap` so `named`, `prefixed`,
  `formattingWith` and `preprocess` keep working.

### `ValueValidator.index(int index)`

- A negative `index` is rejected when `index(...)` is called with
  `IllegalArgumentException`.
- Typed input `List<? extends @Nullable T>`:
  - A `null` list is treated like an empty list (absent, success), as `liftList()` does.
  - An index out of bounds is `Presence.absent()`.
  - Otherwise validate the element (which may be `null`) with `this`; on success return
    `Presence.ofNullable(validated.value())`; on failure prefix every violation with
    `prefixed(index)`: the flat name is `[index]` + the violation name (for example
    `[2].email`), the structured path starts with `PathSegment.Index(index)`.
- Untyped input through `readingWith(InputReader)`:
  - A `null` node is absent (success).
  - A node that is not an array fails with `UntypedInput.mismatch("array", reader,
    array, locale)` (empty name, like `liftList`).
  - Iterate `reader.elements(array)` to the index; if the array has no such element the
    result is `Presence.absent()`; otherwise validate the element with
    `this.readingWith(reader)` after `UntypedInput.orNull`, prefixing failures with the
    index.
- `description()` describes an array whose elements are not described (the focus is one
  element), and accepts `null` like `liftList` does:
  `new ValueDescription.Elements(new ValueDescription.Unknown())`. Do not add a new
  `ValueDescription` variant.
- Standard `described(...)` hooks like `liftList` / `liftMap`.

### Notes

- `at` and `index` do not preserve reversibility even when `this` is a
  `ReversibleValueValidator`: a focus cannot reconstruct the whole container. The result
  is a plain `ValueValidator`.
- Keep the number of new public methods minimal; do not add schema `_property` shortcuts
  here.

## Tests

Extend `src/test/java/am/ik/yavi/core/ValueValidatorTest.java` (and the untyped tests in
`ObjectInputValidatorTest` or `ValueValidatorTest` where `readingWith` is exercised); do
not add a test class unless nothing fits.

- `at("admin")`: absent key, present valid value, present invalid value (violation name
  and `PathSegment.Property` path), present `null` with a validator that accepts `null`
  (`Presence.presentNull()`), `null` map, untyped object node and wrong node type.
- `index(2)`: out of bounds, present valid/invalid element (violation name and
  `PathSegment.Index` path), `null` list, untyped array and wrong node type, negative
  index rejected at call time.
- `description()` of both and `named`/`prefixed` on both.
- One example of an `at` validator applied through `Yavi.schema()._property(meta, ...)`
  or an `ObjectInputValidator` is enough to show that the returned `Presence` works as
  an argument value.

## Documentation

Add a section on partial focus (`at` / `index`) to `docs/NewFeatures_0.19.0.md` (create
the file with `# New features in 0.19.0`, a short intro and a linked bullet list if it
does not exist yet; insert the bullet in section order). Show absent / present / invalid
examples and the resulting paths.

After `./mvnw verify`, read `target/japicmp/api-compatibility.md`; no incompatible change
is expected. If one is reported, document it in `docs/BreakingChanges_0.19.0.md` following
its format.

## Verification

```
./mvnw -q spring-javaformat:apply
./mvnw test
./mvnw verify
```
