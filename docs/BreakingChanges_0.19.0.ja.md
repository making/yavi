# 0.19.0 の破壊的変更

[English](BreakingChanges_0.19.0.md)

YAVI 0.19.0 には、0.18 に対して互換性のない変更があります。

* [`Validation#valueNullable()` の削除](#validationvaluenullable-の削除)
* [`org.jspecify:jspecify` が compile スコープの依存になった](#orgjspecifyjspecify-が-compile-スコープの依存になった)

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

## `org.jspecify:jspecify` が compile スコープの依存になった

YAVI は `org.jspecify:jspecify` を `provided` で宣言しており、実行時クラスパスにも消費側の推移的依存にも含まれていませんでした。0.19.0 では compile スコープの依存になり、実行時クラスパスに含まれ、アプリケーションに推移的に渡されます。モジュール記述子は `requires static org.jspecify` から `requires transitive org.jspecify` に変わります。

### 影響を受けるユーザー

* 推移的な依存を除外しているアプリケーションやモジュール、`jlink` イメージにモジュールを明示的に列挙しているアプリケーションは、`org.jspecify` を含める必要があります。含めない場合、`am.ik.yavi` が `org.jspecify` を要求するため、モジュラーアプリケーションは起動時に失敗します。
* `org.jspecify:jspecify` を自身で宣言しているアプリケーションは、ビルドツールの競合解決に応じて別のバージョンが解決されることがあります。
* `@Nullable` や `@NullMarked` を使うコードは `org.jspecify:jspecify` や `requires org.jspecify` を追加する必要がなくなりました。宣言したままのモジュールも引き続きコンパイルできます。

jar にはアノテーションだけが含まれコードがないため、実行時の動作は変わりません。

### 移行手順

YAVI が推移的に渡すバージョンを使う場合は、明示的な `org.jspecify:jspecify` の依存を削除します。モジュールを明示的に列挙するモジュラーアプリケーションでは、モジュールパスまたは `jlink` イメージに `org.jspecify` を追加します。`requires org.jspecify` は不要です。

```java
module com.example {

    requires am.ik.yavi;
}
```

### 関連するプルリクエスト

[#632](https://github.com/making/yavi/pull/632) が `org.jspecify:jspecify` を compile スコープの依存にします。
