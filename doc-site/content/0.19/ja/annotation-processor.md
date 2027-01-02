# アノテーションプロセッサ

アノテーションプロセッサは、`am.ik.yavi.meta.ConstraintTarget` または `am.ik.yavi.meta.ConstraintArguments` を付けた型のメンバーのメタクラス、または `am.ik.yavi.meta.ConstraintTargets` を付けた型の getter のメタクラスを生成します。メタ定数はプロパティに名前を付け、`Function` で読み取るため、バリデータは名前の文字列リテラルを使いません。

## アノテーションプロセッサの有効化

プロセッサは `yavi` アーティファクトに含まれています。JDK 21 以前では `mvn clean compile` がコンパイルクラスパス上で自動的に見つけます。JDK 23 以降はクラスパス上のアノテーションプロセッサを暗黙に実行しないため、明示的に宣言します。

```xml
<plugin>
    <groupId>org.apache.maven.plugins</groupId>
    <artifactId>maven-compiler-plugin</artifactId>
    <configuration>
        <annotationProcessorPaths>
            <path>
                <groupId>am.ik.yavi</groupId>
                <artifactId>yavi</artifactId>
                <version>{{yavi_release}}</version>
            </path>
        </annotationProcessorPaths>
    </configuration>
</plugin>
```

`@ConstraintTarget`、`@ConstraintTargets`、`@ConstraintArguments` の保持はソースのみであるため、実行時には存在しません。

## 対象へのアノテーション

`@ConstraintTarget` は getter またはコンストラクタ引数に付けます。プロセッサは型 `UserForm` に対して `_UserFormMeta` を生成し、アノテーションを付けたメンバーごとに定数を作成します。

```java
public class UserForm {

    private String name;

    private Integer age;

    @ConstraintTarget
    public String getName() {
        return name;
    }

    @ConstraintTarget
    public Integer getAge() {
        return age;
    }

}
```

定数は `ValidatorBuilder#constraint` に渡します。

```java
Validator<UserForm> validator = ValidatorBuilder.<UserForm>of()
        .constraint(_UserFormMeta.NAME, c -> c.notBlank())
        .constraint(_UserFormMeta.AGE, c -> c.greaterThan(0))
        .build();
```

コンストラクタ引数では、`@ConstraintTarget(getter = false)` は引数と同じ名前のメソッドを使います。レコードに適しています。`@ConstraintTarget(field = true)` はフィールドを直接読み取ります。フィールドは、同じパッケージにある生成クラスからアクセスできる必要があります。

```java
public record UserForm(@ConstraintTarget(getter = false) String name,
        @ConstraintTarget(getter = false) Integer age) {
}
```

## 型へのアノテーション

型に `@ConstraintTargets` を付けると、宣言された getter から見つけたプロパティごとに定数を生成します。getter ごとにアノテーションを付ける必要はありません。プロパティは `getX()` または `isX()`（プリミティブ `boolean`）のメソッド、または宣言されたフィールドと同じ名前のメソッド（レコードのアクセサや fluent な getter）から見つけます。スーパータイプから継承したプロパティは含まれません。同じ名前のプロパティを `@ConstraintTarget` で注釈したメンバーがある場合は、その指定が優先されます。

```java
@ConstraintTargets
public class UserForm {

    private final String name;

    private final boolean active;

    public UserForm(String name, boolean active) {
        this.name = name;
        this.active = active;
    }

    public String getName() {
        return name;
    }

    public boolean isActive() {
        return active;
    }

}
```

プロセッサは `_UserFormMeta.NAME` と `_UserFormMeta.ACTIVE` を生成します。レコードのアクセサはレコードコンポーネントと同じ名前なので、レコードも対象になります。

```java
@ConstraintTargets
public record UserForm(String name, int age) {
}
```

Lombok の `@Value` など別のアノテーションプロセッサが生成する getter は、YAVI のプロセッサが実行する時点で存在している必要があります。`annotationProcessorPaths` では、そのプロセッサを YAVI より先に書きます。

```xml
<annotationProcessorPaths>
    <path>
        <groupId>org.projectlombok</groupId>
        <artifactId>lombok</artifactId>
        <version>...</version>
    </path>
    <path>
        <groupId>am.ik.yavi</groupId>
        <artifactId>yavi</artifactId>
        <version>{{yavi_release}}</version>
    </path>
</annotationProcessorPaths>
```

## 引数へのアノテーション

