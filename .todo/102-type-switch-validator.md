# Type-dispatched validation of typed values (Prism / switchOn)

Difficulty: Medium

## Background

Polymorphic input can be validated with `DiscriminatedUnionValidator` when it is a
`Map<String, Object>` or a tree model read through an `InputReader`, selected by a
discriminator key. There is no way to validate a typed value whose runtime type is one
of several subtypes, such as an implementation of a Java `sealed interface`: callers
either write a `ConstraintCondition` with a cast, or try every alternative with
`anyOf(ValueValidator[])`, which reports "no alternative matched" and tries validators
that cannot apply to the value.

In optics terms this is a Prism: a partial focus selected by the shape of the value
rather than by a key. Java 21 pattern matching and sealed interfaces make it a common
need for domain models.

Goal: a type switch for `ValueValidator` (a Prism) and a typed `caseOf` on
`ValidatorBuilder`, keeping nested paths, accumulated violations and the locale.

## API design

All new public API carries `@since 0.19.0` and full Javadoc.

### 1. `ValueValidator.switchOn()`

In `am.ik.yavi.core.ValueValidator`:

```java
static <T> TypeSwitchValidator<T> switchOn()
```

Returns an empty `TypeSwitchValidator<T>` that implements `ValueValidator<T, T>` (the
validated value is returned unchanged). Usage:

```java
ValueValidator<Payment, Payment> validator = ValueValidator.<Payment>switchOn()
    .caseOf(Card.class, cardValidator)
    .caseOf(Transfer.class, transferValidator);
```

### 2. `am.ik.yavi.core.TypeSwitchValidator<T>`

A public, final, immutable class implementing `ValueValidator<T, T>`, with:

```java
public <A extends T> TypeSwitchValidator<T> caseOf(Class<A> type,
        ValueValidator<? super A, ? extends T> validator)

public <A extends T> TypeSwitchValidator<T> caseOf(Class<A> type, Validator<A> validator)
```

- `caseOf` returns a new instance with the case appended; the receiver is unchanged, so
  cases can be built once and shared. `type` and `validator` must not be `null`
  (`Objects.requireNonNull`).
- The second overload is the convenience for a validator built with `ValidatorBuilder`;
  it delegates to `validator.applicative()`.
- Validation:
  - `null` input fails with `ViolationMessage.Default.OBJECT_NOT_NULL`, violated value
    `null`, empty name (the wrapping property name applies), localized with the given
    locale. Use `Validated.failureWith(message, violatedValue, locale)`.
  - The first case whose `type.isInstance(input)` applies: cast the input to the case
    type (the raw class is used, as `Class.isInstance` does) and return the result of
    its validator with the same locale and constraint context. Later matching cases are
    not tried.
  - When no case matches, fail with `ViolationMessage.Default.OBJECT_ONE_OF`, violated
    value `input`, empty name, and the last message argument (`{1}`) a
    `List<String>` of the simple names of the case types in declaration order. Document
    the message and the argument.
  - Violations of the selected case keep their names, paths and alternatives; the
    switch adds nothing to them other than the `named`/`prefixed` wrappers the caller
    applies to the switch.
- `description()` describes the input as a value that must be one of the cases and
  rejects `null`: `new ValueDescription.NotNull(new ValueDescription.AnyOf(...))` with
  the descriptions of the case validators in declaration order. Document that the
  description is of the typed input and that untyped input is the job of
  `DiscriminatedUnionValidator`.
- `readingWith`/`untyped` are not supported: the input type is a typed value and a raw
  node cannot be dispatched to a Java type. Let the default `ValueValidator` methods
  throw `UnsupportedOperationException`; document this in the class Javadoc and point to
  `DiscriminatedUnionValidator` for untyped input.
- The other `ValueValidator` combinators (`named`, `prefixed`, `formattingWith`,
  `describedAs`, `preprocess`, `constraintOnTarget`, `map`, `andThen`, `optional`,
  `nullable`, `lift*`, ...) must keep working on a switch through the standard
  `ValueValidator` default methods. Do not add reversibility.
- Add a Javadoc example with a `sealed interface` and two cases.

### 3. `ValidatorBuilder.caseOf(...)`

In `am.ik.yavi.builder.ValidatorBuilder<T>`, for variant-specific constraints on the
typed object itself:

```java
public <S extends T> ValidatorBuilder<T> caseOf(Class<S> type, Validator<S> validator)
public <S extends T> ValidatorBuilder<T> caseOf(Class<S> type, ValidatorBuilderConverter<S> constraints)
```

- Apply the validator (or the validator built by the converter from a new
  `ValidatorBuilder<S>`) only when the target is non-null and `type.isInstance(target)`.
  The condition is evaluated at validation time like `constraintOnCondition`.
- Violations of the case validator are reported alongside the other constraints with
  the names and paths built for `S`; they are accumulated (not fail-fast unless the
  validator is fail-fast, as with `constraintOnCondition`).
- Reuse the conditional-validator machinery of `ValidatorBuilder`; the adapter can be a
  `ValueValidator<T, S>` passed to `constraintOnCondition(ConstraintCondition<T>,
  ValueValidator<T, R>)`, with the condition guaranteeing the cast. Keep nullness clean
  for NullAway.
- Add a Javadoc example with a `sealed interface`.

## Tests

Extend existing tests; do not create a new test class unless necessary.

- `ValueValidatorTest` (or the area that tests `anyOf`/`ValueDescription`):
  - `switchOn` selects the matching case and returns its value; violations of the case
    are kept.
  - null input reports `object.notNull`; no match reports `object.oneOf` with the case
    type names as the argument; first matching case wins when classes overlap.
  - `caseOf(Class, Validator)` works with a `ValidatorBuilder` validator; `named` /
    `prefixed` and `andThen` still work on a switch; `description()` is the expected
    `NotNull(AnyOf(...))`; `readingWith` throws `UnsupportedOperationException`.
- `ValidatorTest` or `ValidatorBuilderTest`: `ValidatorBuilder.caseOf` applies
  variant-specific constraints only to the matching subtype and accumulates violations
  with the other constraints; non-matching variants are untouched.

## Documentation

Add a section on type-dispatched validation to `docs/NewFeatures_0.19.0.md` (create the
file with `# New features in 0.19.0`, a short intro and a linked bullet list if it does
not exist yet; insert the bullet in section order). Show a `sealed interface` example for
both `ValueValidator.switchOn()` and `ValidatorBuilder.caseOf`.

After `./mvnw verify`, read `target/japicmp/api-compatibility.md`; no incompatible change
is expected. If one is reported, document it in `docs/BreakingChanges_0.19.0.md` following
its format.

## Verification

```
./mvnw -q spring-javaformat:apply
./mvnw test
./mvnw verify
```
