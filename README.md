## YAVI (*Y*et *A*nother *V*al*I*dation)

![YAVI Logo](https://user-images.githubusercontent.com/106908/120071055-66770380-c0c8-11eb-83f1-d7eff04bad54.png)

YAVI (pronounced jɑ-vάɪ)
is a lambda based type safe validation for Java.

### Why YAVI?

YAVI sounds as same as a Japanese slang "YABAI (ヤバイ)" that means awesome or awful depending on the context (like "Crazy").
If you use YAVI, you will surely understand that it means the former.

Since 0.18, YAVI gives Java a Zod-like way to describe and validate input. A schema written in code reads untyped input — a map, a JSON tree, request parameters or typed arguments — and either creates a typed object or reports every violation with its location.

The design principles are

* Input-first: an input is described once and the object is created only when every property is valid
* Type safety by construction: a required, nullable or optional value has a different Java type, so NullAway and the Kotlin compiler can check its use; `Validated` is sealed and a reversible validator is checked at compile time
* No reflection
* No runtime annotations
* Only one required dependency: JSpecify, whose jar contains annotations and no runtime code
* An explicit JPMS module (`am.ik.yavi`) that requires only the JSpecify module besides `java.base` and can be linked into a minimal runtime image with `jlink`
* Staged builders: a modifier that has no effect does not compile

The classic `ValidatorBuilder` API remains for an object that already exists, as with [Bean Validation](https://beanvalidation.org/), but the schema-first API is the recommended starting point.

### Getting Started

Add the dependency:

```xml
<dependency>
    <groupId>am.ik.yavi</groupId>
    <artifactId>yavi</artifactId>
    <version>0.18.4</version>
</dependency>
```

Describe the input once and let YAVI create the object only when it is valid:

```java
import java.util.Map;

import am.ik.yavi.core.Validated;
import am.ik.yavi.input.ObjectInputValidator;
import am.ik.yavi.validator.Yavi;

record Car(String manufacturer, String licensePlate, Integer seatCount) {
    static final ObjectInputValidator<Car> validator = Yavi.schema()
            ._string("manufacturer")
            ._string("licensePlate", c -> c.greaterThanOrEqual(2).lessThanOrEqual(14))
            ._integer("seatCount", c -> c.greaterThanOrEqual(2))
            .fromMap(Car::new);
}

Validated<Car> validated = Car.validator.validate(
        Map.of("manufacturer", "Morris", "licensePlate", "DD-AB-123", "seatCount", 2));
```

`validate()` returns a sealed `Validated<Car>` that holds either the `Car` (`value()`) or every accumulated `ConstraintViolations` (`errors()`). The same schema reads a map, a JSON tree and request parameters.

### Documentation

The reference documentation covers the whole API — installation, schemas, optional and default values, nesting, each input type, violations, messages, JSON Schema generation, reversible schemas and the classic `ValidatorBuilder` API:

**https://yavi.ik.am**

### Presentations

* 2021-07-01 YAVIの紹介 (Japanese) [[Deck](https://docs.google.com/presentation/d/1ZcGN7qZpZ92XD6FwdHxpxJ1duF1kqilI97zq-0JpzsA/edit?usp=sharing)] [[Recording](https://www.youtube.com/watch?v=o0-u6QSBlv8)]

### Required

* Java 21+ for YAVI 0.18 and later
* Java 8+ for YAVI 0.17 and earlier

### License

Licensed under the Apache License, Version 2.0.
