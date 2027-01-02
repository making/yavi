# 0.19.0 の破壊的変更

[English](BreakingChanges_0.19.0.md)

YAVI 0.19.0 には、0.18 に対して互換性のない変更があります。

* [`org.jspecify:jspecify` が compile スコープの依存になった](#orgjspecifyjspecify-が-compile-スコープの依存になった)
* [`Validation#valueNullable()` の削除](#validationvaluenullable-の削除)
* [Kotlin 2.2 以降が必要になった](#kotlin-22-以降が必要になった)
* [`fromMap` がオブジェクト入力バリデータのサブタイプを返すようになった](#frommap-がオブジェクト入力バリデータのサブタイプを返すようになった)

## `org.jspecify:jspecify` が compile スコープの依存になった

YAVI は `org.jspecify:jspecify` を `provided` で宣言しており、実行時クラスパスにも消費側の推移的依存にも含まれていませんでした。0.19.0 では compile スコープの依存になり、実行時クラスパスに含まれ、アプリケーションに推移的に渡されます。

### 影響を受けるユーザー

* `org.jspecify:jspecify` を自身で宣言しているアプリケーションは、ビルドツールの競合解決に応じて別のバージョンが解決されることがあります。
* 依存関係をロックまたは検査しているビルドは、`org.jspecify:jspecify` を含めるよう更新する必要があります。

jar にはアノテーションだけが含まれコードがないため、実行時の動作は変わりません。

### 移行手順

YAVI が推移的に渡すバージョンを使う場合は、明示的な `org.jspecify:jspecify` の依存を削除します。特定のバージョンが必要な場合は、宣言を残してバージョンを固定します。

### 関連するプルリクエスト

[#632](https://github.com/making/yavi/pull/632) が `org.jspecify:jspecify` を compile スコープの依存にします。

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

## Kotlin 2.2 以降が必要になった

YAVI 0.18 は Kotlin の言語バージョン 2.2 でコンパイルされており、Kotlin のメタデータバージョン 2.0.0 を出力していました。YAVI 0.19.0 は Kotlin 2.5.0 と言語バージョン 2.3 でコンパイルされ、メタデータバージョン 2.3.0 を出力します。Kotlin コンパイラが読めるメタデータは自分自身より 1 マイナーバージョン先までなので、YAVI 0.19.0 の Kotlin クラスは Kotlin 2.2 以降のコンパイラでしか読めません。

### 影響を受けるユーザー

Kotlin 2.1 以前のコンパイラで Kotlin から YAVI を使っているプロジェクト。YAVI の Kotlin クラスが互換性のないバージョンの Kotlin (メタデータ 2.3.0) でコンパイルされているため、コンパイルに失敗します。Java のプロジェクトは影響を受けません。

### 移行手順

プロジェクトで使う Kotlin コンパイラを 2.2 以降に上げます。Kotlin 2.1 以前に留める必要がある場合は、YAVI 0.18 を使い続けます。

### 関連するプルリクエスト

[#614](https://github.com/making/yavi/pull/614) が Kotlin を 2.5.0、言語バージョンを 2.3 に更新します。

## `fromMap` がオブジェクト入力バリデータのサブタイプを返すようになった

0.19 では、スキーマビルダーの `fromMap(f)`、`flatFromMap(f)`、`fromMap()`、`fromMapReversible(f, accessors...)`、`flatFromMapReversible(...)`、`fromMapReversible()` が、0.18 で返していた型のサブタイプを返します。型付き引数のバリデータも取得できる `ObjectInputValidator` で、戻り値の型は `ObjectInputValidator.WithArguments`、`ObjectInputValidator.WithArgumentsAndRest`、`ObjectInputValidator.Reversible.WithArguments`、`ObjectInputValidator.Reversible.WithArgumentsAndRest` のいずれかです。

### 影響を受けるユーザー

0.18 に対してコンパイルされたコードでこれらのメソッドを呼んでいると、再コンパイルするまで実行時に `NoSuchMethodError` で失敗します。

ソースコードはそのままコンパイルできます。戻り値は `ObjectInputValidator`、`ObjectInputValidator.IgnoringUnknown`、`ObjectInputValidator.Reversible`、`ObjectInputValidator.Reversible.IgnoringUnknown` のままで、動作も変わりません。

### 移行手順

再コンパイルします。ソースの変更は必要ありません。

### 関連するプルリクエスト

[#642](https://github.com/making/yavi/pull/642) が `fromMap` とその変種が返すバリデータに型付き引数のバリデータを加えます。
