# 0.19.0 の新機能

[English](NewFeatures_0.19.0.md)

YAVI 0.19.0 では、型レベルの制約メタデータとメタデータで名前を付けるスキーマの
プロパティが加わり、続いて `ConstraintMeta` に対する合成可能で型付きの読み取り専用
プロパティパス、合成可能な可逆バリデータ、型による検証の振り分け、Map とリストへの
部分フォーカス、ObjectInputValidator から取得できる型付き引数のバリデータが加わりました。

* [型レベルの `@ConstraintTargets`](#型レベルの-constrainttargets)
* [スキーマ API での制約メタデータ](#スキーマ-api-での制約メタデータ)
* [合成可能なプロパティパス](#合成可能なプロパティパス)
* [合成可能な可逆バリデータ](#合成可能な可逆バリデータ)
* [型による検証の振り分け](#型による検証の振り分け)
* [Map とリストへの部分フォーカス](#map-とリストへの部分フォーカス)
* [ObjectInputValidator から ArgumentsNValidator を取得する](#objectinputvalidator-から-argumentsnvalidator-を取得する)

## 型レベルの `@ConstraintTargets`

[PR #634](https://github.com/making/yavi/pull/634) で、アノテーションプロセッサ用の
型レベルのアノテーション `am.ik.yavi.meta.ConstraintTargets` が加わりました。

0.19 より前は、getter ごとに `@ConstraintTarget` を付けていました。

```java
public class UserForm {

    private String name;

    private Integer age;

    @ConstraintTarget
    public String getName() { return name; }

    @ConstraintTarget
    public Integer getAge() { return age; }

}
```

0.19 では、型に `@ConstraintTargets` を一度付けるだけでプロセッサがプロパティを
見つけます。宣言された getter（`getX()`、プリミティブな `boolean` なら `isX()`）と、
宣言されたフィールドと同じ名前のメソッド（レコードのアクセサや流れるような getter）が、
getter ごとにアノテーションを付けずに見つかります。同じ名前のプロパティで見つけた
ものより、`@ConstraintTarget` を付けたメンバーが優先されます。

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
`ReversibleDynamicSchema` に `property(meta, validator)` が加わりました。

0.19 より前は、スキーマのプロパティ名は getter とは別に文字列で書いていました。

```java
ObjectInputValidator<Signup> signupValidator = Yavi.schema()
        ._string("email", c -> c.notBlank().email())
        ._integer("age", c -> c.greaterThanOrEqual(0))
        .fromMap(Signup::new);
```

0.19 では、`_property(meta, validator)` がアノテーションプロセッサの生成した
`ConstraintMeta` でプロパティに名前を付けます。メタデータの型は検証済みの型と
コンパイル時に照合されるため、一致しない場合はコンパイルできません。`null` を
受け入れるバリデータと可逆バリデータ用のオーバーロードもあります。
`property(meta, validator)` は `DynamicSchema` と `ReversibleDynamicSchema` で同じことを
します。

```java
ObjectInputValidator<Signup> signupValidator = Yavi.schema()
        ._property(_SignupMeta.EMAIL, Yavi._string(c -> c.notBlank().email()))
        ._property(_SignupMeta.AGE, Yavi._integer(c -> c.greaterThanOrEqual(0)))
        .fromMap(Signup::new);
```

プロパティ名は `meta.name()` から取られます。

## 合成可能なプロパティパス

0.19 より前は、深いプロパティに対する規則は getter の隣にプロパティ名を文字列で
繰り返し書き、その規則の違反のパスはプロパティの構造ではなく 1 段落ちの
（`Property("address.city")`）でした。

```java
Validator<Address> validator = ValidatorBuilder.<Address>of()
        .constraint(address -> address.country().name(), "country.name", c -> c.notBlank())
        .build();
// a violation: name "country.name", path [Property("country.name")], pointer /country.name
```

0.19 では、`ConstraintMeta` に `names()`（ルートのオブジェクトからプロパティまでの
プロパティ名の一覧）が加わり、`ObjectConstraintMeta` は `andThen` でもう 1 つのメタと
合成できます。合成した値は `PropertyPath` で、対応する `XxxConstraintMeta` を受け取る
場所ならどこでも使える型付きのパスです。`ValidatorBuilder` はこのパスの名前を使います。
フラットな名前はビルダーの `messageKeySeparator` で連結され、メッセージ引数 `{0}` として
渡されます。違反の構造化パスは名前ごとに 1 つの `PathSegment.Property` を持ち、JSON
Pointer は `/country/name` になります。ルートまたは途中の値が `null` の場合は `null` と
して検証されます。生成されるメタクラスは変更なく動作します。

```java
StringPropertyPath<Address> countryName = _AddressMeta.COUNTRY.andThen(_Address_CountryMeta.NAME);
countryName.name();  // "country.name"
countryName.names(); // [country, name]

Validator<Address> validator = ValidatorBuilder.<Address>of()
        .constraint(countryName, c -> c.notBlank())
        .build();
// a violation: name "country.name", path [Property("country"), Property("name")], pointer /country/name
```

`nest(composedPath, validator)` と `nestIfPresent(composedPath, validator)` は、ネストした
違反の前に合成したパスを付けます。

0.19 より前は、値のバリデータを別のオブジェクトのプロパティに再利用するには、ラムダや
`compose` から呼ぶ必要があり、プロパティの名前とパスが失われていました。

```java
StringValidator<String> postcode = Yavi._string(c -> c.notBlank().pattern("[0-9]{3}-[0-9]{4}"));
ValueValidator<Address, String> addressPostcode = postcode.compose(Address::postcode);
// a violation has no name or path of the property "postcode"
```

0.19 では、`ValueValidator.focus(meta)` が、メタまたは合成したパスが指すプロパティに
バリデータを適用します。規則は一度だけ書き、各プロパティにはそのプロパティを所有する型の
バリデータができます。成功すれば検証済みのプロパティの値を返し、失敗すれば違反をその
プロパティの下に、合成したパスを渡した場合はそのパスの下に報告します。同じ規則を複数の
プロパティや型に届けられます。

```java
StringValidator<String> postcode = Yavi._string(c -> c.notBlank().pattern("[0-9]{3}-[0-9]{4}"));

ValueValidator<Order, String> shippingPostcode = postcode.focus(_OrderMeta.SHIPPING_POSTCODE);
ValueValidator<Order, String> billingPostcode = postcode.focus(_OrderMeta.BILLING_POSTCODE);
ValueValidator<Address, String> addressPostcode = postcode.focus(_AddressMeta.POSTCODE);

shippingPostcode.validate(order).errors().get(0).path(); // [Property("shippingPostcode")]
billingPostcode.validate(order).errors().get(0).path();  // [Property("billingPostcode")]
```

0.19 より前は、ビューはプロパティを文字列のパスで指定していました。

```java
static final PropertyView<AccountUser> SUMMARY = userValidator.including("id", "name", "address.city");
```

0.19 では、`PropertyView`、`ObjectInputValidator.Reversible`、
`DiscriminatedUnionValidator.Reversible` の `including` と `excluding` が、制約メタや
合成したパスも受け取り、それが指すプロパティを書いたり除外したりします。

```java
static final PropertyView<AccountUser> SUMMARY = userValidator.including(_AccountUserMeta.ADDRESS.andThen(_AddressMeta.CITY));
```

スキーマのプロパティは入力の Map のフラットなキーです。そのため `Yavi.schema()` と
`Yavi.reversibleSchema()` の `_property` は、合成したパスを `IllegalArgumentException` で
拒否します。入力を `_object(...)` でネストし、そのバリデータの中でネストしたプロパティを
検証してください。

* `focus` は入力の型を変えるため、`description()` は `ValueDescription.Unknown` になり、
  `readingWith(...)` は `compose(Function)` と同じく `UnsupportedOperationException` を
  投げます。
* `ConstraintMeta.names()` の既定値は `[name()]` なので、既存の実装はそのまま動作します。

## 合成可能な可逆バリデータ

例では値オブジェクト `Email` を使います。

```java
record Email(String value) {}
```

可逆スキーマは、書き戻すすべてのバリデータの逆変換を必要とします。0.19 より前は、2 つの
可逆バリデータを `andThen` で繋いだり、`compose` で入力を変換したりすると通常の
`ValueValidator` になり、逆変換が失われて、連鎖全体の逆変換を書き直す必要がありました。

```java
ReversibleValueValidator<String, Email> emailValidator = Yavi._string("email", c -> c.trim().notBlank().email())
        .map(Email::new, Email::value);
ReversibleValueValidator<Email, Email> nonBlankEmail = Yavi._object(Email.class)
        .constraintOnTarget(email -> !email.value().isBlank(), "email",
                ViolationMessage.of("email", "\"{0}\" must not be blank"));

// before: the reverse is lost and has to be written by hand
ValueValidator<String, Email> chained = emailValidator.andThen(nonBlankEmail);
ReversibleValueValidator<String, Email> reversible =
        ReversibleValueValidator.of(chained, Email::value);
ValueValidator<Email, String> emailText = Yavi._string("email", c -> c.trim().notBlank().email())
        .compose(Email::value);
```

0.19 では、`ReversibleValueValidator` は逆変換を保ったまま合成できます。`andThen` はもう
1 つの `ReversibleValueValidator` を取り、2 つ目のバリデータ、次に 1 つ目のバリデータの
順に逆へたどります。通常の `ValueValidator` を渡した場合は、これまでどおり継承された
`andThen` が選ばれ、通常の `ValueValidator` を返します。`compose(Iso)` は双方向の変換で
入力の型を変え、`map(Iso)` は生成される値を変換します。`am.ik.yavi.fn.Iso` は変換を
一度だけ記述し、`andThen` で合成し、`reverse()` で逆方向にできます。

```java
Iso<String, Email> emailIso = Iso.of(Email::new, Email::value);

ReversibleValueValidator<String, Email> emailValidator = Yavi._string("email", c -> c.trim().notBlank().email())
        .map(emailIso);
ReversibleValueValidator<Email, Email> nonBlankEmail = Yavi._object(Email.class)
        .constraintOnTarget(email -> !email.value().isBlank(), "email",
                ViolationMessage.of("email", "\"{0}\" must not be blank"));

// after: the reverse is kept through the chain and the conversions
ReversibleValueValidator<String, Email> chained = emailValidator.andThen(nonBlankEmail);
ReversibleValueValidator<Email, String> emailText = Yavi._string("email", c -> c.trim().notBlank().email())
        .compose(emailIso.reverse());
emailText.reverse("taro@example.com"); // Email[value=taro@example.com]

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
試します。例では次の型を使います。

```java
sealed interface Payment permits Card, Transfer {}
record Card(String number) implements Payment {}
record Transfer(String accountNumber) implements Payment {}
```

0.19 より前は、型付きの値の実行時の型で振り分けるには、型を調べてキャストするコードを
自分で書く必要がありました。

```java
ValueValidator<Payment, Payment> validator = (payment, locale, context) -> {
    if (payment instanceof Card card) {
        return cardValidator.validate(card, locale, context);
    }
    if (payment instanceof Transfer transfer) {
        return transferValidator.validate(transfer, locale, context);
    }
    return Validated.failureWith(ViolationMessage.Default.OBJECT_ONE_OF, payment, locale,
            List.of("Card", "Transfer"));
};
```

0.19 では、`ValueValidator.switchOn()` は不変な `TypeSwitchValidator` を返します。入力が
インスタンスである最初のケースを適用し、検証済みの値をそのまま返します。型スイッチは
実行時の型で振り分けるため、実際のバリアントのケースだけが値を検証します。

```java
ValueValidator<Payment, Payment> validator = ValueValidator.<Payment>switchOn()
        .caseOf(Card.class, cardValidator)
        .caseOf(Transfer.class, transferValidator);
```

`null` の入力は `object.notNull` で報告され、どのケースにも一致しない入力は `object.oneOf`
で報告されます。その引数にはケース型の単純名が順にリストされます。選ばれたケースは違反、
名前、パス、代替をそのまま保持します。スイッチは入力を、ケースの記述の
`ValueDescription.AnyOf` を包んだ `ValueDescription.NotNull` として記述します。可逆ではありません。

0.19 より前は、対象オブジェクトの 1 つのバリアントに対する規則を、`instanceof` を調べる
`ConstraintCondition` と、対象をキャストする制約で追加していました。

```java
Validator<Payment> validator = ValidatorBuilder.<Payment>of()
        .constraintOnCondition((payment, context) -> payment instanceof Card,
                b -> b._string(payment -> ((Card) payment).number(), "number",
                        c -> c.notBlank().pattern("[0-9]{16}")))
        .constraintOnCondition((payment, context) -> payment instanceof Transfer,
                b -> b._string(payment -> ((Transfer) payment).accountNumber(), "accountNumber",
                        c -> c.notBlank()))
        .build();
```

0.19 では、`ValidatorBuilder.caseOf` が対象オブジェクト自体の 1 つのバリアントに対する
制約を追加します。検証時に、対象がその型のインスタンスである場合にだけ適用され、違反は
バリデータがフェイルファストでない限りほかの制約とともに蓄積されます。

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

0.19 より前は、1 つのエントリにフォーカスするには、エントリを取り出して違反の前にキーを
付けるコードを自分で書く必要がありました。

```java
ValueValidator<Map<String, ? extends @Nullable String>, Presence<String>> admin = (map, locale, context) -> {
    if (map == null || !map.containsKey("admin")) {
        return Validated.successWith(Presence.absent());
    }
    return Validated.of(email.validate(map.get("admin"), locale, context)
            .map(Presence::ofNullable)
            .mapError(violation -> violation.prefixed("admin")));
};
```

0.19 では、`at(key)` は Map の 1 つの値に、`index(index)` はリストの 1 つの要素に、省略可能な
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

## ObjectInputValidator から ArgumentsNValidator を取得する

[PR #642](https://github.com/making/yavi/pull/642) で、`fromMap(f)` は
`ObjectInputValidator.WithArguments` を返すようになり、`toArgumentsValidator()` で
同じスキーマの `ArgumentsNValidator` も取得できるようになりました。`flatFromMap(f)`、
`fromMap()`、可逆な終わり方も同様です。

0.19 より前は、`fromMap(f)` で作った `ObjectInputValidator` は Map を読むことしか
できませんでした。同じプロパティを型付き引数としても検証するには、プロパティの
バリデータを共通部品として定義し、2 つのバリデータに組み立てていました。

```java
ValueValidator<String, String> email = Yavi._string("email", c -> c.notBlank().email());
ValueValidator<Integer, Integer> age = Yavi._integer("age", c -> c.greaterThanOrEqual(0));

ObjectInputValidator<User> mapValidator = Yavi.schema()
        ._object("email", email)
        ._object("age", age)
        .fromMap(User::new);
Arguments2Validator<String, Integer, User> argsValidator = ArgumentsValidators
        .split(email, age)
        .apply(User::new);
```

0.19 では、`fromMap(f)` が返すバリデータは `ObjectInputValidator` のまま、
`toArgumentsValidator()` で同じスキーマの型付き引数のバリデータを返します。これは
`apply(f)` が同じ関数で作るバリデータと同じで、プロパティ、制約、名前、修飾子は両側で
一致します。

```java
ObjectInputValidator.WithArguments<Arguments2Validator<String, Integer, User>, User> schema = Yavi
        .schema()
        ._string("email", c -> c.notBlank().email())
        ._integer("age", c -> c.greaterThanOrEqual(0))
        .fromMap(User::new);

ObjectInputValidator<User> mapValidator = schema; // reads a Map, as before
Arguments2Validator<String, Integer, User> argsValidator = schema.toArgumentsValidator();
Validated<User> validated = argsValidator.validate("jd@example.com", 30);
```

* `flatFromMap(f)` は `flatApply(f)` が作るバリデータを返します。`fromMap()` で作った
  1 プロパティのバリデータは `Arguments1Validator`（`ValueValidator`）を返し、
  `_object("password", passwordSchema.toArgumentsValidator())` のように型付き引数の
  スキーマの部品として使えます。
* `constraintOnTarget` と `rejectingUnknownProperties()` は型付き引数のバリデータを
  保持します。`schema.rejectingUnknownProperties().toArgumentsValidator()` はそのまま
  使えます。
* `fromMapReversible` は `ObjectInputValidator.Reversible.WithArguments` を返し、
  `_rest` を使ったスキーマは `WithArgumentsAndRest` を返します。どちらも型付き引数の
  バリデータを取得できます。
* `ArgumentsValidators.constrained(validator, rules)` が public になりました。
  `WithArguments` は `constraintOnTarget` で規則を追加したときに型付き引数のバリデータの
  型を保つためにそれを使います。
* `fromMap(f)` を `ObjectInputValidator` または `ObjectInputValidator.IgnoringUnknown`
  として使っている既存のコードはそのままコンパイルできます。戻り値の型が変わったため、
  再コンパイルが必要です（破壊的変更を参照）。
