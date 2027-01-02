# 0.19.0 の新機能

[English](NewFeatures_0.19.0.md)

YAVI 0.19.0 では、型レベルの制約メタデータとメタデータで名前を付けるスキーマの
プロパティが加わり、続いて `ConstraintMeta` に対する合成可能で型付きの読み取り専用
プロパティパス、合成可能な可逆バリデータ、型による検証の振り分け、Map とリストへの
部分フォーカスが加わりました。

* [型レベルの `@ConstraintTargets`](#型レベルの-constrainttargets)
* [スキーマ API での制約メタデータ](#スキーマ-api-での制約メタデータ)
* [合成可能なプロパティパス](#合成可能なプロパティパス)
* [合成可能な可逆バリデータ](#合成可能な可逆バリデータ)
* [型による検証の振り分け](#型による検証の振り分け)
* [Map とリストへの部分フォーカス](#map-とリストへの部分フォーカス)

## 型レベルの `@ConstraintTargets`

[PR #634](https://github.com/making/yavi/pull/634) で、アノテーションプロセッサ用の
型レベルのアノテーション `am.ik.yavi.meta.ConstraintTargets` が加わりました。
`@ConstraintTargets` を付けた型には、宣言された getter（`getX()`、プリミティブな
`boolean` なら `isX()`）または宣言されたフィールドと同じ名前のメソッド（レコードの
アクセサや流れるような getter）から見つけたプロパティごとに 1 つの定数を持つ `_FooMeta`
が生成され、getter ごとにアノテーションを付ける必要はありません。同じ名前のプロパティで
見つけたものより、`@ConstraintTarget` を付けたメンバーが優先されます。

```java
@ConstraintTargets
public record UserForm(String name, int age) {}
// generates _UserFormMeta.NAME and _UserFormMeta.AGE
```

生成された定数は、制約やスキーマのメソッドが受け取る `ConstraintMeta` です。見つけられる
プロパティがない型はコンパイル時に報告され、Lombok のように別のアノテーションプロセッサが
getter を生成する場合は、プロセッサの順序についてのヒントが示されます。

## スキーマ API での制約メタデータ

[PR #635](https://github.com/making/yavi/pull/635) で、`Yavi.schema()` と
`Yavi.reversibleSchema()` に `_property(meta, validator)` が、`DynamicSchema` と
`ReversibleDynamicSchema` に `property(meta, validator)` が加わりました。アノテーション
プロセッサが生成した `ConstraintMeta` でプロパティに名前を付けられ、メタデータの型は
検証済みの型とコンパイル時に照合されるため、一致しない場合はコンパイルできません。
`null` を受け入れるバリデータと可逆バリデータ用のオーバーロードもあります。

```java
ObjectInputValidator<Signup> signupValidator = Yavi.schema()
        ._property(_SignupMeta.EMAIL, Yavi._string(c -> c.notBlank().email()))
        ._property(_SignupMeta.AGE, Yavi._integer(c -> c.greaterThanOrEqual(0)))
        .fromMap(Signup::new);
```

プロパティ名は `meta.name()` から取られます。

## 合成可能なプロパティパス

合成したパスがなければ、深いプロパティに対する規則は getter の隣にプロパティ名を文字列で
繰り返し書き、その規則の違反のパスはプロパティの構造ではなく 1 段落ちの
（`Property("address.city")`）になります。`ConstraintMeta` の定数を合成すると、getter、
名前、パスを一度だけ定義できます。

`ConstraintMeta` に `names()` が加わりました。ルートのオブジェクトからプロパティまでの
プロパティ名の一覧です。`ObjectConstraintMeta` は `andThen` でもう 1 つのメタと合成でき、
`PropertyPath` を返します。対応する `XxxConstraintMeta` を受け取る場所ならどこでも使える
型付きのパスです。生成されるメタクラスは変更なく動作します。

```java
StringPropertyPath<Address> countryName = _AddressMeta.COUNTRY.andThen(_Address_CountryMeta.NAME);
countryName.name();  // "country.name"
countryName.names(); // [country, name]
```

`ValidatorBuilder` はこのパスの名前を使います。フラットな名前はビルダーの
`messageKeySeparator` で連結され、メッセージ引数 `{0}` として渡されます。違反の構造化パスは
名前ごとに 1 つの `PathSegment.Property` を持ち、JSON Pointer は `/country/name` になります。
ルートまたは途中の値が `null` の場合は `null` として検証されます。

```java
Validator<Address> validator = ValidatorBuilder.<Address>of()
        .constraint(_AddressMeta.COUNTRY.andThen(_Address_CountryMeta.NAME), c -> c.notBlank())
        .build();
// a violation: name "country.name", path [Property("country"), Property("name")]
```

`nest(composedPath, validator)` と `nestIfPresent(composedPath, validator)` は、ネストした
違反の前に合成したパスを付けます。`ValueValidator.focus(meta)` は、1 つの値のバリデータを
複数のオブジェクトのプロパティに再利用するためのものです。規則は一度だけ書き、各プロパティには
そのプロパティを所有する型のバリデータができます。成功すれば検証済みのプロパティの値を返し、
失敗すれば違反をそのプロパティの下に、合成したパスを渡した場合はそのパスの下に報告します。

```java
StringValidator<String> postcode = Yavi._string(c -> c.notBlank().pattern("[0-9]{3}-[0-9]{4}"));

ValueValidator<Order, String> shippingPostcode = postcode.focus(_OrderMeta.SHIPPING_POSTCODE);
ValueValidator<Order, String> billingPostcode = postcode.focus(_OrderMeta.BILLING_POSTCODE);
ValueValidator<Address, String> addressPostcode = postcode.focus(_AddressMeta.POSTCODE);

shippingPostcode.validate(order).errors().get(0).path(); // [Property("shippingPostcode")]
billingPostcode.validate(order).errors().get(0).path();  // [Property("billingPostcode")]
```

郵便番号の規則は一度だけ定義し、`Order` の 2 つのプロパティと `Address` のプロパティに
届きます。`postcode` を変更すればすべてに反映されます。

`PropertyView`、`ObjectInputValidator.Reversible`、`DiscriminatedUnionValidator.Reversible`
の `including` と `excluding` は、制約メタまたは合成したパスを受け取り、それが指すプロパティを
書いたり除外したりします。

スキーマのプロパティは入力の Map のフラットなキーです。そのため `Yavi.schema()` と
`Yavi.reversibleSchema()` の `_property` は、合成したパスを `IllegalArgumentException` で
拒否します。入力を `_object(...)` でネストし、そのバリデータの中でネストしたプロパティを
検証してください。

* `focus` は入力の型を変えるため、`description()` は `ValueDescription.Unknown` になり、
  `readingWith(...)` は `compose(Function)` と同じく `UnsupportedOperationException` を
  投げます。
* `ConstraintMeta.names()` の既定値は `[name()]` なので、既存の実装はそのまま動作します。

## 合成可能な可逆バリデータ

可逆スキーマは、書き戻すすべてのバリデータの逆変換を必要とします。2 つの可逆バリデータを
繋ぐと逆変換が失われていました。また、変換の逆関数を `map` のたびに繰り返し書く必要が
ありました。`Iso` は変換を一度だけ記述し、`andThen` は逆方向の手順を前方向の手順とともに
合成します。

`ReversibleValueValidator` は逆変換を保ったまま合成できます。`andThen` はもう 1 つの
`ReversibleValueValidator` を取り、2 つ目のバリデータ、次に 1 つ目のバリデータの順に逆へ
たどります。通常の `ValueValidator` を渡した場合は、これまでどおり継承された `andThen` が
選ばれ、通常の `ValueValidator` を返します。`compose(Iso)` は双方向の変換で入力の型を変え、
`map(Iso)` は生成される値を変換します。新しい `am.ik.yavi.fn.Iso` 型で変換を一度だけ記述し、
`andThen` で合成し、`reverse()` で逆方向にできます。

```java
record Email(String value) {}
Iso<String, Email> emailIso = Iso.of(Email::new, Email::value);

ReversibleValueValidator<String, Email> emailValidator = Yavi._string("email", c -> c.trim().notBlank().email())
        .map(emailIso);
ReversibleValueValidator<Email, String> emailText = Yavi._string("email", c -> c.trim().notBlank().email())
        .compose(emailIso.reverse());
emailText.reverse("taro@example.com"); // Email[value=taro@example.com]

// chain a second reversible validator
ReversibleValueValidator<String, Email> chained = emailValidator
        .andThen(Yavi._object(Email.class).constraintOnTarget(email -> !email.value().isBlank(), "email",
                ViolationMessage.of("email", "\"{0}\" must not be blank")));

// the composed validator is accepted where a reversible validator is required
record Contact(Email email) {}
ObjectInputValidator.Reversible<Contact> contactValidator = Yavi.reversibleSchema()
        ._string(chained)
        .fromMapReversible(Contact::new, Contact::email);
contactValidator.toMap(new Contact(new Email("taro@example.com"))); // {email=taro@example.com}
```

* `compose(Iso)` は入力の型を変えるため、`description()` は `ValueDescription.Unknown` になり、
  `readingWith(...)` は `compose(Function)` と同じく `UnsupportedOperationException` を
  投げます。
* 可逆な `anyOf` はありません。値はどの代替が生成したかを示さないためです。
* ほかの組み合わせ（`named`、`prefixed`、`describedAs`、`preprocess`、`formattingWith`、
  `constraintOnTarget`、`optional`、`nullable`、`defaultValue`、`recover`、`recoverWith`、
  `lift*` メソッド、`lazy`、`recursive`）は、合成したバリデータの逆変換を保ちます。

## 型による検証の振り分け

sealed インタフェースのバリアントは、オブジェクトとして既に存在する場合は判別子のキーを
持ちません。`DiscriminatedUnionValidator` は Map のキーを読み、`anyOf` はすべての代替案を
試します。型スイッチは実行時の型で振り分けるため、実際のバリアントのケースだけが値を
検証します。

実行時の型が複数のサブタイプのいずれかであるような型付きの値、たとえば Java の
`sealed interface` の実装は、型スイッチで検証します。`ValueValidator.switchOn()` は不変な
`TypeSwitchValidator` を返します。入力がインスタンスである最初のケースを適用し、検証済みの
値をそのまま返します。

```java
sealed interface Payment permits Card, Transfer {}
record Card(String number) implements Payment {}
record Transfer(String accountNumber) implements Payment {}

ValueValidator<Payment, Payment> validator = ValueValidator.<Payment>switchOn()
        .caseOf(Card.class, cardValidator)
        .caseOf(Transfer.class, transferValidator);
```

`null` の入力は `object.notNull` で報告され、どのケースにも一致しない入力は `object.oneOf`
で報告されます。その引数にはケース型の単純名が順にリストされます。選ばれたケースは違反、
名前、パス、代替をそのまま保持します。スイッチは入力を、ケースの記述の
`ValueDescription.AnyOf` を包んだ `ValueDescription.NotNull` として記述します。可逆ではありません。

`ValidatorBuilder.caseOf` は、対象オブジェクト自体の 1 つのバリアントに対する制約を追加します。
検証時に、対象がその型のインスタンスである場合にだけ適用され、違反はバリデータが
フェイルファストでない限りほかの制約とともに蓄積されます。

```java
Validator<Payment> validator = ValidatorBuilder.<Payment>of()
        .caseOf(Card.class, b -> b._string(Card::number, "number", c -> c.notBlank().pattern("[0-9]{16}")))
        .caseOf(Transfer.class, b -> b._string(Transfer::accountNumber, "accountNumber", c -> c.notBlank()))
        .build();
```

* `TypeSwitchValidator` は型付きの値を受け取るため、`readingWith(...)` と `untyped()` は
  `UnsupportedOperationException` を投げます。判別子で選択される型なしの入力には
  `DiscriminatedUnionValidator` を使ってください。
* 標準の組み合わせ（`named`、`prefixed`、`andThen`、`map`、`optional`、`nullable`、
  `lift*` メソッド、...）はスイッチにも使えます。

## Map とリストへの部分フォーカス

`liftMap` と `liftList` はコンテナのすべてのエントリに 1 つの規則を適用します。規則が 1 つの
キーや 1 つのインデックスに関わる場合、`at(key)` と `index(i)` は存在する場合にだけその
エントリを検証し、違反をキーまたはインデックスの下に配置します。

`at(key)` は Map の 1 つの値に、`index(index)` はリストの 1 つの要素に、省略可能な
（部分的な）フォーカスとして焦点を当てます。フォーカスされた値は存在する場合にだけ検証され、
存在しない場合はバリデータが `Presence.absent()` で成功します。`Presence` はエントリまたは
要素の不在と、存在する `null` を区別し、違反はキーまたはインデックスの下に配置されます。

```java
StringValidator<String> email = Yavi._string("email", c -> c.notBlank().email());
ValueValidator<Map<String, ? extends @Nullable String>, Presence<String>> admin = email.at("admin");
ValueValidator<List<? extends @Nullable String>, Presence<String>> third = email.index(2);

admin.validated(Map.of("admin", "taro@example.com")); // Presence.of("taro@example.com")
admin.validated(Map.of()); // Presence.absent()
admin.validate(Map.of("admin", " ")).errors().get(0).name(); // "admin.email"
admin.validate(Map.of("admin", " ")).errors().get(0).path(); // [Property("admin"), Property("email")]

third.validated(List.of("a@example.com", "b@example.com", "c@example.com")); // Presence.of("c@example.com")
third.validated(List.of("a@example.com")); // Presence.absent()
third.validate(List.of("a@example.com", "b@example.com", " ")).errors().get(0).name(); // "[2].email"
third.validate(List.of("a@example.com", "b@example.com", " ")).errors().get(0).path(); // [Index(2), Property("email")]
```

`readingWith(...)`（または `untyped()`）で読み取った型なしのオブジェクトノードや配列も同じ
ようにフォーカスされます。`readingWith(...)` はオブジェクトでも配列でもないノードを
`object.type` で報告します。

```java
ValueValidator<Object, Presence<String>> untyped = Yavi._string("email", c -> c.notBlank().email())
        .index(2)
        .untyped();
untyped.validated(List.of("a@example.com", "b@example.com", "c@example.com")); // Presence.of("c@example.com")
untyped.validated(List.of("a@example.com")); // Presence.absent()
untyped.validate(List.of("a@example.com", "b@example.com", " ")).errors().get(0).name(); // "[2].email"
```

* `at` は違反の前にキーを付け（`admin.email`、パスは
  `[Property("admin"), Property("email")]`）、`index` はインデックスを付けます
  （`[2].email`、パスは `[Index(2), Property("email")]`）。
* `null` の Map やリストは空として扱われ、`Presence.absent()` で成功します。
  存在する `null` は `null` として検証され、バリデータが `null` を受け入れる場合
  （`nullable()`）は `Presence.presentNull()` として受け入れられます。
* `at` の記述はフォーカスされたプロパティだけを持つ省略可能なオブジェクトで、`index` の
  記述は要素が記述されていない配列です。
* どちらも可逆性は保ちません。フォーカスはコンテナ全体を再構築できないためです。
* `named`、`prefixed`、`formattingWith`、`preprocess` などの組み合わせは、どちらにも使えます。
