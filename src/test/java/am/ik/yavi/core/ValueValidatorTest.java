/*
 * SPDX-FileCopyrightText: 2018-2026 Toshiaki Maki <makingx@gmail.com>
 * SPDX-License-Identifier: Apache-2.0
 */
package am.ik.yavi.core;

import java.math.BigDecimal;
import java.nio.CharBuffer;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import am.ik.yavi.Address;
import am.ik.yavi.Country;
import am.ik.yavi.PhoneNumber;
import am.ik.yavi.arguments.Arguments1;
import am.ik.yavi.arguments.Arguments1Validator;
import am.ik.yavi.arguments.Arguments3Validator;
import am.ik.yavi.arguments.IntegerValidator;
import am.ik.yavi.arguments.StringValidator;
import am.ik.yavi.builder.StringValidatorBuilder;
import am.ik.yavi.builder.ValidatorBuilder;
import am.ik.yavi.constraint.CharSequenceConstraint;
import am.ik.yavi.meta.AllTypesBean;
import am.ik.yavi.meta._AddressMeta;
import am.ik.yavi.meta._Address_CountryMeta;
import am.ik.yavi.meta._AllTypesBeanMeta;
import am.ik.yavi.validator.Yavi;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.json.JsonMapper;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import org.jspecify.annotations.Nullable;

class ValueValidatorTest {

	@Test
	void passThrough() {
		final ValueValidator<String, @Nullable String> validator = ValueValidator.passThrough();
		final Validated<@Nullable String> validated = validator.validate("hello");
		assertThat(validated.isValid()).isTrue();
		assertThat(validated.value()).isEqualTo("hello");
	}

	@Test
	void andThenChainsValidators() {
		ValueValidator<String, Country> countryValidator = Country.validator().applicative().compose(Country::new);
		ValueValidator<String, @Nullable String> streetValidator = ValueValidator.passThrough();
		ValueValidator<String, PhoneNumber> phoneValidator = PhoneNumber.validator()
			.applicative()
			.compose(PhoneNumber::new);

		Arguments3Validator<String, String, String, Address> addressValidator = Arguments1Validator
			.from(countryValidator)
			.split(streetValidator)
			.split(phoneValidator)
			.apply(Address::new);

		ValueValidator<Address, Address> foreignAddressValidator = ValidatorBuilder.<Address>of()
			.constraintOnCondition(
					(address, group) -> !"JP".equalsIgnoreCase(Objects.requireNonNull(address.country()).name()),
					ValidatorBuilder.<Address>of()
						._string(a -> Objects.requireNonNull(a.phoneNumber()).value(), "PhoneNumber",
								c -> c.startsWith("+"))
						.build())
			.build()
			.applicative();

		assertThat(addressValidator.validate("JP", "tokyo", "0123456789").isValid()).isTrue();
		assertThat(addressValidator.andThen(foreignAddressValidator).validate("JP", "tokyo", "0123456789").isValid())
			.isTrue();
		assertThat(addressValidator.validate("BE", "brussels", "9876543210").isValid()).isTrue();
		assertThat(addressValidator.andThen(foreignAddressValidator).validate("BE", "brussels", "9876543210").isValid())
			.isFalse();
		assertThat(addressValidator.validate("J", "tokyo", "0123456789").isValid()).isFalse();
		assertThat(addressValidator.andThen(foreignAddressValidator).validate("J", "tokyo", "+0123456789").isValid())
			.isFalse();
		// the next validator may produce a subtype of the value that the chain produces
		final ValueValidator<String, Collection<String>> unique = Yavi._string(c -> c.notBlank())
			.map(text -> List.of(text.split(",")))
			.andThen(Yavi._string(c -> c.notBlank()).liftCollection(LinkedHashSet::new));
		assertThat(unique.validated("a,b,a")).containsExactly("a", "b");
	}

	@Test
	void invalidPatternStringToLocalDateValidator() {
		ValueValidator<String, LocalDate> localDateValidator = ValidatorBuilder.<String>of()
			._string(f -> f, "myLocalDate", CharSequenceConstraint::isoLocalDate)
			.build()
			.applicative()
			.map(LocalDate::parse);
		final Validated<LocalDate> localDateValidated = localDateValidator.validate("31/01/2022");
		Assertions.assertThat(localDateValidated.isValid()).isFalse();
		Assertions.assertThat(localDateValidated.errors()).hasSize(1);
		Assertions.assertThat(localDateValidated.errors().get(0).messageKey()).isEqualTo("charSequence.localdate");
		Assertions.assertThat(localDateValidated.errors().get(0).message())
			.isEqualTo(
					"\"myLocalDate\" must be a valid representation of a local date using the pattern: uuuu-MM-dd. The give value is: 31/01/2022");
	}