`@ConstraintArguments` はコンストラクタまたはメソッドに付けます。`User` のコンストラクタは `_UserArgumentsMeta` を生成し、`UserService` のメソッド `createUser` は、レシーバを最初の引数とする `_UserServiceCreateUserArgumentsMeta` を生成します。

```java
public class User {

    @ConstraintArguments
    public User(String name, String email, int age) {
        // ...
    }

}
```

定数は `ArgumentsValidatorBuilder#of` のビルダーに渡します。

```java
Arguments3Validator<String, String, Integer, User> validator = ArgumentsValidatorBuilder
        .of(User::new)
        .builder(b -> b.constraint(_UserArgumentsMeta.NAME, c -> c.notBlank())
                .constraint(_UserArgumentsMeta.EMAIL, c -> c.notBlank().email())
                .constraint(_UserArgumentsMeta.AGE, c -> c.greaterThan(0)))
        .build();
```

メソッドの場合は、レシーバが最初の引数として検証されます。

```java
Arguments4Validator<UserService, String, String, Integer, User> validator = ArgumentsValidatorBuilder
        .of(UserService::createUser)
        .builder(b -> b.constraint(_UserServiceCreateUserArgumentsMeta.USERSERVICE, c -> c.notNull())
                .constraint(_UserServiceCreateUserArgumentsMeta.NAME, c -> c.notBlank())
                .constraint(_UserServiceCreateUserArgumentsMeta.EMAIL, c -> c.notBlank().email())
                .constraint(_UserServiceCreateUserArgumentsMeta.AGE, c -> c.greaterThan(0)))
        .build();
```

## 対応するメタ型

プロセッサは、アノテーションを付けたメンバーの宣言型のメタを生成します。`am.ik.yavi.meta` には次のメタ型があります。

* `StringConstraintMeta`
* `BooleanConstraintMeta`、`CharacterConstraintMeta`、`ByteConstraintMeta`、`ShortConstraintMeta`、`IntegerConstraintMeta`、`LongConstraintMeta`、`FloatConstraintMeta`、`DoubleConstraintMeta`
* `BigIntegerConstraintMeta`、`BigDecimalConstraintMeta`
* `ObjectConstraintMeta`
* `LocalDateConstraintMeta`、`LocalTimeConstraintMeta`、`LocalDateTimeConstraintMeta`、`OffsetDateTimeConstraintMeta`、`InstantConstraintMeta`、`YearConstraintMeta`、`YearMonthConstraintMeta`、`ZonedDateTimeConstraintMeta`

enum の対象は `ObjectConstraintMeta` を使います。

生成した定数は、合成したときに最も役立ちます。入れ子のプロパティに対する規則を、手書きの名前ではなく両方の型の型付き定数で書けるため、違反のパスがプロパティの構造に従います。メタ定数は `ConstraintMeta` を実装し、`ConstraintMeta` にはルートのオブジェクトからプロパティまでのプロパティ名の一覧を返す `names()` があります。`ObjectConstraintMeta` は入れ子のプロパティのメタと `andThen` で合成でき、型付きの `PropertyPath`（`StringPropertyPath`、`IntegerPropertyPath`、...、`ObjectPropertyPath`）を返します。これは対応するメタを受け取る場所ならどこでも使えます。たとえば `ValidatorBuilder` の `constraint(...)` と `nest(...)`、`ValueValidator` の `focus(...)`、プロパティビューの `including`/`excluding` です。[合成したプロパティパス](using-yavi.md#composed-property-paths) を参照してください。

```java
StringPropertyPath<Order> city = _OrderMeta.ADDRESS.andThen(_AddressMeta.CITY);
```

## 0.19 の変更

* `@ConstraintTargets` は型の getter ごとにメタ定数を生成します。
* `ConstraintMeta` に `names()` が加わり、`ObjectConstraintMeta` は `andThen` でもう 1 つのメタと合成して `PropertyPath` を返します。

## 0.18 の変更

* 生成コードは API と同様に JSpecify (`@org.jspecify.annotations.Nullable`) でアノテーションされます。生成ソースをそのアノテーションに対してコンパイルする場合は、`org.jspecify:jspecify` を依存関係に追加してください。
* `Arguments1` から `Arguments16` はレコードで、メソッドの生成メタは上記のようにレシーバのコンテナを参照します。
* `annotationProcessorPaths` には、プロジェクトに合う YAVI のバージョンを指定します。例はこのドキュメントのバージョンに従います。
