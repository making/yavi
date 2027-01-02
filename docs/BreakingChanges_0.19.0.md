# Breaking changes in 0.19.0

[日本語](BreakingChanges_0.19.0.ja.md)

YAVI 0.19.0 contains the following breaking changes from 0.18.

* [`org.jspecify:jspecify` is now a compile-scope dependency](#orgjspecifyjspecify-is-now-a-compile-scope-dependency)
* [`Validation#valueNullable()` is removed](#validationvaluenullable-is-removed)
* [Kotlin 2.2 or later is required](#kotlin-22-or-later-is-required)
* [`fromMap` returns a subtype of the object input validator](#frommap-returns-a-subtype-of-the-object-input-validator)

## `org.jspecify:jspecify` is now a compile-scope dependency

YAVI declared `org.jspecify:jspecify` as `provided`, which kept it off the runtime
classpath and out of the transitive dependencies of consumers. In 0.19.0 it is a
compile-scope dependency, so it is on the runtime classpath and applications receive it
transitively.

### Who is affected

* An application that declares `org.jspecify:jspecify` itself may resolve a different
  version, depending on how its build tool resolves conflicts.
* A build that locks or checks its dependency list must update it to include
  `org.jspecify:jspecify`.

The jar contains only annotations and no code, so running code is unaffected.

### Migration

Remove the explicit `org.jspecify:jspecify` dependency to use the version that YAVI
brings, or keep it pinned if the application needs a specific version.

### Related pull request

[#632](https://github.com/making/yavi/pull/632) makes `org.jspecify:jspecify` a
compile-scope dependency.

## `Validation#valueNullable()` is removed

`Validation#valueNullable()` was deprecated in 0.18.0 in favor of `value()`, which
returns `null` for a validation that succeeded with `null`. The method is removed in
0.19.0.

### Who is affected

Code that calls `valueNullable()`. It no longer compiles, and code compiled against 0.18
fails at runtime with `NoSuchMethodError` until it is recompiled.

### Migration

Replace `valueNullable()` with `value()`.

```java
// before: does not compile with 0.19.0
@Nullable String value = validated.valueNullable();

// after
@Nullable String value = validated.value();
```

`value()` returns `null` for a success that holds `null`, so no other change is needed.

### Related pull request

[#637](https://github.com/making/yavi/pull/637) removes
`Validation#valueNullable()`.

## Kotlin 2.2 or later is required

YAVI 0.18 was compiled with Kotlin language version 2.2, which emits Kotlin metadata
version 2.0.0. YAVI 0.19.0 is compiled with Kotlin 2.5.0 and language version 2.3, which
emits metadata version 2.3.0. A Kotlin compiler can read metadata up to one minor
version newer than itself, so the Kotlin classes in YAVI 0.19.0 can only be read by a
Kotlin compiler 2.2 or later.

### Who is affected

A project that uses YAVI from Kotlin with a Kotlin compiler older than 2.2. Compilation
fails because the Kotlin classes in YAVI were compiled with an incompatible version of
Kotlin (metadata 2.3.0). Java projects are unaffected.

### Migration

Upgrade the Kotlin compiler used by the project to 2.2 or later. If the project must
stay on Kotlin 2.1 or earlier, keep using YAVI 0.18.

### Related pull request

[#614](https://github.com/making/yavi/pull/614) updates Kotlin to 2.5.0 and language
version 2.3.

## `fromMap` returns a subtype of the object input validator

In 0.19, `fromMap(f)`, `flatFromMap(f)`, `fromMap()`, `fromMapReversible(f, accessors...)`,
`flatFromMapReversible(...)` and `fromMapReversible()` of the schema builders return a
subtype of what they returned in 0.18: an `ObjectInputValidator` that also gives the
validator of typed arguments. The return types are
`ObjectInputValidator.WithArguments`, `ObjectInputValidator.WithArgumentsAndRest`,
`ObjectInputValidator.Reversible.WithArguments` or
`ObjectInputValidator.Reversible.WithArgumentsAndRest`.

### Who is affected

Code compiled against 0.18 that calls one of these methods fails at runtime with
`NoSuchMethodError` until it is recompiled.

Source code compiles unchanged: the returned values are still `ObjectInputValidator`,
`ObjectInputValidator.IgnoringUnknown`, `ObjectInputValidator.Reversible` or
`ObjectInputValidator.Reversible.IgnoringUnknown`, and they behave as before.

### Migration

Recompile. No source change is required.

### Related pull request

[#642](https://github.com/making/yavi/pull/642) adds the validator of typed arguments to
the validator returned by `fromMap` and its variants.