	@Test
	void validStringToLocalDateValidator() {
		ValueValidator<String, LocalDate> localDateValidator = ValidatorBuilder.<String>of()
			._string(f -> f, "myLocalDate", c -> c.localDate("dd/MM/uuuu"))
			.build()
			.applicative()
			.map(s -> LocalDate.parse(s, DateTimeFormatter.ofPattern("dd/MM/uuuu")));
		final Validated<LocalDate> localDateValidated = localDateValidator.validate("31/01/2022");
		Assertions.assertThat(localDateValidated.isValid()).isTrue();
		Assertions.assertThat(localDateValidated.value()).isEqualTo(LocalDate.of(2022, 1, 31));
	}

	@Test
	void nullInputIsAcceptedWithoutApplyingConstraints() {
		final ValueValidator<String, String> name = StringValidatorBuilder.of("name", c -> c.notBlank()).build();
		assertThat(name.validate(null).isValid()).isFalse();

		assertThat(name.optional().validated(null)).isEmpty();
		assertThat(name.optional().validated("yavi")).isEqualTo(Optional.of("yavi"));
		assertThat(name.nullable().validated(null)).isNull();
		assertThat(name.nullable().validated("yavi")).isEqualTo("yavi");
		assertThat(name.defaultValue("anonymous").validated(null)).isEqualTo("anonymous");
		assertThat(name.defaultValue("anonymous").validated("yavi")).isEqualTo("yavi");

		// a value that is present is still validated
		assertThat(name.optional().validate(" ").errors()).extracting(ConstraintViolation::messageKey)
			.containsExactly("charSequence.notBlank");
		assertThat(name.nullable().validate(" ").isValid()).isFalse();
		assertThat(name.defaultValue("anonymous").validate(" ").isValid()).isFalse();
		// unless the validator recovers, which replaces any failure; the function is
		// given the violations, and none for null
		assertThat(name.recover("anonymous").validated(null)).isEqualTo("anonymous");
		assertThat(name.recover("anonymous").validated(" ")).isEqualTo("anonymous");
		assertThat(name.recover("anonymous").validated("yavi")).isEqualTo("yavi");
		final ValueValidator<String, String> reported = name
			.recoverWith(violations -> violations.stream().map(ConstraintViolation::messageKey).toList().toString());
		assertThat(reported.validated(null)).isEqualTo("[]");
		assertThat(reported.validated(" ")).isEqualTo("[charSequence.notBlank]");
		assertThat(reported.validated("yavi")).isEqualTo("yavi");
		// the mismatch of an untyped input is a failure like any other, and the input is
		// transformed before it is validated
		assertThat(name.recover("anonymous").untyped().validated(1)).isEqualTo("anonymous");
		assertThat(name.recover("anonymous").preprocess(String::strip).untyped().validated(" yavi ")).isEqualTo("yavi");
	}

	@Test
	void inputIsTransformedBeforeItIsConstrained() {
		// a string is transformed where its constraints are written, in the order of
		// writing
		final StringValidator<String> code = Yavi._string("code",
				c -> c.trim().toUpperCase().transform(s -> s.replace("-", "")).notBlank().lessThanOrEqual(4));
		assertThat(code.validated(" ab-cd\u3000")).isEqualTo("ABCD");
		assertThat(code.validated("\u0041\u030a")).isEqualTo("\u0041\u030a");
		assertThat(Yavi._string(c -> c.toNormalForm(Normalizer.Form.NFC).fixedSize(1)).validated("\u0041\u030a"))
			.isEqualTo("\u00c5");
		assertThat(Yavi._string(c -> c.toLowerCase()).map(String::length).validated("I")).isEqualTo(1);
		// null is not transformed, the violated value is the transformed one
		assertThat(code.validate(null).errors()).extracting(ConstraintViolation::messageKey)
			.containsExactly("charSequence.notBlank");
		assertThat(Yavi._string(c -> c.trim().email()).validate(" a ").errors())
			.extracting(ConstraintViolation::violatedValue)
			.containsExactly("a");
		// the transform is kept by the combinators, with the description and the input
		// type: an untyped input is transformed after its type is checked
		final ValueValidator<String, Optional<Integer>> length = code.map(String::length)
			.constraintOnTarget(n -> n > 1, "code", ViolationMessage.of("code.length", "too short"))
			.prefixed("item")
			.optional();
		assertThat(length.validated(" a-b ")).contains(2);
		assertThat(length.description()).isEqualTo(new ValueDescription.Optional(ValueDescription.Value.of(String.class,
				ValidatorBuilder.<Arguments1<String>>of()
					._string(Arguments1::arg1, "code", c -> c.notBlank().lessThanOrEqual(4))
					.build()),
				null));
		assertThat(length.untyped().validated(" a-b ")).contains(2);
		assertThat(length.untyped().validate(1).errors()).extracting(ConstraintViolation::messageKey)
			.containsExactly("object.type");

		// any other type is transformed with preprocess; the function added last is
		// applied first
		final IntegerValidator<Integer> percent = Yavi._integer("percent", c -> c.lessThanOrEqual(100))
			.preprocess(i -> i * 10)
			.preprocess(Math::abs);
		assertThat(percent.validated(-5)).isEqualTo(50);
		// null is not transformed: it is rejected, or accepted as it is
		assertThat(percent.validate(null).errors()).extracting(ConstraintViolation::messageKey)
			.containsExactly("object.notNull");
		assertThat(percent.nullable().validated(null)).isNull();
		assertThat(percent.validate(-50).errors()).extracting(ConstraintViolation::violatedValue).containsExactly(500);
		assertThat(percent.map(String::valueOf).nullable().preprocess(i -> i + 1).untyped().validated(4.0))
			.isEqualTo("50");
		assertThat(code.preprocess(s -> s + "-x").validated("ab ")).isEqualTo("AB X");

		// the input type of a lambda stays unknown
		final ValueValidator<String, String> lambda = (s, locale, context) -> Validated.successWith(s == null ? "" : s);
		final ValueValidator<String, String> stripped = lambda.describedAs(code.description())
			.preprocess(String::strip);
		assertThat(stripped.validated(" a ")).isEqualTo("a");
		assertThat(stripped.description()).isEqualTo(code.description());
		assertThatThrownBy(stripped::untyped).isInstanceOf(UnsupportedOperationException.class);
		assertThat(stripped.untyped(String.class).validated(" a ")).isEqualTo("a");
	}

