# Composable reversible validators (Iso composition)

Difficulty: Medium

## Background

`ReversibleValueValidator<T, X>` is the `Iso`-like part of `ValueValidator`: it produces
an `X` from a `T` and knows how to go back from the value to an input it can be read
from. `map(mapper, reverse)` creates one, and the combinators that do not change the
value (`optional`, `nullable`, `defaultValue`, `recover`, `liftList`, `liftMap`,
`liftPresence`, ...) preserve it.

Composition does not. `andThen(ValueValidator)` returns a plain `ValueValidator` even
when the next validator is reversible, so chaining two transformations loses the reverse
and a composed validator can no longer be passed where `ReversibleValueValidator` is
required (for example `Yavi.reversibleSchema()` and `ObjectInputValidator.ofReversible`).
There is also no reusable type for a bidirectional function pair: a value object
conversion such as `Email <-> String` has to be spelled out at every `map(fwd, rev)` call
and cannot be composed on the input side.

Goal: a small `Iso` type and composition of reversible validators, without breaking the
existing `ReversibleValueValidator` API.

## API design

All new public API carries `@since 0.19.0` and full Javadoc.

### 1. `am.ik.yavi.fn.Iso<A, B>`

A bidirectional, law-abiding conversion (an isomorphism in the optics sense), in the
functional primitives package next to `Validation` and `Pair`:

```java
public interface Iso<A extends @Nullable Object, B extends @Nullable Object> {

    B to(A a);

    A from(B b);

    static <A extends @Nullable Object, B extends @Nullable Object> Iso<A, B> of(
            Function<? super A, ? extends B> to,
            Function<? super B, ? extends A> from);

    default <C extends @Nullable Object> Iso<A, C> andThen(Iso<B, C> next);

    default Iso<B, A> reverse();
}
```

- `andThen` composes the forward functions in order and the backward functions in
  reverse order: `A -> B -> C` and `C -> B -> A`.
- `from(to(a))` is `a` and `to(from(b))` is `b` for every value; document the law.
- Nullness follows the bounds: a function receives and returns `null` only if its type
  argument is nullable. Handle nulls the way `ValueValidator.compose` does.
- The package is `@NullMarked`.

### 2. Composition on `ReversibleValueValidator`

Add to `am.ik.yavi.core.ReversibleValueValidator<T, X>`:

```java
default <X2 extends @Nullable Object> ReversibleValueValidator<T, X2> andThen(
        ReversibleValueValidator<? super @NonNull X, ? extends X2> validator)

default <A extends @Nullable Object> ReversibleValueValidator<A, X> compose(Iso<A, T> iso)

default <X2 extends @Nullable Object> ReversibleValueValidator<T, X2> map(Iso<X, X2> iso)
```

- `andThen(ReversibleValueValidator)` validates exactly like
  `ValueValidator.andThen(ValueValidator)` (first violations short-circuit, the locale is
  passed on as the existing method does) and reverses by going back through the second
  validator first and then this one: `this.reverse(validator.reverse(value))`. When the
  second reverse returns `null`, the composed reverse returns `null` instead of calling
  this reverse with `null`. It must be a true overload of the inherited
  `andThen(ValueValidator)` so that a call with a reversal argument statically typed as
  `ReversibleValueValidator` picks this method and returns `ReversibleValueValidator`;
  a plain `ValueValidator` argument still picks the inherited method and returns
  `ValueValidator`.
- `compose(Iso<A, T>)` changes the input type: it validates `iso.to(input)` and reverses
  with `iso.from(this.reverse(value))` (a `null` reverse result stays `null`). It mirrors
  `ValueValidator.compose(Function)`: the description becomes unknown and `readingWith`
  is unsupported, as for any validator whose input type changed.
- `map(Iso<X, X2>)` is `map(fwd, rev)` with a reusable `Iso`: forward `iso.to`, reverse
  `this.reverse(iso.from(value))` with a `null` intermediate mapped to `null`.
- Keep the other combinators working on the results: `named`, `prefixed`,
  `describedAs`, `preprocess`, `formattingWith`, `constraintOnTarget`, `optional`,
  `nullable`, `defaultValue`, `recover`, `recoverWith`, `liftList`, `liftSet`,
  `liftMap`, `liftOptional`, `liftPresence`, `lazy` and `recursive` must still return
  reversible validators when applied to a composed one. Use `ReversibleValueValidator.of(...)`
  / `ReversedValueValidator` as the existing code does.
- Do not add a reversible `anyOf`: the reverse cannot tell which alternative produced a
  value. Mention it in the Javadoc so the omission is deliberate.
- Update the class Javadoc list of operations that keep the reverse.

### 3. Javadoc and module

- `am.ik.yavi.fn.package-info.java`: mention `Iso` briefly.
- `Iso` is exported by `am.ik.yavi.fn` already.

## Tests

Extend `src/test/java/am/ik/yavi/input/ReversibleValidatorTest.java` (and rely on the
existing `ReversibleValueValidator` tests for the unaffected combinators); do not add a
new test class unless nothing fits.

- `andThen` of two reversible validators returns a `ReversibleValueValidator` and
  round-trips `reverse`; chaining with a plain `ValueValidator` still compiles and
  returns a plain `ValueValidator`; violations of the first short-circuit.
- `compose(Iso)` converts a value object input, reverses back to the new input type, and
  handles a null reverse; `readingWith` throws and the description is unknown.
- `map(Iso)` reverses through the `Iso`; `Iso.andThen` and `reverse` obey the round trip.
- A composed reversible validator (for example from `andThen` / `compose`) is accepted
  by `Yavi.reversibleSchema()` / `ObjectInputValidator.ofReversible` where a
  `ReversibleValueValidator` is required, and writes the value back.

## Documentation

Add a section on composable reversible validators to `docs/NewFeatures_0.19.0.md`
(create the file with `# New features in 0.19.0`, a short intro and a linked bullet list
if it does not exist yet; insert the bullet in section order). Show value object + chain
+ write back.

After `./mvnw verify`, read `target/japicmp/api-compatibility.md`; no incompatible change
is expected. If one is reported, document it in `docs/BreakingChanges_0.19.0.md` following
its format.

## Verification

```
./mvnw -q spring-javaformat:apply
./mvnw test
./mvnw verify
```
