# Unions

A union accepts one of several shapes. YAVI provides a validator that tries alternatives and a validator that selects one by a discriminator.

## Alternatives

`ValueValidator.anyOf(a, b)` tries the alternatives in order and produces the value of the first one that is valid:

```java
ValueValidator<Object, Object> identifier = ValueValidator.anyOf(
        Yavi._string(c -> c.uuid()).untyped(),
        Yavi._integer(c -> c.positive()).untyped());
```

Alternatives of different input types are made untyped with `untyped()`. The alternatives share the output type; a common supertype such as a sealed interface is declared for the union, and each alternative produces one of its subtypes.

A union can be a property, an element or the root validator:

```java
ObjectInputValidator<Contact> contactValidator = Yavi.schema()
        ._object("contact", ValueValidator.anyOf(emailContact, phoneContact))
        .fromMap(contact -> contact);
```

An alternative does not need its own name. The union reports its violation under the place where it is used (`contact`).

## Discriminated unions

`DiscriminatedUnionValidator` selects the alternative by the value of a key. This is the validator for the subtypes of a sealed interface:

```java
ValueValidator<Map<String, Object>, Shape> shapeValidator = DiscriminatedUnionValidator.<Shape>of("type")
        .when("circle", Yavi.schema()._integer("radius", c -> c.positive()).fromMap(Circle::new))
        .when("square", Yavi.schema()._integer("side", c -> c.positive()).fromMap(Square::new));
```

* Only the selected alternative is validated. The keys of the other alternatives are not required.
* An absent discriminator is reported with `object.required` and an unexpected value with `object.oneOf`.
* The discriminator is read from its own key and is not a property of the alternative.
* A discriminated union is embedded in another schema in the same way as an object validator, and it can be lifted to a list with `liftList()` or `prefixed(name)`.

`DiscriminatedUnionValidator.Reversible` writes the selected object back with its discriminator:

```java
ObjectInputValidator.Reversible<Circle> circleValidator = Yavi.reversibleSchema()
        ._integer("radius", c -> c.positive())
        .fromMapReversible(Circle::new, Circle::radius);
ObjectInputValidator.Reversible<Square> squareValidator = Yavi.reversibleSchema()
        ._integer("side", c -> c.positive())
        .fromMapReversible(Square::new, Square::side);

DiscriminatedUnionValidator.Reversible<Shape> reversible =
        DiscriminatedUnionValidator.<Shape>of("type")
                .when("circle", Circle.class, circleValidator)
                .when("square", Square.class, squareValidator);

reversible.toMap(new Circle(1.5)); // {type=circle, radius=1.5}
```

## Type switches

A sealed interface models a value that is one of several variants, but its implementations carry no discriminator key when they already exist as objects. `DiscriminatedUnionValidator` cannot validate them because it reads a key of a map, and `anyOf` tries every alternative, so a value can be accepted by an alternative that was not meant for its type. When the value is already typed and its runtime type selects the validator, use `ValueValidator.switchOn()`:

```java
ValueValidator<Payment, Payment> validator = ValueValidator.<Payment>switchOn()
        .caseOf(Card.class, cardValidator)
        .caseOf(Transfer.class, transferValidator);
```

* The first case whose type the input is an instance of is applied; only that case validates the value, and the validated value is returned unchanged.
* A `null` input is reported with `object.notNull`; an input that matches no case is reported with `object.oneOf`, whose argument lists the simple names of the case types in order.
* `caseOf(Class, Validator)` accepts a validator built with `ValidatorBuilder` for the case type.
* A switch validates a typed value, so `readingWith(...)` and `untyped()` throw `UnsupportedOperationException`. For an untyped input selected by a discriminator, use `DiscriminatedUnionValidator`; for alternatives without a discriminator, use `anyOf`.
* `ValidatorBuilder.caseOf` adds variant-specific constraints to a validator of a typed object; see [Object Validation](using-yavi.md#conditional-constraints).

## Reporting violations

When no alternative of `anyOf` matches, the result is one violation with the key `object.anyOf`. The violation is a `ConstraintViolation.NoAlternativeMatched`, and its `alternatives()` returns one `ConstraintViolations` per alternative, in the order the alternatives were tried:

```java
ConstraintViolations violations = contactValidator
        .validate(Map.of("contact", Map.of("kind", "email", "value", "x")))
        .errors();

violations.messagesByName();
// {contact=["contact" must satisfy at least one of the 2 alternatives]}

if (violations.get(0) instanceof ConstraintViolation.NoAlternativeMatched unmatched) {
    unmatched.alternatives().get(0).messagesByName();
    // {contact.value=["contact.value" must be a valid email address]}
    unmatched.alternatives().get(1).messagesByName();
    // {contact.kind=["contact.kind" must be equal to phone], ...}
}
```

The program below builds the union, validates a value that matches neither alternative and prints the violation name, its message and the violations of each alternative.

```java runnable
import java.util.Map;

import am.ik.yavi.core.ConstraintViolation;
import am.ik.yavi.core.ConstraintViolations;
import am.ik.yavi.core.ValueValidator;
import am.ik.yavi.input.ObjectInputValidator;
import am.ik.yavi.validator.Yavi;

public class Main {

    sealed interface Contact permits EmailContact, PhoneContact {
    }

    record EmailContact(String value) implements Contact {
    }

    record PhoneContact(String value) implements Contact {
    }

    record Envelope(Contact contact) {
    }

    static final ObjectInputValidator<EmailContact> emailContact = Yavi.schema()
            ._string("value", c -> c.email())
            .fromMap(EmailContact::new);

    static final ObjectInputValidator<PhoneContact> phoneContact = Yavi.schema()
            ._string("value", c -> c.pattern("\\+[0-9]+"))
            .fromMap(PhoneContact::new);

    static final ValueValidator<Map<String, Object>, Contact> contact = ValueValidator.anyOf(emailContact,
            phoneContact);

    static final ObjectInputValidator<Envelope> validator = Yavi.schema()
            ._object("contact", contact)
            .fromMap(Envelope::new);

    public static void main(String[] args) {
        // "x" is neither an email address nor a phone number.
        ConstraintViolations violations = validator.validate(Map.of("contact", Map.of("value", "x"))).errors();
        ConstraintViolation violation = violations.get(0);
        System.out.println(violation.name() + " " + violation.messageKey());
        System.out.println(violation.message());
        if (violation instanceof ConstraintViolation.NoAlternativeMatched unmatched) {
            System.out.println("alternatives: " + unmatched.alternatives().size());
            for (ConstraintViolations alternative : unmatched.alternatives()) {
                alternative.forEach(v -> System.out.println(v.name() + " " + v.messageKey()));
            }
        }
    }

}
```
<!-- run: expected output
contact object.anyOf
"contact" must satisfy at least one of the 2 alternatives
alternatives: 2
contact.value charSequence.email
contact.value charSequence.pattern
-->

The violations of the alternatives are not mixed into the top-level list, because nothing there would tell which alternative a violation belongs to. A client that shows a specific message can pick the alternative with the fewest violations:

```java
ConstraintViolations closest = unmatched.alternatives().stream()
        .min(Comparator.comparingInt(ConstraintViolations::size))
        .orElseThrow();
```

In JSON, `violations.details()` returns a `ViolationDetail.NoAlternativeMatched`, whose `alternatives` holds the details of each alternative. Any other detail is a `ViolationDetail.Simple`.

A discriminated union reports the violations of the selected alternative directly, under the names of its properties. An absent or unknown discriminator is a single violation on the union, not a list of alternatives.