	@Test
	@SuppressWarnings("NullAway")
	void focusValidatesAPropertyAtAPath() {
		final ValueValidator<String, String> postcode = Yavi._string("postcode",
				c -> c.notBlank().pattern("[0-9]{3}-[0-9]{4}"));
		final ValueValidator<AllTypesBean, String> email = postcode.focus(_AllTypesBeanMeta.STRINGVALUE);
		final AllTypesBean valid = new AllTypesBean();
		valid.setStringValue("123-4567");
		assertThat(email.validated(valid)).isEqualTo("123-4567");
		// a violation is located under the path: the flat name is joined with the
		// separator of the violation and the path has one property segment per name
		final AllTypesBean invalid = new AllTypesBean();
		invalid.setStringValue("abc");
		final ConstraintViolations violations = email.validate(invalid).errors();
		assertThat(violations).singleElement().satisfies(violation -> {
			assertThat(violation.name()).isEqualTo("stringValue.postcode");
			assertThat(violation.messageKey()).isEqualTo("charSequence.pattern");
			assertThat(violation.path()).containsExactly(new PathSegment.Property("stringValue"),
					new PathSegment.Property("postcode"));
			assertThat(violation.pointer()).isEqualTo("/stringValue/postcode");
		});
		assertThat(email.description()).isEqualTo(new ValueDescription.Unknown());
		assertThatThrownBy(() -> email.readingWith(InputReader.ofJdkTypes()))
			.isInstanceOf(UnsupportedOperationException.class);
		assertThat(email.validate(null).errors()).singleElement().satisfies(violation -> {
			assertThat(violation.name()).isEqualTo("stringValue.postcode");
			assertThat(violation.path()).containsExactly(new PathSegment.Property("stringValue"),
					new PathSegment.Property("postcode"));
		});
		// named renames the value at the path, prefixed locates the focused value
		assertThat(email.named("other").validate(invalid).errors()).singleElement()
			.extracting(violation -> violation.name())
			.isEqualTo("stringValue.other");
		assertThat(email.prefixed("item").validate(invalid).errors()).singleElement().satisfies(violation -> {
			assertThat(violation.name()).isEqualTo("item.stringValue.postcode");
			assertThat(violation.path()).containsExactly(new PathSegment.Property("item"),
					new PathSegment.Property("stringValue"), new PathSegment.Property("postcode"));
		});

		// a composed path: a null root or intermediate is validated as null, without
		// calling the getter of the intermediate
		final ValueValidator<am.ik.yavi.meta.Address, String> countryName = Yavi._string(c -> c.notBlank())
			.focus(_AddressMeta.COUNTRY.andThen(_Address_CountryMeta.NAME));
		final am.ik.yavi.meta.Address japan = new am.ik.yavi.meta.Address(new am.ik.yavi.meta.Address.Country("Japan"),
				"", new am.ik.yavi.meta.Address.PhoneNumber(""));
		assertThat(countryName.validated(japan)).isEqualTo("Japan");
		final am.ik.yavi.meta.Address blankCountry = new am.ik.yavi.meta.Address(
				new am.ik.yavi.meta.Address.Country(" "), "", new am.ik.yavi.meta.Address.PhoneNumber(""));
		assertThat(countryName.validate(blankCountry).errors()).singleElement().satisfies(violation -> {
			assertThat(violation.name()).isEqualTo("country.name");
			assertThat(violation.path()).containsExactly(new PathSegment.Property("country"),
					new PathSegment.Property("name"));
			assertThat(violation.pointer()).isEqualTo("/country/name");
		});
		final am.ik.yavi.meta.Address noCountry = new am.ik.yavi.meta.Address(null, "",
				new am.ik.yavi.meta.Address.PhoneNumber(""));
		assertCountryNameBlank(countryName, null);
		assertCountryNameBlank(countryName, noCountry);
	}

