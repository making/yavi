# バリデータの組み合わせ

`ValueValidator<S, T>` は型 `S` の入力を検証し、型 `T` の値を生成します。引数バリデータと適用バリデータも値バリデータなので、より大きなオブジェクトを検証するために分割して組み合わせられます。

## バリデータの分割

`ArgumentsValidators.split` は値バリデータを引数バリデータに組み合わせます。各バリデータは、オブジェクトを作成する関数の 1 つの引数を検証します。

```java
Arguments3Validator<String, String, Integer, Person> validator = ArgumentsValidators
        .split(nameValidator, emailValidator, ageValidator)
        .apply(Person::new);
```

同じ組み合わせは、バリデータを順に繋いでも構築できます。

```java
Arguments3Validator<String, String, Integer, Person> validator = nameValidator
        .split(emailValidator)
        .split(ageValidator)
        .apply(Person::new);
```

`split` の引数は `ValueValidator` なので、`ApplicativeValidator` も同じように組み合わせられます。バリデータが値を変換すれば値オブジェクトを生成できます。

```java
Arguments2Validator<Email, PhoneNumber, ContactInfo> validator = ArgumentsValidators
        .split(emailValidator, phoneNumberValidator)
        .apply(ContactInfo::new);

Validated<ContactInfo> validated = validator.validate(new Email("yavi@example.com"),
        new PhoneNumber("090-123-4567"));
```

すべての違反が蓄積されます。組み合わせはすべての引数が有効な場合にだけ検証されるため、無効な値で関数が呼ばれることはありません。

## バリデータの連結とマッピング

`andThen(ValueValidator)` は、あるバリデータが生成した値を次のバリデータに適用します。

```java
ValueValidator<String, String> checked = emailValidator
        .andThen(ValueValidator.<Email>passThrough().map(Email::value));
```

`map(Function)` は、別のバリデータを適用せずに検証済みの値を変換します。

```java
ValueValidator<String, String> emailValue = emailValidator.map(Email::value);
```

`andThen(Function)` は 0.18 で削除されました。代わりに `map(Function)` を使います。値を書き戻す方法を知るバリデータは `map(f, g)` で構築します。「[オブジェクトの書き戻し](writing-back.md)」を参照してください。

## プロパティへのフォーカス

