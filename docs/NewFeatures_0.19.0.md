# New features in 0.19.0

YAVI 0.19.0 adds composable, typed, read-only property paths to `ConstraintMeta`.

* [Composable property paths](#composable-property-paths)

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