	private static void assertCountryNameBlank(ValueValidator<am.ik.yavi.meta.Address, String> validator,
			am.ik.yavi.meta.@Nullable Address input) {
		assertThat(validator.validate(input).errors()).singleElement().satisfies(violation -> {
			assertThat(violation.name()).isEqualTo("country.name");
			assertThat(violation.message()).isEqualTo("\"country.name\" must not be blank");
			assertThat(violation.path()).containsExactly(new PathSegment.Property("country"),
					new PathSegment.Property("name"));
		});
	}

	@Test
	@SuppressWarnings("NullAway")
	void atFocusesAKeyOfAMap() {
		final StringValidator<String> email = Yavi._string("email", c -> c.notBlank().email());
		final ValueValidator<Map<String, ? extends @Nullable String>, Presence<String>> admin = email.at("admin");
		// an absent key and a null map are absent, not failures
		assertThat(admin.validated(Map.of())).isEqualTo(Presence.absent());
		assertThat(admin.validated(null)).isEqualTo(Presence.absent());
		// a present key is validated, and a violation is located under the key
		assertThat(admin.validated(Map.of("admin", "taro@example.com"))).isEqualTo(Presence.of("taro@example.com"));
		assertThat(admin.validate(Map.of("admin", "not-an-email")).errors()).singleElement().satisfies(violation -> {
			assertThat(violation.name()).isEqualTo("admin.email");
			assertThat(violation.messageKey()).isEqualTo("charSequence.email");
			assertThat(violation.path()).containsExactly(new PathSegment.Property("admin"),
					new PathSegment.Property("email"));
			assertThat(violation.pointer()).isEqualTo("/admin/email");
		});
		assertThatThrownBy(() -> email.at(null)).isInstanceOf(NullPointerException.class);
		// a present null is validated as null, and accepted as a present null by a
		// validator that accepts null
		final Map<String, @Nullable String> presentNull = new LinkedHashMap<>();
		presentNull.put("admin", null);
		assertThat(admin.validate(presentNull).errors()).singleElement()
			.extracting(ConstraintViolation::messageKey)
			.isEqualTo("charSequence.notBlank");
		final var nullableAdmin = email.nullable().at("admin");
		assertThat(nullableAdmin.validated(presentNull)).isEqualTo(Presence.presentNull());
		// description, named and prefixed
		assertThat(admin.description()).isEqualTo(new ValueDescription.Optional(new ValueDescription.Properties(
				List.of(new ValueDescription.Property("admin", email.description())), null), null));
		assertThat(admin.description().acceptsNull()).isTrue();
		assertThat(admin.named("user").validate(Map.of("admin", "not-an-email")).errors()).singleElement()
			.satisfies(violation -> {
				assertThat(violation.name()).isEqualTo("user.admin.email");
				assertThat(violation.path()).containsExactly(new PathSegment.Property("user"),
						new PathSegment.Property("admin"), new PathSegment.Property("email"));
			});
		assertThat(admin.prefixed("user").validate(Map.of("admin", "not-an-email")).errors()).singleElement()
			.extracting(ConstraintViolation::name)
			.isEqualTo("user.admin.email");
		// formattingWith and preprocess keep working
		assertThat(admin.formattingWith((key, message, args, locale) -> "invalid")
			.validate(Map.of("admin", "not-an-email"))
			.errors()).singleElement().extracting(ConstraintViolation::message).isEqualTo("invalid");
		final ValueValidator<Map<String, ? extends @Nullable String>, Presence<String>> filled = admin
			.preprocess(values -> Map.of("admin", "taro@example.com"));
		assertThat(filled.validated(Map.of())).isEqualTo(Presence.of("taro@example.com"));
		assertThat(filled.description()).isEqualTo(admin.description());
		// untyped object node: an absent property is told from a present null
		final ValueValidator<Object, Presence<String>> untyped = admin.untyped();
		assertThat(untyped.validated(null)).isEqualTo(Presence.absent());
		assertThat(untyped.validated(Map.of("other", "x"))).isEqualTo(Presence.absent());
		assertThat(untyped.validated(Map.of("admin", "taro@example.com"))).isEqualTo(Presence.of("taro@example.com"));
		assertThat(untyped.validate(Map.of("admin", "not-an-email")).errors()).singleElement().satisfies(violation -> {
			assertThat(violation.name()).isEqualTo("admin.email");
			assertThat(violation.path()).containsExactly(new PathSegment.Property("admin"),
					new PathSegment.Property("email"));
		});
		assertThat(untyped.validate("x").errors()).singleElement().satisfies(violation -> {
			assertThat(violation.name()).isEmpty();
			assertThat(violation.messageKey()).isEqualTo("object.type");
			assertThat(violation.args()).containsExactly("", "object", "x");
		});
		final Map<String, @Nullable Object> nullNode = new LinkedHashMap<>();
		nullNode.put("admin", null);
		assertThat(untyped.validate(nullNode).errors()).singleElement()
			.extracting(ConstraintViolation::messageKey)
			.isEqualTo("charSequence.notBlank");
		assertThat(email.nullable().at("admin").untyped().validated(nullNode)).isEqualTo(Presence.presentNull());
		assertThat(untyped.description()).isEqualTo(admin.description());
		assertThat(untyped.prefixed("user").validate(Map.of("admin", "not-an-email")).errors()).singleElement()
			.satisfies(violation -> {
				assertThat(violation.name()).isEqualTo("user.admin.email");
				assertThat(violation.path()).containsExactly(new PathSegment.Property("user"),
						new PathSegment.Property("admin"), new PathSegment.Property("email"));
			});
		assertThat(untyped.named("user").validate(Map.of("admin", "not-an-email")).errors()).singleElement()
			.extracting(ConstraintViolation::name)
			.isEqualTo("user.admin.email");
		// the Presence is an argument value of a schema
		final var userValidator = Yavi.schema()._object("user", admin).fromMap(presence -> presence);
		assertThat(userValidator.validated(Map.of("user", Map.of("admin", "taro@example.com"))))
			.isEqualTo(Presence.of("taro@example.com"));
		assertThat(userValidator.validated(Map.of("user", Map.of()))).isEqualTo(Presence.absent());
		assertThat(userValidator.validate(Map.of("user", Map.of("admin", "not-an-email"))).errors()).singleElement()
			.satisfies(violation -> {
				assertThat(violation.name()).isEqualTo("user.admin.email");
				assertThat(violation.path()).containsExactly(new PathSegment.Property("user"),
						new PathSegment.Property("admin"), new PathSegment.Property("email"));
			});
	}