`Email.VALIDATOR` や郵便番号の規則のような値のバリデータは、複数のオブジェクトのプロパティで再利用できます。ラムダから手で呼び出すとプロパティの名前とパスが失われるため、違反はプロパティに配置されず、メッセージもプロパティではなく値のバリデータの名前になります。`focus(meta)` はプロパティを読み取り、違反をそのパスの下に一度に配置します。スキーマの `_property(meta, validator)` の `ValueValidator` 版であり、規則を値バリデータとして一度だけ書き、各プロパティにその名前とパスで適用します。プロパティは、アノテーションプロセッサが生成した `ConstraintMeta` または合成したプロパティパス（[合成したプロパティパス](using-yavi.md#composed-property-paths) を参照）で選びます。

```java
StringValidator<String> postcode = Yavi._string(c -> c.notBlank().pattern("[0-9]{3}-[0-9]{4}"));

ValueValidator<Order, String> shippingPostcode = postcode.focus(_OrderMeta.SHIPPING_POSTCODE);
ValueValidator<Address, String> addressPostcode = postcode.focus(_AddressMeta.POSTCODE);

shippingPostcode.validate(order).errors().get(0).name(); // shippingPostcode
addressPostcode.validate(address).errors().get(0).name(); // postcode
```

* 1 つの値バリデータを複数のプロパティや型にフォーカスできます。規則は一度だけ定義し、各プロパティにはそのプロパティを所有する型のバリデータができます。違反はプロパティの下に配置されます（`shippingPostcode`、パスは `[Property("shippingPostcode")]`）。
* 合成したパスを渡した場合は、違反はパス全体の下に配置されます（`address.postcode`、パスは `[Property("address"), Property("postcode")]`）。
* ルートまたは途中の値が `null` の場合は `null` として検証されます。`null` を受け入れるかどうかはバリデータが決めます。
* `compose` と同様に、`focus` は入力の型を変えるため、`description()` は `ValueDescription.Unknown` になり、`readingWith(...)` は `UnsupportedOperationException` を投げます。

## コレクションへのリフト

`liftList`、`liftSet`、`liftCollection(factory)`、`liftMap`、`liftOptional` は、コンテナの各要素または値にバリデータを適用します。要素の違反はインデックスまたはキーの下に配置されます。

```java
Arguments1Validator<Iterable<? extends String>, List<Email>> emails = emailValidator.liftList();
Validated<List<Email>> validated = emails.validate(List.of("foo@example.com", "bar@example.com"));

Arguments1Validator<Iterable<? extends String>, Set<Email>> emailSet = emailValidator.liftSet();
Arguments1Validator<Iterable<? extends String>, List<Email>> emailList = emailValidator
        .liftCollection(ArrayList::new);
Arguments1Validator<Optional<? extends String>, Optional<Email>> emailOptional = emailValidator
        .liftOptional();
```

0.18 ではリフトしたバリデータはサブタイプのコンテナ `Iterable<? extends String>` を取るため、`Object` のバリデータをリストにリフトすると `List<String>` を検証できます。

リフトした要素の違反は、要素のバリデータの名前より前のインデックスの下に配置されます。

```java
Yavi._string("tag", c -> c.notBlank())
        .liftList()
        .validate(List.of("java", ""));
// [1].tag, was tag[1] in 0.17
```

要素ではなくコレクションに名前を付けるには、`prefixed(String)` を使います。

```java
Yavi._string(c -> c.notBlank())
        .liftList().prefixed("tag")
        .validate(List.of("java", ""));
// tag[1]

addressValidator.applicative().liftList().prefixed("addresses").validate(addresses);
// addresses[1].street
```

`indexed(int)` は削除されました。`ConstraintViolation` または `Validated` の `prefixed(int)` は、インデックスを名前の前に置きます。

```java
validated.prefixed(1); // [1].tag
```

`liftList(separator)` は `1,2,3` のような 1 つのテキストからリストを読むこともできます。

```java
ValueValidator<Iterable<? extends Integer>, List<Integer>> ids = Yavi._integer(c -> c.positive())
        .liftList(Pattern.compile(","));
```

## 1 つのエントリへのフォーカス

`liftMap` と `liftList` はコンテナのすべての値に 1 つの規則を適用します。規則が特定のキーや位置にだけ関わる場合もあります。たとえば設定の Map の `admin` キーがメールアドレスであることや、リストの 3 番目の要素だけが対象です。すべてのエントリに規則を適用すると対象外のエントリまで拒否してしまい、Map 全体に規則を書くと違反がエントリではなく Map に報告されます。`at(key)` は Map の 1 つの値を、`index(i)` はリストの 1 つの要素を、存在する場合にだけ検証し、違反をキーまたはインデックスの下に配置します。これはリフトではなく部分的なフォーカスです。コンテナは変換されず、結果は検証済みの値の `Presence` です。

```java
StringValidator<String> email = Yavi._string("email", c -> c.notBlank().email());
ValueValidator<Map<String, ? extends @Nullable String>, Presence<String>> admin = email.at("admin");
ValueValidator<List<? extends @Nullable String>, Presence<String>> third = email.index(2);

admin.validated(Map.of("admin", "taro@example.com")); // Presence.of("taro@example.com")
admin.validated(Map.of());                           // Presence.absent()
third.validate(List.of("a@example.com", "b@example.com", " ")).errors().get(0).name(); // [2].email
```

* キーの不在、範囲外のインデックス、`null` の Map やリストは、`Presence.absent()` で検証に成功します。
* 存在するキーまたは要素は検証されます。存在する `null` は、バリデータが `null` を受け入れる場合に `Presence.presentNull()` になります。
* 違反はキー（`admin.email`、パスは `[Property("admin"), Property("email")]`）またはインデックス（`[2].email`、パスは `[Index(2), Property("email")]`）の下に配置されます。
* `readingWith(reader)` はツリーモデルのノードをオブジェクトまたは配列として読み取り、同じようにフォーカスします。
* どちらも可逆ではありません。フォーカスはコンテナ全体を再構築できないためです。

## 対象より先にソースを検証する

`compose` は別の型の値を先に変換して検証します。これにより、リクエストや Map のバリデータが、読み取った値からドメインオブジェクトを作成できます。

```java
Arguments1Validator<HttpServletRequest, Name> requestNameValidator = nameValidator
        .compose(req -> req.getParameter("name"));
Arguments1Validator<HttpServletRequest, Email> requestEmailValidator = emailValidator
        .compose(req -> req.getParameter("email"));
Arguments1Validator<HttpServletRequest, Integer> requestAgeValidator = ageValidator
        .compose(req -> Integer.valueOf(req.getParameter("age")));

Arguments1Validator<HttpServletRequest, Person> personValidator = ArgumentsValidators
        .combine(requestNameValidator, requestEmailValidator, requestAgeValidator)
        .apply(Person::new);

Validated<Person> validated = personValidator.validate(request);
```

型付き引数のバリデータも同じように変換できます。`Arguments.of` は対象のバリデータが期待する引数を作成します。

```java
Arguments1Validator<HttpServletRequest, Person> personValidator = argumentsValidator
        .compose(req -> Arguments.of(req.getParameter("name"), req.getParameter("email"),
                Integer.valueOf(req.getParameter("age"))));
```

ソースは同じ組み合わせの規則で検証されます。すべての違反が蓄積され、ソースが有効な場合にだけ対象が作成されます。
