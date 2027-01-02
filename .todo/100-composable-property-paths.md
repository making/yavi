# Composable property paths (Lens / Getter composition)

Difficulty: High

## Background

`am.ik.yavi.meta.ConstraintMeta<T, V>` carries the flat name of a property and a
function that extracts its value. The annotation processor generates constants of its
typed subtypes (`StringConstraintMeta`, `ObjectConstraintMeta`, ...) for
`@ConstraintTarget` / `@ConstraintTargets` members, and `ValidatorBuilder` accepts them
in `constraint(...)`, `nest(...)` and `nestIfPresent(...)`. A meta describes one level
only: a deep property is either validated by building a nested validator or addressed by
the strings passed to `PropertyView.including("address.city")`. The structured path of a
violation of a meta-based constraint is a single `PathSegment.Property("address.city")`,
so it does not match the flat name.

`ValueValidator.compose(Function)` adapts a validator to another input type but resets
the name, the path and the description; there is no way to apply a reusable validator to
a property and keep its name and path.

Goal: composable, typed, read-only property paths (Getter/Lens composition) that can be
composed across nested objects and used by `ValidatorBuilder`, `ValueValidator` and the
property views, without breaking the existing `ConstraintMeta` API or the generated meta
classes.

## API design

All new public API carries `@since 0.19.0` and full Javadoc (`@param`, `@return`,
`@since`, `<p>`, examples in `<pre>{@code ...}</pre>`).

### 1. `ConstraintMeta.names()`

In `am.ik.yavi.meta.ConstraintMeta<T, V>`:

```java
default List<String> names() { return List.of(this.name()); }
```

The property names from the root object to the property, in order. The default is the
single property name. Existing implementations, including the generated ones, keep
working unchanged.

### 2. `am.ik.yavi.meta.PropertyPath<T, V>` and its typed subtypes

`PropertyPath<T, V> extends ConstraintMeta<T, V>` is a composed, read-only property path.

- Redeclares `List<String> names()` as an abstract override (implementations must provide
  the full list; do not let it fall back to `List.of(name())`).
- Default `String name()` returns `String.join(".", this.names())`. Document that this
  flat name is for display and for consumers without a message key separator, and that
  the structured path is derived from `names()`.

Add one typed subinterface per existing typed meta interface, mechanically mirroring
`ConstraintMeta` subtypes, each extending both `PropertyPath<T, V>` and the matching
`XxxConstraintMeta<T>`:

`StringPropertyPath<T>`, `BooleanPropertyPath<T>`, `CharacterPropertyPath<T>`,
`BytePropertyPath<T>`, `ShortPropertyPath<T>`, `IntegerPropertyPath<T>`,
`LongPropertyPath<T>`, `FloatPropertyPath<T>`, `DoublePropertyPath<T>`,
`BigIntegerPropertyPath<T>`, `BigDecimalPropertyPath<T>`, `LocalTimePropertyPath<T>`,
`LocalDatePropertyPath<T>`, `LocalDateTimePropertyPath<T>`,
`ZonedDateTimePropertyPath<T>`, `OffsetDateTimePropertyPath<T>`,
`InstantPropertyPath<T>`, `YearMonthPropertyPath<T>`, `YearPropertyPath<T>`, and
`ObjectPropertyPath<T, E> extends PropertyPath<T, E>, ObjectConstraintMeta<T, E>`.

The typed subtypes must be usable everywhere the matching `XxxConstraintMeta<T>` is
accepted today, so the existing `ValidatorBuilder.constraint(...)` overloads work without
new overloads. `ObjectPropertyPath` extends `ObjectConstraintMeta`, so it inherits the
composition methods below and can be composed further.

### 3. Composition: `ObjectConstraintMeta.andThen(...)`

Add default methods to `am.ik.yavi.meta.ObjectConstraintMeta<T, E>`, one per meta type,
returning the matching typed path:

```java
default StringPropertyPath<T> andThen(StringConstraintMeta<? super E> next)
default BooleanPropertyPath<T> andThen(BooleanConstraintMeta<? super E> next)
// ... one for every typed meta interface ...
default <U extends @Nullable Object> ObjectPropertyPath<T, U> andThen(ObjectConstraintMeta<? super E, U> next)
```