	@Test
	void indexFocusesAnElementOfAList() {
		final StringValidator<String> email = Yavi._string("email", c -> c.notBlank().email());
		final ValueValidator<List<? extends @Nullable String>, Presence<String>> third = email.index(2);
		// an out-of-bounds index and a null list are absent, not failures
		assertThat(third.validated(List.of("a@example.com", "b@example.com"))).isEqualTo(Presence.absent());
		assertThat(third.validated(List.of())).isEqualTo(Presence.absent());
		assertThat(third.validated(null)).isEqualTo(Presence.absent());
		// a present element is validated, and a violation is located under the index
		assertThat(third.validated(List.of("a@example.com", "b@example.com", "c@example.com")))
			.isEqualTo(Presence.of("c@example.com"));
		assertThat(third.validate(List.of("a@example.com", "b@example.com", "not-an-email")).errors()).singleElement()
			.satisfies(violation -> {
				assertThat(violation.name()).isEqualTo("[2].email");
				assertThat(violation.messageKey()).isEqualTo("charSequence.email");
				assertThat(violation.path()).containsExactly(new PathSegment.Index(2),
						new PathSegment.Property("email"));
				assertThat(violation.pointer()).isEqualTo("/2/email");
			});
		assertThatThrownBy(() -> email.index(-1)).isInstanceOf(IllegalArgumentException.class);
		// a present null is validated as null, and accepted as a present null by a
		// validator that accepts null
		final List<@Nullable String> presentNull = new ArrayList<>();
		presentNull.add("a@example.com");
		presentNull.add("b@example.com");
		presentNull.add(null);
		assertThat(third.validate(presentNull).errors()).singleElement()
			.extracting(ConstraintViolation::messageKey)
			.isEqualTo("charSequence.notBlank");
		final var nullableThird = email.nullable().index(2);
		assertThat(nullableThird.validated(presentNull)).isEqualTo(Presence.presentNull());
		// description, named and prefixed
		assertThat(third.description()).isEqualTo(new ValueDescription.Elements(new ValueDescription.Unknown()));
		assertThat(third.description().acceptsNull()).isTrue();
		assertThat(third.named("emails").validate(List.of("a@example.com", "b@example.com", "not-an-email")).errors())
			.singleElement()
			.satisfies(violation -> {
				assertThat(violation.name()).isEqualTo("emails[2].email");
				assertThat(violation.path()).containsExactly(new PathSegment.Property("emails"),
						new PathSegment.Index(2), new PathSegment.Property("email"));
			});
		assertThat(
				third.prefixed("emails").validate(List.of("a@example.com", "b@example.com", "not-an-email")).errors())
			.singleElement()
			.extracting(ConstraintViolation::name)
			.isEqualTo("emails[2].email");
		// formattingWith and preprocess keep working
		assertThat(third.formattingWith((key, message, args, locale) -> "invalid")
			.validate(List.of("a@example.com", "b@example.com", "not-an-email"))
			.errors()).singleElement().extracting(ConstraintViolation::message).isEqualTo("invalid");
		final ValueValidator<List<? extends @Nullable String>, Presence<String>> filled = third
			.preprocess(values -> List.of("a@example.com", "b@example.com", "c@example.com"));
		assertThat(filled.validated(List.of())).isEqualTo(Presence.of("c@example.com"));
		assertThat(filled.description()).isEqualTo(third.description());
		// untyped array node
		final ValueValidator<Object, Presence<String>> untyped = third.untyped();
		assertThat(untyped.validated(null)).isEqualTo(Presence.absent());
		assertThat(untyped.validated(List.of("a@example.com", "b@example.com"))).isEqualTo(Presence.absent());
		assertThat(untyped.validated(List.of("a@example.com", "b@example.com", "c@example.com")))
			.isEqualTo(Presence.of("c@example.com"));
		assertThat(untyped.validate(List.of("a@example.com", "b@example.com", "not-an-email")).errors()).singleElement()
			.satisfies(violation -> {
				assertThat(violation.name()).isEqualTo("[2].email");
				assertThat(violation.path()).containsExactly(new PathSegment.Index(2),
						new PathSegment.Property("email"));
			});
		assertThat(untyped.validate(Map.of("a", "b")).errors()).singleElement().satisfies(violation -> {
			assertThat(violation.name()).isEmpty();
			assertThat(violation.messageKey()).isEqualTo("object.type");
			assertThat(violation.args()).containsExactly("", "array", Map.of("a", "b"));
		});
		final List<@Nullable Object> nullNode = new ArrayList<>();
		nullNode.add("a@example.com");
		nullNode.add("b@example.com");
		nullNode.add(null);
		assertThat(untyped.validate(nullNode).errors()).singleElement()
			.extracting(ConstraintViolation::messageKey)
			.isEqualTo("charSequence.notBlank");
		assertThat(email.nullable().index(2).untyped().validated(nullNode)).isEqualTo(Presence.presentNull());
		assertThat(untyped.description()).isEqualTo(third.description());
		assertThat(
				untyped.prefixed("emails").validate(List.of("a@example.com", "b@example.com", "not-an-email")).errors())
			.singleElement()
			.satisfies(violation -> {
				assertThat(violation.name()).isEqualTo("emails[2].email");
				assertThat(violation.path()).containsExactly(new PathSegment.Property("emails"),
						new PathSegment.Index(2), new PathSegment.Property("email"));
			});
		assertThat(untyped.named("emails").validate(List.of("a@example.com", "b@example.com", "not-an-email")).errors())
			.singleElement()
			.extracting(ConstraintViolation::name)
			.isEqualTo("emails[2].email");
	}

