# 0.19.0 の破壊的変更

[English](BreakingChanges_0.19.0.md)

YAVI 0.19.0 には、0.18 に対して互換性のない変更があります。

* [`Validation#valueNullable()` の削除](#validationvaluenullable-の削除)

## `Validation#valueNullable()` の削除

`Validation#valueNullable()` は 0.18.0 で非推奨になり、`null` を保持する成功に対して `null` を返す `value()` が代わりとして推奨されました。このメソッドは 0.19.0 で削除されました。

### 影響を受けるユーザー

`valueNullable()` を呼んでいるコード。コンパイルできなくなり、0.18 に対してコンパイルされたコードは、再コンパイルするまで実行時に `NoSuchMethodError` で失敗します。

### 移行手順

`valueNullable()` を `value()` に置き換えます。

```java
// before: 0.19.0 ではコンパイルできない
@Nullable String value = validated.valueNullable();

// after
@Nullable String value = validated.value();
```

`value()` は `null` を保持する成功に対して `null` を返すので、ほかの変更は必要ありません。

### 関連するプルリクエスト

[#637](https://github.com/making/yavi/pull/637) が `Validation#valueNullable()` を削除します。
