# 0.18.2 の破壊的変更

[English](BreakingChanges_0.18.2.md)

YAVI 0.18.2 には、0.18.1 に対してソース互換性のない変更があります。バイナリ互換性は保たれているので、0.18.1 に対してコンパイルされたコードは、再コンパイルするまで 0.18.2 でも動作します。

* [`ValidatorBuilder` のコレクション向け `forEach` をオーバーライドするサブクラス](#validatorbuilder-のコレクション向け-foreach-をオーバーライドするサブクラス)
* [`MapConstraint` と `ObjectArrayConstraint` の述語](#mapconstraint-と-objectarrayconstraint-の述語)

## `ValidatorBuilder` のコレクション向け `forEach` をオーバーライドするサブクラス

`forEach` と `forEachIfPresent` は、`null` 要素を含むコレクションを受け付けるようになりました。protected な `forEach(ToCollection, String, ValidatorBuilderConverter, NullAs)` の `L` の境界は、`Collection<E>` から `Collection<? extends @Nullable E>` になりました。

### 影響を受けるユーザー

このメソッドをオーバーライドする `ValidatorBuilder` のサブクラス。サブクラスのメソッドは erasure が同じで境界だけが古いため、もはやオーバーライドではなくなり、コンパイラは名前の衝突（name clash）を報告します。

### 移行手順

境界に `? extends @Nullable` を追加します。

```java
// before: 0.18.2 ではコンパイルできない
@Override
protected <L extends Collection<E>, E> ValidatorBuilder<T> forEach(
        ToCollection<T, L, E> toCollection, String name, ValidatorBuilderConverter<E> converter, NullAs nullAs) {
    ...
}

// after
@Override
protected <L extends Collection<? extends @Nullable E>, E> ValidatorBuilder<T> forEach(
        ToCollection<T, L, E> toCollection, String name, ValidatorBuilderConverter<E> converter, NullAs nullAs) {
    ...
}
```

`CollectionValidator` と `NestedCollectionValidator` も同じ境界になります。型引数を従来どおりに書いているサブクラスはそのままコンパイルできます。

### 関連するプルリクエスト

[#613](https://github.com/making/yavi/pull/613): `forEach` が `null` 要素を含むコレクションを受け付けるようになります。

## `MapConstraint` と `ObjectArrayConstraint` の述語

`forEach` と `forEachIfPresent` は、`null` のキーや値を持つ map と、`null` 要素を持つ object 配列を受け付けるようになりました。`MapConstraint` は `Map<K, V>` ではなく `Map<? extends @Nullable K, ? extends @Nullable V>` を、`ObjectArrayConstraint` は `E[]` ではなく `@Nullable E[]` を制約するようになりました。

### 影響を受けるユーザー

* `MapConstraint` または `ObjectArrayConstraint` の `predicates()` を読み、コンテナの型を明示しているコード。たとえば `Predicate<Map<String, String>>` や `Predicate<String[]>`。
* `MapConstraint` または `ObjectArrayConstraint` のサブクラスで、古いコンテナ型で `size()` をオーバーライドしているもの。もはやオーバーライドではなくなります。

### 移行手順

map には `? extends @Nullable` を、配列には要素の型に `@Nullable` を追加します。

```java
// before: 0.18.2 ではコンパイルできない
Predicate<Map<String, String>> predicate = constraint.predicates().peekFirst().predicate();
Predicate<String[]> arrayPredicate = arrayConstraint.predicates().peekFirst().predicate();

// after
Predicate<Map<? extends String, ? extends String>> predicate = constraint.predicates().peekFirst().predicate();
Predicate<@Nullable String[]> arrayPredicate = arrayConstraint.predicates().peekFirst().predicate();
```

`notEmpty()` や `containsValue(...)` など、制約そのものの使い方は変わりません。

### 関連するプルリクエスト

[#615](https://github.com/making/yavi/pull/615): `forEach` が `null` の値を持つ map と `null` 要素を持つ object 配列を受け付けるようになります。

[#617](https://github.com/making/yavi/pull/617): `forEach` が `null` のキーを持つ map を受け付けるようになります。