	@Test
	void anyOfProducesTheValueOfTheFirstValidAlternative() {
		final ValueValidator<String, Number> number = ValueValidator.anyOf(
				StringValidatorBuilder.of("", c -> c.isInteger()).build(Integer::valueOf),
				StringValidatorBuilder.of("", c -> c.isBigDecimal()).build(BigDecimal::new));
		assertThat(number.validated("1")).isEqualTo(1);
		assertThat(number.validated("1.5")).isEqualTo(new BigDecimal("1.5"));

		// one violation; why each alternative failed is under it, located with it
		final ConstraintViolations violations = number.prefixed("amount").validate("x").prefixed(0).errors();
		assertThat(violations.messagesByName())
			.isEqualTo(Map.of("[0].amount", List.of("\"[0].amount\" must satisfy at least one of the 2 alternatives")));
		final ConstraintViolation.NoAlternativeMatched violation = (ConstraintViolation.NoAlternativeMatched) violations
			.get(0);
		assertThat(violation.messageKey()).isEqualTo("object.anyOf");
		assertThat(violation.args()).containsExactly("[0].amount", 2, "x");
		// a failed result reads as its violations: the pointer, the message and the key
		assertThat(number.prefixed("amount").validate("x")).hasToString("Invalid[errors=["
				+ "/amount: \"amount\" must satisfy at least one of the 2 alternatives (object.anyOf) alternatives=["
				+ "[/amount: \"amount\" must be a valid representation of an integer (charSequence.integer)], "
				+ "[/amount: \"amount\" must be a valid representation of a big decimal (charSequence.bigdecimal)]]]]");
		assertThat(Yavi._integer(c -> c.positive()).validate(-1))
			.hasToString("Invalid[errors=[The value must be positive (numeric.positive)]]");
		assertThat(violation.alternatives()).hasSize(2)
			.allSatisfy(alternative -> assertThat(alternative).extracting(ConstraintViolation::pointer)
				.containsExactly("/0/amount"));
		assertThat(violation.alternatives()).extracting(alternative -> alternative.get(0).messageKey())
			.containsExactly("charSequence.integer", "charSequence.bigdecimal");
		assertThat(violation.rename(String::toUpperCase).alternatives())
			.extracting(alternative -> alternative.get(0).message())
			.containsExactly("\"[0].AMOUNT\" must be a valid representation of an integer",
					"\"[0].AMOUNT\" must be a valid representation of a big decimal");
		assertThatThrownBy(() -> violation.alternatives().get(0).clear())
			.isInstanceOf(UnsupportedOperationException.class);
		// the type of a detail tells whether it has alternatives, and so does its JSON
		assertThat(violations.details()).singleElement()
			.isInstanceOfSatisfying(ViolationDetail.NoAlternativeMatched.class,
					detail -> assertThat(detail.alternatives()).hasSize(2)
						.allSatisfy(alternative -> assertThat(alternative).singleElement()
							.isInstanceOf(ViolationDetail.Simple.class)
							.extracting(ViolationDetail::name)
							.isEqualTo("[0].amount")));
		assertThat(new JsonMapper().writeValueAsString(violations.details())).isEqualTo("""
				[{"name":"[0].amount","pointer":"/0/amount","messageKey":"object.anyOf",\
				"message":"\\"[0].amount\\" must satisfy at least one of the 2 alternatives",\
				"params":{"count":2},"alternatives":[\
				[{"name":"[0].amount","pointer":"/0/amount","messageKey":"charSequence.integer",\
				"message":"\\"[0].amount\\" must be a valid representation of an integer","params":{}}],\
				[{"name":"[0].amount","pointer":"/0/amount","messageKey":"charSequence.bigdecimal",\
				"message":"\\"[0].amount\\" must be a valid representation of a big decimal",\
				"params":{}}]]}]""");
		// an alternative that is itself a choice keeps its own alternatives
		final ValueValidator<String, Number> nested = ValueValidator.anyOf(number,
				StringValidatorBuilder.of("", c -> c.isLong()).build(Long::valueOf));
		assertThat(nested.prefixed("amount").validate("x").errors()).singleElement()
			.isInstanceOfSatisfying(ConstraintViolation.NoAlternativeMatched.class,
					outer -> assertThat(outer.alternatives().get(0)).singleElement()
						.isInstanceOfSatisfying(ConstraintViolation.NoAlternativeMatched.class,
								inner -> assertThat(inner.alternatives())
									.extracting(alternative -> alternative.get(0).name())
									.containsExactly("amount", "amount")));

		assertThatThrownBy(ValueValidator::anyOf).isInstanceOf(IllegalArgumentException.class);
	}

