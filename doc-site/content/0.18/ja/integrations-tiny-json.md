# tiny-json

tiny-json はツリーが `am.ik.json.JsonNode` である小さな JSON ライブラリです。0.5.0 から、そのツリーを YAVI で読み書きするリーダーとライターを `am.ik.json.yavi` に同梱するため、アプリケーションがアダプターを書く必要はありません。

## 依存関係

YAVI は tiny-json に依存せず、tiny-json は yavi をオプションの依存としています。両方をアプリケーションに追加します。

```xml
<dependency>
    <groupId>am.ik.json</groupId>
    <artifactId>tiny-json</artifactId>
    <version>0.5.0</version>
</dependency>
<dependency>
    <groupId>am.ik.yavi</groupId>
    <artifactId>yavi</artifactId>
    <version>{{yavi_release}}</version>
</dependency>
```

## JSON 文書の読み取り

`Json.parse` がツリーを生成し、`TinyJsonReader.INSTANCE` がそれを読み取ります。単一の値のバリデータはリーダーを直接受け取ります。

```java
import am.ik.json.Json;
import am.ik.json.JsonNode;
import am.ik.json.yavi.TinyJsonReader;

ValueValidator<JsonNode, BigDecimal> price = Yavi._bigDecimal()
        .readingWith(TinyJsonReader.INSTANCE);
price.validate(Json.parse("0.10")); // Valid(0.10)
```

スキーマは `from(reader, f)` でツリーからオブジェクトのバリデータを構築するか、Map のバリデータを `readingWith(reader)` でツリーに結び付けます。

```java
ValueValidator<JsonNode, User> nodeValidator = Yavi.schema()
        ._string("email", c -> c.notBlank().email())
        ._integer("age", c -> c.greaterThanOrEqual(0))
        ._object("address", addressValidator)
        .from(TinyJsonReader.INSTANCE, User::new);
```

リーダーはネストしたバリデータにも適用されるため、`addressValidator` は最終的に読む入力が何であっても `fromMap` で構築します。

スカラーがすべて文字列の文書は `TinyJsonReader.INSTANCE.coercingStrings()` で読み取ります。[文字列の変換](input-json.md#coercing-strings)を参照してください。

## オブジェクトの書き戻し

`TinyJsonWriter.INSTANCE` は、リバーシブルなスキーマの Map を、`TinyJsonReader` が読み戻せる `JsonNode` として書きます。

```java
ObjectInputValidator.Reversible<User> userValidator = Yavi.reversibleSchema()
        ._string("email", c -> c.notBlank().email())
        ._integer("age", c -> c.greaterThanOrEqual(0))
        .fromMapReversible(User::new, User::email, User::age);

JsonNode node = TinyJsonWriter.INSTANCE.write(userValidator.toMap(user));
String text = Json.stringify(node);

userValidator.readingWith(TinyJsonReader.INSTANCE).validate(Json.parse(text)); // Valid(user)
```

JSON に対応する値を持たない型の値は、リーダーがパースするテキストとして書かれます。`LocalDate` は `"2024-04-01"`、enum 定数はその名前、`Year` は数値です。それ以外の値は `IllegalArgumentException` になります。[オブジェクトの書き戻し](writing-back.md#json-trees)を参照してください。

## 数値と重複キー

tiny-json は数値のテキストを保持するため、リーダーはすべての桁とスケールを受け取ります。

| JSON | `TinyJsonReader` での読み取り |
| --- | --- |
| `0.10` | `_bigDecimal` は `0.10` を受け取る。スケールは保たれる |
| `12345678901234567.89` | すべての桁が保たれる |
| `19.990000000000000000001` | `fractionDigits(2)` が拒否する |
| `1e400` | `_bigDecimal` は `1E+400` を受け取る |
| `1e3000000000` | `Json.parse` が `JsonParseException` をスローする |
| `{"role": "user", "role": "admin"}` | `role` は `admin` になる |

対象の型に収まらない数値は `object.type` で報告され、例外にはなりません。パーサーの制限はバリデータより前に適用されます。

## Spring MVC

tiny-json は独自の `HttpMessageConverter` を持つため、コントローラーはパースされたツリーをそのまま受け取ります。`TinyJsonHttpMessageConverter` を登録し、web starter から Jackson を外します。

```java
import am.ik.json.spring.TinyJsonHttpMessageConverter;

@Configuration(proxyBeanMethods = false)
class TinyJsonWebConfig implements WebMvcConfigurer {

    @Override
    public void extendMessageConverters(List<HttpMessageConverter<?>> converters) {
        converters.add(new TinyJsonHttpMessageConverter());
    }

}
```

リバーシブルなスキーマは、リクエストの読み取りとオブジェクトの書き戻しでプロパティを一度だけ定義します。

```java
public record Person(String name, int age) {

    static final ObjectInputValidator.Reversible<Person> VALIDATOR = Yavi.reversibleSchema()
            ._string("name", c -> c.notBlank())
            ._integer("age", c -> c.positive())
            .fromMapReversible(Person::new, Person::name, Person::age);

}
```

コントローラーはスキーマでリクエストを読み取り、生成したオブジェクトを書き戻します。

```java
@RestController
class PersonController {

    static final ValueValidator<JsonNode, Person> validator = Person.VALIDATOR
            .readingWith(TinyJsonReader.INSTANCE);

    @PostMapping("/person")
    JsonNode create(@RequestBody JsonNode request) {
        Person person = validator.validated(request);
        return TinyJsonWriter.INSTANCE.write(Person.VALIDATOR.toMap(person));
    }

}
```

`BindingResult` とメッセージソースについては [Spring](integrations-spring.md) を参照してください。