- `names()` is `this.names()` followed by `next.names()`.
- `toValue()` extracts the intermediate value with `this.toValue()` and, only when it is
  not `null`, applies `next.toValue()`; a null root or intermediate yields `null`.
- The returned path is immutable.
- No change to the annotation processor or to the generated `_FooMeta` classes is needed;
  they implement `ObjectConstraintMeta` and gain `andThen` automatically.

### 4. `ValueValidator.focus(ConstraintMeta)`

In `am.ik.yavi.core.ValueValidator<T, X>`:

```java
default <S> ValueValidator<S, X> focus(ConstraintMeta<S, ? extends @Nullable T> path)
```

- Extracts the value at `path` from `S` (a null root or null intermediate is validated as
  `null`; do not call the getter of a null intermediate) and validates it with `this`.
- On success returns the `Validated` as is.
- On failure locates every violation under the path: prefix each property name of
  `path.names()` in reverse order with `ConstraintViolation#prefixed(String)`. The flat
  name is joined with the violation's separator (`city.street` under `address` becomes
  `address.city.street`) and the structured path has one `PathSegment.Property` per name,
  followed by the violation's own path (`[address, city, street]`).
- The description is `ValueDescription.Unknown` because the input type changes;
  `readingWith` throws `UnsupportedOperationException` like `compose(Function)` does.
- `named`, `prefixed`, `formattingWith`, `preprocess`, `andThen` and the other standard
  combinators keep working through the `described(...)` helpers, as they do for
  `compose(Function)`.
- Works with any `ConstraintMeta`, generated or composed.

Example for the Javadoc:

```java
StringValidator<String> postcode = Yavi._string(c -> c.notBlank().pattern("[0-9]{3}-[0-9]{4}"));
ValueValidator<User, String> validator = postcode.focus(_UserMeta.EMAIL);
```

### 5. `ValidatorBuilder`

Make the meta-based constraints and nested validators path-aware.

- `ConstraintPredicates` already has a constructor taking a `List<PathSegment>` path.
  Add a protected path-aware `constraint(...)` helper that takes the names (or path) and
  builds the flat name by joining the names with the builder's `messageKeySeparator` and
  the path as `PathSegment.Property` segments.
- Update every meta-based overload of `constraint(...)` (the 19 typed ones and
  `ObjectConstraintMeta`) to pass `meta.names()` / the structured path. A single-property
  meta behaves exactly as before (including a property name that contains the separator).
- Update `nest(ObjectConstraintMeta<T, N> meta, ...)` and the `nestIfPresent(...)`
  overloads to pass the prefix path through `appendNestedPredicates`,
  `appendNestedConditionalValidator` and `appendNestedCollectionValidator` so that nested
  violations concatenate the composed prefix path with the nested path, and use the
  composed flat name joined with the builder's separator.
- Behaviour of a composed path:
  - Flat name: `address` + separator + `city` (respect the builder's
    `messageKeySeparator`, default `.`); message argument `{0}` is that flat name.
  - `ConstraintViolation.path()` is `[Property("address"), Property("city")]`; the JSON
    pointer is `/address/city`.
  - A null intermediate value is validated as `null` (valid unless the constraint rejects
    null).
  - `nest(composedPath, nestedValidator)` reports nested violations under the composed
    prefix with the full structured path.

### 6. Property views

Add overloads taking `ConstraintMeta` to narrow a view with a typed path:

- `am.ik.yavi.input.PropertyView`:
  - `public PropertyView<X> including(ConstraintMeta<?, ?> path, ConstraintMeta<?, ?>... paths)`
  - `public PropertyView<X> excluding(ConstraintMeta<?, ?> path, ConstraintMeta<?, ?>... paths)`
- `ObjectInputValidator.Reversible` and `DiscriminatedUnionValidator.Reversible`: the
  same `including` / `excluding` overloads.