	@Test
	@SuppressWarnings("NullAway")
	void switchOnValidatesAValueByItsRuntimeType() {
		final Validator<Card> cardValidator = ValidatorBuilder.<Card>of()
			._string(Card::number, "number", c -> c.notBlank().pattern("[0-9]{4}"))
			.build();
		final ValueValidator<Transfer, Transfer> transferValidator = ValidatorBuilder.<Transfer>of()
			._string(Transfer::accountNumber, "accountNumber", c -> c.notBlank())
			.build()
			.applicative();
		final ValueValidator<Payment, Payment> payment = ValueValidator.<Payment>switchOn()
			.caseOf(Card.class, cardValidator)
			.caseOf(Transfer.class, transferValidator);
		final Card card = new Card("4111");
		assertThat(payment.validated(card)).isSameAs(card);
		assertThat(payment.validated(new Transfer("123"))).isEqualTo(new Transfer("123"));
		// the violations of the selected case are kept
		assertThat(payment.validate(new Card("41")).errors()).singleElement().satisfies(violation -> {
			assertThat(violation.name()).isEqualTo("number");
			assertThat(violation.messageKey()).isEqualTo("charSequence.pattern");
			assertThat(violation.path()).containsExactly(new PathSegment.Property("number"));
		});
		// a null input is rejected under the property name, with the given locale
		assertThat(payment.validate(null, Locale.JAPAN).errors()).singleElement().satisfies(violation -> {
			assertThat(violation.name()).isEmpty();
			assertThat(violation.messageKey()).isEqualTo("object.notNull");
			assertThat(violation.violatedValue()).isNull();
			assertThat(violation.locale()).isEqualTo(Locale.JAPAN);
		});
		assertThat(payment.named("payment").validate(null).errors()).singleElement()
			.extracting(ConstraintViolation::name)
			.isEqualTo("payment");
		// named and prefixed locate the violations of the selected case
		assertThat(payment.named("payment").validate(new Card("41")).errors()).singleElement().satisfies(violation -> {
			assertThat(violation.name()).isEqualTo("payment.number");
			assertThat(violation.path()).containsExactly(new PathSegment.Property("payment"),
					new PathSegment.Property("number"));
		});
		// andThen works on the value of the selected case
		final ValueValidator<Payment, String> typeName = (p, locale, context) -> Validated
			.successWith(p instanceof Card ? "card" : "transfer");
		assertThat(payment.andThen(typeName).validated(new Transfer("123"))).isEqualTo("transfer");
		assertThat(payment.andThen(typeName).validate(new Card("41")).errors()).singleElement()
			.extracting(ConstraintViolation::messageKey)
			.isEqualTo("charSequence.pattern");
		// the other combinators accept null or reject untested input as usual
		assertThat(payment.optional().validated(null)).isEmpty();
		assertThatThrownBy(() -> ValueValidator.<Payment>switchOn().caseOf(null, cardValidator))
			.isInstanceOf(NullPointerException.class);
		assertThatThrownBy(() -> ValueValidator.<Payment>switchOn().caseOf(Card.class, (Validator<Card>) null))
			.isInstanceOf(NullPointerException.class);
	}

