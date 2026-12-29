# Breaking changes in 0.19.0

[日本語](BreakingChanges_0.19.0.ja.md)

YAVI 0.19.0 contains the following breaking changes from 0.18.

* [`Validation#valueNullable()` is removed](#validationvaluenullable-is-removed)
* [`org.jspecify:jspecify` is now a compile-scope dependency](#orgjspecifyjspecify-is-now-a-compile-scope-dependency)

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

## `org.jspecify:jspecify` is now a compile-scope dependency

YAVI declared `org.jspecify:jspecify` as `provided`, which kept it off the runtime
classpath and out of the transitive dependencies of consumers. In 0.19.0 it is a
compile-scope dependency, so it is on the runtime classpath and applications receive it
transitively. The module descriptor changes from `requires static org.jspecify` to
`requires transitive org.jspecify`.

### Who is affected

* An application or module that excludes transitive dependencies, or that lists modules
  explicitly for a `jlink` image, must include `org.jspecify`. Without it, a modular
  application fails at startup because `am.ik.yavi` requires `org.jspecify`.
* An application that declares `org.jspecify:jspecify` itself may resolve a different
  version, depending on how its build tool resolves conflicts.
* Code that uses `@Nullable` or `@NullMarked` no longer needs to add
  `org.jspecify:jspecify` or `requires org.jspecify`. A module that still declares it
  keeps compiling.

The jar contains only annotations and no code, so running code is unaffected.

### Migration

Remove the explicit `org.jspecify:jspecify` dependency to use the version that YAVI
brings. For a modular application that lists modules explicitly, add `org.jspecify` to
the module path or to the `jlink` image. `requires org.jspecify` is no longer needed:

```java
module com.example {

    requires am.ik.yavi;
}
```

### Related pull request

[#632](https://github.com/making/yavi/pull/632) makes `org.jspecify:jspecify` a
compile-scope dependency.
