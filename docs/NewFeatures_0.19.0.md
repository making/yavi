# New features in 0.19.0

YAVI 0.19.0 adds composable, typed, read-only property paths to `ConstraintMeta`,
composable reversible validators and type-dispatched validation.

* [Composable property paths](#composable-property-paths)
* [Composable reversible validators](#composable-reversible-validators)
* [Type-dispatched validation](#type-dispatched-validation)

## Composable property paths

`ConstraintMeta` now has `names()`, the property names from the root object to the
property. `ObjectConstraintMeta` composes with another meta with `andThen` and returns a
`PropertyPath`, a typed path that is accepted wherever the matching `XxxConstraintMeta` is
accepted. Generated meta classes work unchanged.

```java
StringPropertyPath<Address> countryName = _AddressMeta.COUNTRY.andThen(_Address_CountryMeta.NAME);
countryName.name();  // "country.name"
countryName.names(); // [country, name]
```

`ValidatorBuilder` uses the names of the path: the flat name is joined with the
builder's `messageKeySeparator` and is supplied as the message argument `{0}`, and the
structured path of a violation has one `PathSegment.Property` per name, so its JSON
Pointer is `/country/name`. A `null` root or intermediate value is validated as `null`.

```java
Validator<Address> validator = ValidatorBuilder.<Address>of()
        .constraint(_AddressMeta.COUNTRY.andThen(_Address_CountryMeta.NAME), c -> c.notBlank())
        .build();
// a violation: name "country.name", path [Property("country"), Property("name")]
```

`nest(composedPath, validator)` and `nestIfPresent(composedPath, validator)` prefix the
nested violations with the composed path. `ValueValidator.focus(meta)` applies a
validator of a value to a property selected by a meta or a composed path, and locates its
violations under the path:

```java
StringValidator<String> postcode = Yavi._string(c -> c.notBlank().pattern("[0-9]{3}-[0-9]{4}"));
ValueValidator<User, String> validator = postcode.focus(_UserMeta.EMAIL);
```

`including` and `excluding` of `PropertyView`, `ObjectInputValidator.Reversible` and
`DiscriminatedUnionValidator.Reversible` take constraint metas or composed paths, and
write or leave out the property they name.

A schema property is a flat key of the input map, so `_property` of `Yavi.schema()` and
`Yavi.reversibleSchema()` rejects a composed path with `IllegalArgumentException`. Nest
the input with `_object(...)` and validate the nested property in its validator.

* `focus` changes the input type, so its `description()` is `ValueDescription.Unknown` and
  `readingWith(...)` throws `UnsupportedOperationException`, as `compose(Function)` does.
* `ConstraintMeta.names()` defaults to `[name()]`, so existing implementations keep
  working.

## Composable reversible validators

`ReversibleValueValidator` composes while keeping its reverse. `andThen` takes another
`ReversibleValueValidator` and goes back through the second validator and then the first;
a plain `ValueValidator` still selects the inherited `andThen` and returns a plain
`ValueValidator`. `compose(Iso)` changes the input type through a bidirectional
conversion and `map(Iso)` converts the produced value: the new `am.ik.yavi.fn.Iso` type
states a conversion once, composes with `andThen` and reverses with `reverse()`.

```java
record Email(String value) {}
Iso<String, Email> emailIso = Iso.of(Email::new, Email::value);

ReversibleValueValidator<String, Email> emailValidator = Yavi._string("email", c -> c.trim().notBlank().email())
        .map(emailIso);
ReversibleValueValidator<Email, String> emailText = Yavi._string("email", c -> c.trim().notBlank().email())
        .compose(emailIso.reverse());
emailText.reverse("taro@example.com"); // Email[value=taro@example.com]

// chain a second reversible validator
ReversibleValueValidator<String, Email> chained = emailValidator
        .andThen(Yavi._object(Email.class).constraintOnTarget(email -> !email.value().isBlank(), "email",
                ViolationMessage.of("email", "\"{0}\" must not be blank")));

// the composed validator is accepted where a reversible validator is required
record Contact(Email email) {}
ObjectInputValidator.Reversible<Contact> contactValidator = Yavi.reversibleSchema()
        ._string(chained)
        .fromMapReversible(Contact::new, Contact::email);
contactValidator.toMap(new Contact(new Email("taro@example.com"))); // {email=taro@example.com}
```

* `compose(Iso)` changes the input type, so its `description()` is
  `ValueDescription.Unknown` and `readingWith(...)` throws
  `UnsupportedOperationException`, as `compose(Function)` does.
* There is no reversible `anyOf`: a value does not tell which alternative produced it.
* The other combinators (`named`, `prefixed`, `describedAs`, `preprocess`,
  `formattingWith`, `constraintOnTarget`, `optional`, `nullable`, `defaultValue`,
  `recover`, `recoverWith`, the `lift*` methods, `lazy` and `recursive`) keep the reverse
  of a composed validator.

## Type-dispatched validation

A typed value whose runtime type is one of several subtypes, such as an implementation of
a Java `sealed interface`, is validated with a type switch. `ValueValidator.switchOn()`
returns an immutable `TypeSwitchValidator` that applies the first case whose type the
input is an instance of, and returns the validated value unchanged.

```java
sealed interface Payment permits Card, Transfer {}
record Card(String number) implements Payment {}
record Transfer(String accountNumber) implements Payment {}

ValueValidator<Payment, Payment> validator = ValueValidator.<Payment>switchOn()
        .caseOf(Card.class, cardValidator)
        .caseOf(Transfer.class, transferValidator);
```

A `null` input is reported with `object.notNull`, and an input that matches no case with
`object.oneOf` whose argument lists the simple names of the case types in order. The
selected case keeps its violations, names, paths and alternatives. A switch describes its
input as `ValueDescription.NotNull` of `ValueDescription.AnyOf` of the case descriptions;
it is not reversible.

`ValidatorBuilder.caseOf` adds constraints for one variant of the target object itself.
They are applied at validation time only when the target is an instance of the type, and
their violations are accumulated with the other constraints unless the validator is
fail-fast.

```java
Validator<Payment> validator = ValidatorBuilder.<Payment>of()
        .caseOf(Card.class, b -> b._string(Card::number, "number", c -> c.notBlank().pattern("[0-9]{16}")))
        .caseOf(Transfer.class, b -> b._string(Transfer::accountNumber, "accountNumber", c -> c.notBlank()))
        .build();
```

* `TypeSwitchValidator` accepts a typed value, so `readingWith(...)` and `untyped()` throw
  `UnsupportedOperationException`; use `DiscriminatedUnionValidator` for untyped input
  selected by a discriminator.
* The standard combinators (`named`, `prefixed`, `andThen`, `map`, `optional`, `nullable`,
  the `lift*` methods, ...) work on a switch.