	@Test
	void switchOnReportsOneOfWhenNoCaseMatches() {
		final ValueValidator<CharSequence, CharSequence> text = ValueValidator.<CharSequence>switchOn()
			.caseOf(String.class, Yavi._string("text", c -> c.notBlank()))
			.caseOf(StringBuilder.class, ValidatorBuilder.<StringBuilder>of().build());
		final CharBuffer none = CharBuffer.wrap("x");
		assertThat(text.validate(none).errors()).singleElement().satisfies(violation -> {
			assertThat(violation.name()).isEmpty();
			assertThat(violation.messageKey()).isEqualTo("object.oneOf");
			assertThat(violation.violatedValue()).isSameAs(none);
			assertThat(violation.args()).containsExactly("", List.of("String", "StringBuilder"), none);
			assertThat(violation.params()).containsExactly(Map.entry("values", List.of("String", "StringBuilder")));
			assertThat(violation.message())
				.isEqualTo("The value must be one of the following values: [String, StringBuilder]");
		});
		assertThat(text.named("text").validate(none).errors()).singleElement()
			.extracting(ConstraintViolation::name)
			.isEqualTo("text");
	}

	@Test
	void switchOnUsesTheFirstMatchingCase() {
		final ValueValidator<Animal, Animal> first = ValidatorBuilder.<Animal>of()
			.constraintOnTarget(a -> false, "animal", ViolationMessage.of("animal.invalid", "not an animal"))
			.build()
			.applicative();
		final ValueValidator<Dog, Dog> second = ValidatorBuilder.<Dog>of().build().applicative();
		final ValueValidator<Animal, Animal> animal = ValueValidator.<Animal>switchOn()
			.caseOf(Animal.class, first)
			.caseOf(Dog.class, second);
		assertThat(animal.validate(new Dog()).errors()).singleElement()
			.extracting(ConstraintViolation::messageKey)
			.isEqualTo("animal.invalid");
	}

	@Test
	void switchOnDescribesItsTypedInputAndRejectsUntypedInput() {
		final ValueDescription card = new ValueDescription.Value("number", Card.class, List.of());
		final ValueDescription transfer = new ValueDescription.Value("accountNumber", Transfer.class, List.of());
		final ValueValidator<Payment, Payment> payment = ValueValidator.<Payment>switchOn()
			.caseOf(Card.class, ValidatorBuilder.<Card>of().build().applicative().describedAs(card))
			.caseOf(Transfer.class, ValidatorBuilder.<Transfer>of().build().applicative().describedAs(transfer));
		assertThat(payment.description())
			.isEqualTo(new ValueDescription.NotNull(new ValueDescription.AnyOf(List.of(card, transfer))));
		assertThat(payment.description().acceptsNull()).isFalse();
		assertThatThrownBy(() -> payment.readingWith(InputReader.ofJdkTypes()))
			.isInstanceOf(UnsupportedOperationException.class);
		assertThatThrownBy(payment::untyped).isInstanceOf(UnsupportedOperationException.class);
	}

	sealed interface Payment {

	}

	record Card(String number) implements Payment {

	}

	record Transfer(String accountNumber) implements Payment {

	}

	static class Animal {

	}

	static class Dog extends Animal {

	}

}