- Convert a meta to the existing string path with `String.join(".", meta.names())` and
  delegate to the string-based methods, so all the existing checks (defined property,
  withheld, discriminator, duplicates) still apply.

### 7. Schema `_property` and composed paths

Schema properties are flat keys of the input map; a composed path cannot be read as a
nested key. Keep single-property metas working unchanged, and reject a multi-property
`ConstraintMeta` with an `IllegalArgumentException` whose message tells the user to
define the parent object with `_object(...)` and the property in its validator.

- Add a shared package-private helper (for example in `ArgumentDefinition`) that returns
  the property name or throws when `meta.names().size() > 1`.
- Use it in `YaviSchema._property`, `ReversibleYaviSchema._property` and in the
  `_property` templates of `scripts/GenerateArgs.java` for the generated
  `ArgumentsNValidatorBuilder` / `ReversibleArgumentsNValidatorBuilder` classes. Regenerate
  with `java scripts/GenerateArgs.java` and check the diff only touches `_property`.
- Update the Javadoc of the `_property` methods (including the template) to state that
  the meta must name one property.

## Out of scope

- Writable lenses (`set` / `modify`) and processor-generated withers. YAVI does not update
  objects; `preprocess` remains the way to transform input.
- Composed paths in schemas (`_property` rejects them; use `_object`).

## Files

- `src/main/java/am/ik/yavi/meta/ConstraintMeta.java`, new path interfaces in
  `am.ik.yavi.meta`, `ObjectConstraintMeta.java`
- `src/main/java/am/ik/yavi/core/ValueValidator.java`
- `src/main/java/am/ik/yavi/builder/ValidatorBuilder.java`, `ArgumentDefinition.java`,
  `ReversibleArgumentDefinition.java`, `YaviSchema.java`, `ReversibleYaviSchema.java`,
  generated `ArgumentsNValidatorBuilder` / `ReversibleArgumentsNValidatorBuilder`
  (through `scripts/GenerateArgs.java`)
- `src/main/java/am/ik/yavi/input/PropertyView.java`,
  `ObjectInputValidator.java`, `DiscriminatedUnionValidator.java`
- `src/main/java/am/ik/yavi/meta/package-info.java` if a mention of `PropertyPath` helps
- Tests and `docs/NewFeatures_0.19.0.md`

## Tests

Extend existing tests where possible; keep the number of tests small.

- `am.ik.yavi.meta.ValidatorBuilderTest`: compose `_AddressMeta.COUNTRY` with
  `_Address_CountryMeta.NAME` (or similar fixtures in that package) and assert the flat
  name, message, structured path and JSON pointer; custom `messageKeySeparator`; null
  intermediate (valid unless `notNull`, and `notNull` reports the composed name); `nest`
  with a composed path; single-property meta unchanged.
- `ValueValidatorTest`: `focus` with a generated single meta and a composed path;
  violations prefixed with the path (flat name and path segments), null root/intermediate,
  success value passes through, description unknown, `readingWith` throws, `named` and
  `prefixed` still work.
- Property view test (extend `ReversibleValidatorTest` or `ObjectInputValidatorTest`):
  `including(composedPath)` writes the nested property; an undefined typed path is
  rejected like an undefined string path.
- `YaviSchemaTest`: `_property(composedPath, validator)` throws `IllegalArgumentException`;
  `_property(singleMeta, validator)` still works.

## Documentation

Add a "Composable property paths" section to `docs/NewFeatures_0.19.0.md`. If the file
does not exist yet, create it with the title `# New features in 0.19.0`, a short intro
and a bullet list linking the sections; add the bullet for this section in the order the
sections appear. Explain the composition, `ValidatorBuilder`, `focus` and the view
overloads, and note that schemas keep using `_object` for nested input.

Javadoc on every new public type and method. After `./mvnw verify`, read
`target/japicmp/api-compatibility.md`; no incompatible change is expected. If one is
reported, document it in `docs/BreakingChanges_0.19.0.md` following its existing format.

## Verification

```
./mvnw -q spring-javaformat:apply
./mvnw test
./mvnw verify
```
