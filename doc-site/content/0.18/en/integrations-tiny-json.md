# tiny-json

tiny-json is a small JSON library whose tree is `am.ik.json.JsonNode`. Since 0.5.0 it ships the reader and the writer of that tree for YAVI in `am.ik.json.yavi`, so an application writes no adapter of its own.

## Dependency

YAVI has no dependency on tiny-json, and tiny-json has yavi as an optional dependency. Add both to the application:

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

## Reading a JSON document

`Json.parse` makes the tree, and `TinyJsonReader.INSTANCE` reads it. A validator of a single value takes the reader directly:

```java
import am.ik.json.Json;
import am.ik.json.JsonNode;
import am.ik.json.yavi.TinyJsonReader;

ValueValidator<JsonNode, BigDecimal> price = Yavi._bigDecimal()
        .readingWith(TinyJsonReader.INSTANCE);
price.validate(Json.parse("0.10")); // Valid(0.10)
```

A schema builds a validator of an object from the tree with `from(reader, f)`, or binds a validator of maps to the tree with `readingWith(reader)`:

```java
ValueValidator<JsonNode, User> nodeValidator = Yavi.schema()
        ._string("email", c -> c.notBlank().email())
        ._integer("age", c -> c.greaterThanOrEqual(0))
        ._object("address", addressValidator)
        .from(TinyJsonReader.INSTANCE, User::new);
```

The reader applies to nested validators too, so `addressValidator` is built with `fromMap` whatever input is read in the end.

A document whose scalars are all strings is read with `TinyJsonReader.INSTANCE.coercingStrings()`; see [Coercing strings](input-json.md#coercing-strings).

## Writing an object back

`TinyJsonWriter.INSTANCE` writes the map of a reversible schema as a `JsonNode` that `TinyJsonReader` reads back:

```java
ObjectInputValidator.Reversible<User> userValidator = Yavi.reversibleSchema()
        ._string("email", c -> c.notBlank().email())
        ._integer("age", c -> c.greaterThanOrEqual(0))
        .fromMapReversible(User::new, User::email, User::age);

JsonNode node = TinyJsonWriter.INSTANCE.write(userValidator.toMap(user));
String text = Json.stringify(node);

userValidator.readingWith(TinyJsonReader.INSTANCE).validate(Json.parse(text)); // Valid(user)
```

A value of a type that JSON has no value for is written as the text that the reader parses: a `LocalDate` as `"2024-04-01"`, an enum constant as its name and a `Year` as its number. Any other value is an `IllegalArgumentException`. See [Writing an Object Back](writing-back.md#json-trees).

## Numbers and duplicate keys

tiny-json keeps the text of a number, so the reader receives every digit and the scale:

| JSON | Read by `TinyJsonReader` |
| --- | --- |
| `0.10` | `_bigDecimal` receives `0.10`; the scale is kept |
| `12345678901234567.89` | every digit is kept |
| `19.990000000000000000001` | `fractionDigits(2)` rejects it |
| `1e400` | `_bigDecimal` receives `1E+400` |
| `1e3000000000` | `Json.parse` throws `JsonParseException` |
| `{"role": "user", "role": "admin"}` | `role` is `admin` |

A number that no target type holds is reported with `object.type`, never with an exception. A parser limit applies before the validator.

## Spring MVC

tiny-json has a `HttpMessageConverter` of its own, so a controller takes the tree as it is parsed. Register `TinyJsonHttpMessageConverter` and leave Jackson out of the web starter:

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

A reversible schema names the properties once, for reading the request and writing the object back:

```java
public record Person(String name, int age) {

    static final ObjectInputValidator.Reversible<Person> VALIDATOR = Yavi.reversibleSchema()
            ._string("name", c -> c.notBlank())
            ._integer("age", c -> c.positive())
            .fromMapReversible(Person::new, Person::name, Person::age);

}
```

The controller reads the request with the schema and writes the created object back:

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

See [Spring](integrations-spring.md) for `BindingResult` and the message source.
