# 0.18.3 の破壊的変更

[English](BreakingChanges_0.18.3.md)

YAVI 0.18.3 には、0.18.2 に対してソース互換性のない変更があります。バイナリ互換性は保たれているので、0.18.2 に対してコンパイルされたコードは、再コンパイルするまで 0.18.3 でも動作します。

* [lift した、または組み立てたコレクション・マップのバリデータの入力型](#lift-したまたは組み立てたコレクションマップのバリデータの入力型)

## lift した、または組み立てたコレクション・マップのバリデータの入力型

`liftCollection`、`liftList`、`liftSet`、`liftMap` の各メソッドと、`Yavi._list`、`Yavi._map`、`ListValidatorBuilder`、`MapValidatorBuilder` が組み立てるリスト・マップのバリデータは、`null` の要素や値を持つコレクションやマップを受け付けるようになりました。入力型は `Iterable<? extends T>` から `Iterable<? extends @Nullable T>` に、`Map<String, ? extends T>` から `Map<String, ? extends @Nullable T>` になります。arguments ビルダーの `_list` や `_map` で追加した型付きの引数は、`List<? extends @Nullable E>` または `Map<String, ? extends @Nullable V>` になります。

### 影響を受けるユーザー

NullAway や Kotlin の strict JSpecify モードで検査していて、変数・引数・戻り値の型に古い型を明示しているコード。

```java
ValueValidator<Iterable<? extends String>, List<String>> tags = tagValidator.liftList();
ValueValidator<Map<String, ? extends BigDecimal>, Map<String, BigDecimal>> prices = Yavi._map(valueValidator,
        constraints);
```

型使用注釈は javac では無視されるため、検査していなければこのコードはコンパイルできます。これらのメソッドを古い型でオーバーライドしているクラスは、検査ツールから型引数の nullability の不一致として報告されることがあります。

### 移行手順

宣言している型の要素または値に `@Nullable` を追加するか、`var` を使います。

```java
// before: NullAway と Kotlin の strict JSpecify モードではコンパイルできない
ValueValidator<Iterable<? extends String>, List<String>> tags = tagValidator.liftList();
ValueValidator<Map<String, ? extends BigDecimal>, Map<String, BigDecimal>> prices = Yavi._map(valueValidator,
        constraints);

// after
ValueValidator<Iterable<? extends @Nullable String>, List<String>> tags = tagValidator.liftList();
ValueValidator<Map<String, ? extends @Nullable BigDecimal>, Map<String, BigDecimal>> prices = Yavi._map(
        valueValidator, constraints);
```

`tagValidator.liftList().validate(tags)` のようにその場で検証する呼び出しは影響を受けません。

### 関連するプルリクエスト

[#620](https://github.com/making/yavi/pull/620) が、lift した、または組み立てたコレクション・マップのバリデータで `null` の要素や値を受け付けるようにします。[#613](https://github.com/making/yavi/pull/613) が `forEach` で `null` 要素を含むコレクションを受け付けるようにし、[#615](https://github.com/making/yavi/pull/615)、[#617](https://github.com/making/yavi/pull/617)、[#619](https://github.com/making/yavi/pull/619) が `null` の要素や値をコンテナの制約に広げました。
