# Breaking changes in 0.19.0

[日本語](BreakingChanges_0.19.0.ja.md)

YAVI 0.19.0 contains the following breaking changes from 0.18.

* [`Validation#valueNullable()` is removed](#validationvaluenullable-is-removed)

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
