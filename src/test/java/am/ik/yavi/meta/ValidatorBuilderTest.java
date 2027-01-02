/*
 * SPDX-FileCopyrightText: 2018-2026 Toshiaki Maki <makingx@gmail.com>
 * SPDX-License-Identifier: Apache-2.0
 */
package am.ik.yavi.meta;

import java.math.BigDecimal;
import java.math.BigInteger;

import am.ik.yavi.PhoneNumber;
import am.ik.yavi.arguments.Arguments3Validator;
import am.ik.yavi.builder.ArgumentsValidatorBuilder;
import am.ik.yavi.builder.ValidatorBuilder;
import am.ik.yavi.core.ConstraintContext;
import am.ik.yavi.core.ConstraintGroup;
import am.ik.yavi.core.ConstraintViolation;
import am.ik.yavi.core.ConstraintViolations;
import am.ik.yavi.core.ConstraintViolationsException;
import am.ik.yavi.core.PathSegment;
import am.ik.yavi.core.Validator;
import am.ik.yavi.core.ValueValidator;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import org.jspecify.annotations.Nullable;

public class ValidatorBuilderTest {

	@Test
	void allTypesBeanMeta() {
		final Validator<AllTypesBean> validator = ValidatorBuilder.<AllTypesBean>of()
			.constraint(_AllTypesBeanMeta.BIGDECIMALVALUE, c -> c.greaterThan(BigDecimal.ZERO))
			.constraint(_AllTypesBeanMeta.BIGINTEGERVALUE, c -> c.greaterThan(BigInteger.ZERO))
			.constraint(_AllTypesBeanMeta.BOOLEANPRIMITIVEVALUE, c -> c.isTrue())
			.constraint(_AllTypesBeanMeta.BOOLEANVALUE, c -> c.isTrue())
			.constraint(_AllTypesBeanMeta.BYTEPRIMITIVEVALUE, c -> c.greaterThan((byte) 0))
			.constraint(_AllTypesBeanMeta.BYTEVALUE, c -> c.greaterThan((byte) 0))
			.constraint(_AllTypesBeanMeta.CHARACTERPRIMITIVEVALUE, c -> c.greaterThan((char) 0))
			.constraint(_AllTypesBeanMeta.CHARACTERVALUE, c -> c.greaterThan((char) 0))
			.constraint(_AllTypesBeanMeta.DOUBLEPRIMITIVEVALUE, c -> c.greaterThan(0.0))
			.constraint(_AllTypesBeanMeta.DOUBLEVALUE, c -> c.greaterThan(0.0))
			.constraint(_AllTypesBeanMeta.FLOATPRIMITIVEVALUE, c -> c.greaterThan(0.0f))
			.constraint(_AllTypesBeanMeta.FLOATVALUE, c -> c.greaterThan(0.0f))
			.constraint(_AllTypesBeanMeta.INTEGERPRIMITIVEVALUE, c -> c.greaterThan(0))
			.constraint(_AllTypesBeanMeta.INTEGERVALUE, c -> c.greaterThan(0))
			.constraint(_AllTypesBeanMeta.LOCALDATEVALUE, c -> c.notNull())
			.constraint(_AllTypesBeanMeta.LONGPRIMITIVEVALUE, c -> c.greaterThan((long) 0))
			.constraint(_AllTypesBeanMeta.LONGVALUE, c -> c.greaterThan((long) 0))
			.constraint(_AllTypesBeanMeta.SHORTPRIMITIVEVALUE, c -> c.greaterThan((short) 0))
			.constraint(_AllTypesBeanMeta.SHORTVALUE, c -> c.greaterThan((short) 0))
			.constraint(_AllTypesBeanMeta.STRINGVALUE, c -> c.notEmpty())
			//
			.build();

		final AllTypesBean inValidTarget = new AllTypesBean();
		inValidTarget.setBigDecimalValue(BigDecimal.ZERO);
		inValidTarget.setBigIntegerValue(BigInteger.ZERO);
		inValidTarget.setBooleanPrimitiveValue(false);
		inValidTarget.setBooleanValue(false);
		inValidTarget.setBytePrimitiveValue((byte) 0);
		inValidTarget.setByteValue((byte) 0);
		inValidTarget.setCharacterPrimitiveValue((char) 0);
		inValidTarget.setCharacterValue((char) 0);
		inValidTarget.setDoublePrimitiveValue(0.0);
		inValidTarget.setDoubleValue(0.0);
		inValidTarget.setFloatPrimitiveValue(0.0f);
		inValidTarget.setFloatValue(0.0f);
		inValidTarget.setIntegerPrimitiveValue(0);
		inValidTarget.setIntegerValue(0);
		inValidTarget.setLocalDateValue(null);
		inValidTarget.setLongPrimitiveValue(0);
		inValidTarget.setLongValue((long) 0);
		inValidTarget.setShortPrimitiveValue((short) 0);
		inValidTarget.setShortValue((short) 0);
		inValidTarget.setStringValue("");

		final ConstraintViolations constraintViolations = validator.validate(inValidTarget);
		assertThat(constraintViolations.isValid()).isFalse();
		assertThat(constraintViolations.size()).isEqualTo(20);
		assertThat(constraintViolations.get(0).message()).isEqualTo("\"bigDecimalValue\" must be greater than 0");
		assertThat(constraintViolations.get(1).message()).isEqualTo("\"bigIntegerValue\" must be greater than 0");
		assertThat(constraintViolations.get(2).message()).isEqualTo("\"booleanPrimitiveValue\" must be true");
		assertThat(constraintViolations.get(3).message()).isEqualTo("\"booleanValue\" must be true");
		assertThat(constraintViolations.get(4).message()).isEqualTo("\"bytePrimitiveValue\" must be greater than 0");
		assertThat(constraintViolations.get(5).message()).isEqualTo("\"byteValue\" must be greater than 0");
		assertThat(constraintViolations.get(6).message())
			.isEqualTo("\"characterPrimitiveValue\" must be greater than \u0000");
		assertThat(constraintViolations.get(7).message()).isEqualTo("\"characterValue\" must be greater than \u0000");
		assertThat(constraintViolations.get(8).message()).isEqualTo("\"doublePrimitiveValue\" must be greater than 0");
		assertThat(constraintViolations.get(9).message()).isEqualTo("\"doubleValue\" must be greater than 0");
		assertThat(constraintViolations.get(10).message()).isEqualTo("\"floatPrimitiveValue\" must be greater than 0");
		assertThat(constraintViolations.get(11).message()).isEqualTo("\"floatValue\" must be greater than 0");
		assertThat(constraintViolations.get(12).message())
			.isEqualTo("\"integerPrimitiveValue\" must be greater than 0");
		assertThat(constraintViolations.get(13).message()).isEqualTo("\"integerValue\" must be greater than 0");
		assertThat(constraintViolations.get(14).message()).isEqualTo("\"localDateValue\" must not be null");
		assertThat(constraintViolations.get(15).message()).isEqualTo("\"longPrimitiveValue\" must be greater than 0");
		assertThat(constraintViolations.get(16).message()).isEqualTo("\"longValue\" must be greater than 0");
		assertThat(constraintViolations.get(17).message()).isEqualTo("\"shortPrimitiveValue\" must be greater than 0");
		assertThat(constraintViolations.get(18).message()).isEqualTo("\"shortValue\" must be greater than 0");
		assertThat(constraintViolations.get(19).message()).isEqualTo("\"stringValue\" must not be empty");
	}

	@Test
	void allTypesImmutableMeta() {
		final Validator<AllTypesImmutable> validator = ValidatorBuilder.<AllTypesImmutable>of()
			.constraint(_AllTypesImmutableMeta.BIGDECIMALVALUE, c -> c.greaterThan(BigDecimal.ZERO))
			.constraint(_AllTypesImmutableMeta.BIGINTEGERVALUE, c -> c.greaterThan(BigInteger.ZERO))
			.constraint(_AllTypesImmutableMeta.BOOLEANPRIMITIVEVALUE, c -> c.isTrue())
			.constraint(_AllTypesImmutableMeta.BOOLEANVALUE, c -> c.isTrue())
			.constraint(_AllTypesImmutableMeta.BYTEPRIMITIVEVALUE, c -> c.greaterThan((byte) 0))
			.constraint(_AllTypesImmutableMeta.BYTEVALUE, c -> c.greaterThan((byte) 0))
			.constraint(_AllTypesImmutableMeta.CHARACTERPRIMITIVEVALUE, c -> c.greaterThan((char) 0))
			.constraint(_AllTypesImmutableMeta.CHARACTERVALUE, c -> c.greaterThan((char) 0))
			.constraint(_AllTypesImmutableMeta.DOUBLEPRIMITIVEVALUE, c -> c.greaterThan(0.0))
			.constraint(_AllTypesImmutableMeta.DOUBLEVALUE, c -> c.greaterThan(0.0))
			.constraint(_AllTypesImmutableMeta.FLOATPRIMITIVEVALUE, c -> c.greaterThan(0.0f))
			.constraint(_AllTypesImmutableMeta.FLOATVALUE, c -> c.greaterThan(0.0f))
			.constraint(_AllTypesImmutableMeta.INTEGERPRIMITIVEVALUE, c -> c.greaterThan(0))
			.constraint(_AllTypesImmutableMeta.INTEGERVALUE, c -> c.greaterThan(0))
			.constraint(_AllTypesImmutableMeta.LOCALDATEVALUE, c -> c.notNull())
			.constraint(_AllTypesImmutableMeta.LONGPRIMITIVEVALUE, c -> c.greaterThan((long) 0))
			.constraint(_AllTypesImmutableMeta.LONGVALUE, c -> c.greaterThan((long) 0))
			.constraint(_AllTypesImmutableMeta.SHORTPRIMITIVEVALUE, c -> c.greaterThan((short) 0))
			.constraint(_AllTypesImmutableMeta.SHORTVALUE, c -> c.greaterThan((short) 0))
			.constraint(_AllTypesImmutableMeta.STRINGVALUE, c -> c.notEmpty())
			//
			.build();

		final AllTypesImmutable inValidTarget = new AllTypesImmutable("", false, false, (char) 0, (char) 0, (byte) 0,
				(byte) 0, (short) 0, (short) 0, 0, 0, (long) 0, 0, 0.0f, 0.0f, 0.0, 0.0, BigInteger.ZERO,
				BigDecimal.ZERO, null);

		final ConstraintViolations constraintViolations = validator.validate(inValidTarget);
		assertThat(constraintViolations.isValid()).isFalse();
		assertThat(constraintViolations.size()).isEqualTo(20);
		assertThat(constraintViolations.get(0).message()).isEqualTo("\"bigDecimalValue\" must be greater than 0");
		assertThat(constraintViolations.get(1).message()).isEqualTo("\"bigIntegerValue\" must be greater than 0");
		assertThat(constraintViolations.get(2).message()).isEqualTo("\"booleanPrimitiveValue\" must be true");
		assertThat(constraintViolations.get(3).message()).isEqualTo("\"booleanValue\" must be true");
		assertThat(constraintViolations.get(4).message()).isEqualTo("\"bytePrimitiveValue\" must be greater than 0");
		assertThat(constraintViolations.get(5).message()).isEqualTo("\"byteValue\" must be greater than 0");
		assertThat(constraintViolations.get(6).message())
			.isEqualTo("\"characterPrimitiveValue\" must be greater than \u0000");
		assertThat(constraintViolations.get(7).message()).isEqualTo("\"characterValue\" must be greater than \u0000");
		assertThat(constraintViolations.get(8).message()).isEqualTo("\"doublePrimitiveValue\" must be greater than 0");
		assertThat(constraintViolations.get(9).message()).isEqualTo("\"doubleValue\" must be greater than 0");
		assertThat(constraintViolations.get(10).message()).isEqualTo("\"floatPrimitiveValue\" must be greater than 0");
		assertThat(constraintViolations.get(11).message()).isEqualTo("\"floatValue\" must be greater than 0");
		assertThat(constraintViolations.get(12).message())
			.isEqualTo("\"integerPrimitiveValue\" must be greater than 0");
		assertThat(constraintViolations.get(13).message()).isEqualTo("\"integerValue\" must be greater than 0");
		assertThat(constraintViolations.get(14).message()).isEqualTo("\"localDateValue\" must not be null");
		assertThat(constraintViolations.get(15).message()).isEqualTo("\"longPrimitiveValue\" must be greater than 0");
		assertThat(constraintViolations.get(16).message()).isEqualTo("\"longValue\" must be greater than 0");
		assertThat(constraintViolations.get(17).message()).isEqualTo("\"shortPrimitiveValue\" must be greater than 0");
		assertThat(constraintViolations.get(18).message()).isEqualTo("\"shortValue\" must be greater than 0");
		assertThat(constraintViolations.get(19).message()).isEqualTo("\"stringValue\" must not be empty");
	}

	@Test
	void allTypesFieldMeta() {
		final Validator<AllTypesField> validator = ValidatorBuilder.<AllTypesField>of()
			.constraint(_AllTypesFieldMeta.BIGDECIMALVALUE, c -> c.greaterThan(BigDecimal.ZERO))
			.constraint(_AllTypesFieldMeta.BIGINTEGERVALUE, c -> c.greaterThan(BigInteger.ZERO))
			.constraint(_AllTypesFieldMeta.BOOLEANPRIMITIVEVALUE, c -> c.isTrue())
			.constraint(_AllTypesFieldMeta.BOOLEANVALUE, c -> c.isTrue())
			.constraint(_AllTypesFieldMeta.BYTEPRIMITIVEVALUE, c -> c.greaterThan((byte) 0))
			.constraint(_AllTypesFieldMeta.BYTEVALUE, c -> c.greaterThan((byte) 0))
			.constraint(_AllTypesFieldMeta.CHARACTERPRIMITIVEVALUE, c -> c.greaterThan((char) 0))
			.constraint(_AllTypesFieldMeta.CHARACTERVALUE, c -> c.greaterThan((char) 0))
			.constraint(_AllTypesFieldMeta.DOUBLEPRIMITIVEVALUE, c -> c.greaterThan(0.0))
			.constraint(_AllTypesFieldMeta.DOUBLEVALUE, c -> c.greaterThan(0.0))
			.constraint(_AllTypesFieldMeta.FLOATPRIMITIVEVALUE, c -> c.greaterThan(0.0f))
			.constraint(_AllTypesFieldMeta.FLOATVALUE, c -> c.greaterThan(0.0f))
			.constraint(_AllTypesFieldMeta.INTEGERPRIMITIVEVALUE, c -> c.greaterThan(0))
			.constraint(_AllTypesFieldMeta.INTEGERVALUE, c -> c.greaterThan(0))
			.constraint(_AllTypesFieldMeta.LOCALDATEVALUE, c -> c.notNull())
			.constraint(_AllTypesFieldMeta.LONGPRIMITIVEVALUE, c -> c.greaterThan((long) 0))
			.constraint(_AllTypesFieldMeta.LONGVALUE, c -> c.greaterThan((long) 0))
			.constraint(_AllTypesFieldMeta.SHORTPRIMITIVEVALUE, c -> c.greaterThan((short) 0))
			.constraint(_AllTypesFieldMeta.SHORTVALUE, c -> c.greaterThan((short) 0))
			.constraint(_AllTypesFieldMeta.STRINGVALUE, c -> c.notEmpty())
			//
			.build();

		final AllTypesField inValidTarget = new AllTypesField("", false, false, (char) 0, (char) 0, (byte) 0, (byte) 0,
				(short) 0, (short) 0, 0, 0, (long) 0, 0, 0.0f, 0.0f, 0.0, 0.0, BigInteger.ZERO, BigDecimal.ZERO, null);

		final ConstraintViolations constraintViolations = validator.validate(inValidTarget);
		assertThat(constraintViolations.isValid()).isFalse();
		assertThat(constraintViolations.size()).isEqualTo(20);
		assertThat(constraintViolations.get(0).message()).isEqualTo("\"bigDecimalValue\" must be greater than 0");
		assertThat(constraintViolations.get(1).message()).isEqualTo("\"bigIntegerValue\" must be greater than 0");
		assertThat(constraintViolations.get(2).message()).isEqualTo("\"booleanPrimitiveValue\" must be true");
		assertThat(constraintViolations.get(3).message()).isEqualTo("\"booleanValue\" must be true");
		assertThat(constraintViolations.get(4).message()).isEqualTo("\"bytePrimitiveValue\" must be greater than 0");
		assertThat(constraintViolations.get(5).message()).isEqualTo("\"byteValue\" must be greater than 0");
		assertThat(constraintViolations.get(6).message())
			.isEqualTo("\"characterPrimitiveValue\" must be greater than \u0000");
		assertThat(constraintViolations.get(7).message()).isEqualTo("\"characterValue\" must be greater than \u0000");
		assertThat(constraintViolations.get(8).message()).isEqualTo("\"doublePrimitiveValue\" must be greater than 0");
		assertThat(constraintViolations.get(9).message()).isEqualTo("\"doubleValue\" must be greater than 0");
		assertThat(constraintViolations.get(10).message()).isEqualTo("\"floatPrimitiveValue\" must be greater than 0");
		assertThat(constraintViolations.get(11).message()).isEqualTo("\"floatValue\" must be greater than 0");
		assertThat(constraintViolations.get(12).message())
			.isEqualTo("\"integerPrimitiveValue\" must be greater than 0");
		assertThat(constraintViolations.get(13).message()).isEqualTo("\"integerValue\" must be greater than 0");
		assertThat(constraintViolations.get(14).message()).isEqualTo("\"localDateValue\" must not be null");
		assertThat(constraintViolations.get(15).message()).isEqualTo("\"longPrimitiveValue\" must be greater than 0");
		assertThat(constraintViolations.get(16).message()).isEqualTo("\"longValue\" must be greater than 0");
		assertThat(constraintViolations.get(17).message()).isEqualTo("\"shortPrimitiveValue\" must be greater than 0");
		assertThat(constraintViolations.get(18).message()).isEqualTo("\"shortValue\" must be greater than 0");
		assertThat(constraintViolations.get(19).message()).isEqualTo("\"stringValue\" must not be empty");
	}

	@Test
	void constructorArguments() {
		final Arguments3Validator<String, String, Integer, Person> validator = ArgumentsValidatorBuilder.of(Person::new)
			.builder(b -> b.constraint(_PersonArgumentsMeta.FIRSTNAME, c -> c.greaterThanOrEqual(1).lessThanOrEqual(50))
				.constraint(_PersonArgumentsMeta.LASTNAME, c -> c.greaterThanOrEqual(1).lessThanOrEqual(50))
				.constraint(_PersonArgumentsMeta.AGE, c -> c.greaterThanOrEqual(20).lessThanOrEqual(99)))
			.build();

		assertThatThrownBy(() -> validator.validated("", "", 0))
			.isInstanceOfSatisfying(ConstraintViolationsException.class, e -> {
				final ConstraintViolations violations = e.violations();
				assertThat(violations.isValid()).isFalse();
				assertThat(violations.size()).isEqualTo(3);
				assertThat(violations.get(0).message())
					.isEqualTo("The size of \"firstName\" must be greater than or equal to 1. The given size is 0");
				assertThat(violations.get(1).message())
					.isEqualTo("The size of \"lastName\" must be greater than or equal to 1. The given size is 0");
				assertThat(violations.get(2).message()).isEqualTo("\"age\" must be greater than or equal to 20");
			});
	}

	@Test
	void methodArguments() {
		final UserService userService = new UserService();
		final Arguments3Validator<UserService, String, String, User> validator = ArgumentsValidatorBuilder
			.<UserService, String, String, User>of((service, email, name) -> service.createUser(email, name)) //
			.builder(b -> b //
				.constraint(_UserServiceCreateUserArgumentsMeta.USERSERVICE, c -> c.notNull())
				.constraint(_UserServiceCreateUserArgumentsMeta.EMAIL, c -> c.email())
				.constraint(_UserServiceCreateUserArgumentsMeta.NAME, c -> c.notNull()))
			.build();

		assertThatThrownBy(() -> validator.validated(userService, "jd", null)) //
			.isInstanceOfSatisfying(ConstraintViolationsException.class,
					e -> assertThat(e.getMessage()).isEqualTo("Constraint violations found!" + System.lineSeparator()
							+ "* \"email\" must be a valid email address" + System.lineSeparator()
							+ "* \"name\" must not be null"));
	}

	@Test
	void nested() {
		final Validator<Address> validator = ValidatorBuilder.<Address>of() //
			.nest(_AddressMeta.COUNTRY, b -> b //
				.constraint(_Address_CountryMeta.NAME, c -> c //
					.greaterThanOrEqual(2) //
					.lessThanOrEqual(16)))
			.constraint(_AddressMeta.STREET, c -> c //
				.greaterThanOrEqual(2) //
				.lessThanOrEqual(100))
			.nest(_AddressMeta.PHONENUMBER, b -> b //
				.constraint(_Address_PhoneNumberMeta.VALUE, c -> c //
					.greaterThanOrEqual(8) //
					.lessThanOrEqual(16)))
			.build();

		final ConstraintViolations violations = validator
			.validate(new Address(new Address.Country(""), "", new Address.PhoneNumber("")));

		assertThat(violations.isValid()).isFalse();
		assertThat(violations.size()).isEqualTo(3);
		assertThat(violations.get(0).message())
			.isEqualTo("The size of \"country.name\" must be greater than or equal to 2. The given size is 0");
		assertThat(violations.get(1).message())
			.isEqualTo("The size of \"street\" must be greater than or equal to 2. The given size is 0");
		assertThat(violations.get(2).message())
			.isEqualTo("The size of \"phoneNumber.value\" must be greater than or equal to 8. The given size is 0");
	}

	@Test
	@SuppressWarnings("NullAway")
	void composedPropertyPath() {
		final StringPropertyPath<Address> countryName = _AddressMeta.COUNTRY.andThen(_Address_CountryMeta.NAME);
		assertThat(countryName.name()).isEqualTo("country.name");
		assertThat(countryName.names()).containsExactly("country", "name");
		assertThat(
				countryName.toValue().apply(new Address(new Address.Country("Japan"), "", new Address.PhoneNumber(""))))
			.isEqualTo("Japan");
		// an object path composes further
		final StringPropertyPath<Company> companyCountryName = _CompanyMeta.ADDRESS.andThen(_AddressMeta.COUNTRY)
			.andThen(_Address_CountryMeta.NAME);
		assertThat(companyCountryName.name()).isEqualTo("address.country.name");
		assertThat(companyCountryName.names()).containsExactly("address", "country", "name");
		assertThat(companyCountryName.toValue()
			.apply(new Company(new Address(new Address.Country("Japan"), "", new Address.PhoneNumber("")))))
			.isEqualTo("Japan");
		final Address noCountry = new Address(null, "", new Address.PhoneNumber(""));
		assertThat(countryName.toValue().apply(noCountry)).isNull();
		assertThat(countryNameOf(null)).isNull();

		// a single-property meta keeps its name and path
		assertThat(_AddressMeta.STREET.names()).containsExactly("street");
		final ConstraintViolations single = ValidatorBuilder.<Address>of()
			.constraint(_AddressMeta.STREET, c -> c.greaterThanOrEqual(2))
			.build()
			.validate(new Address(new Address.Country("Japan"), "", new Address.PhoneNumber("")));
		assertThat(single).singleElement().satisfies(violation -> {
			assertThat(violation.name()).isEqualTo("street");
			assertThat(violation.path()).containsExactly(new PathSegment.Property("street"));
		});

		// a constraint on a composed path reports the composed flat name and path
		final Validator<Address> validator = ValidatorBuilder.<Address>of()
			.constraint(countryName, c -> c.greaterThanOrEqual(2))
			.build();
		final ConstraintViolations violations = validator
			.validate(new Address(new Address.Country(""), "", new Address.PhoneNumber("")));
		assertThat(violations).singleElement().satisfies(violation -> {
			assertThat(violation.name()).isEqualTo("country.name");
			assertThat(violation.message())
				.isEqualTo("The size of \"country.name\" must be greater than or equal to 2. The given size is 0");
			assertThat(violation.path()).containsExactly(new PathSegment.Property("country"),
					new PathSegment.Property("name"));
			assertThat(violation.pointer()).isEqualTo("/country/name");
		});
		// the message key separator joins the flat name, not the structured path
		final ConstraintViolations separated = new ValidatorBuilder<Address>("_")
			.constraint(countryName, c -> c.greaterThanOrEqual(2))
			.build()
			.validate(new Address(new Address.Country(""), "", new Address.PhoneNumber("")));
		assertThat(separated).singleElement().satisfies(violation -> {
			assertThat(violation.name()).isEqualTo("country_name");
			assertThat(violation.message())
				.isEqualTo("The size of \"country_name\" must be greater than or equal to 2. The given size is 0");
			assertThat(violation.path()).containsExactly(new PathSegment.Property("country"),
					new PathSegment.Property("name"));
		});
		// a null intermediate value is validated as null: valid unless a constraint
		// rejects
		// null, and notNull reports the composed name
		assertThat(validator.validate(noCountry).isValid()).isTrue();
		final ConstraintViolations notNull = ValidatorBuilder.<Address>of()
			.constraint(countryName, c -> c.notNull())
			.build()
			.validate(noCountry);
		assertThat(notNull).singleElement().satisfies(violation -> {
			assertThat(violation.name()).isEqualTo("country.name");
			assertThat(violation.message()).isEqualTo("\"country.name\" must not be null");
			assertThat(violation.path()).containsExactly(new PathSegment.Property("country"),
					new PathSegment.Property("name"));
		});

		// a nested validator on a composed path prefixes the nested violations with it
		final Validator<Address.Country> countryValidator = ValidatorBuilder.<Address.Country>of()
			.constraint(_Address_CountryMeta.NAME, c -> c.notNull().greaterThanOrEqual(2))
			.build();
		final Validator<Company> nested = ValidatorBuilder.<Company>of()
			.nest(_CompanyMeta.ADDRESS.andThen(_AddressMeta.COUNTRY), countryValidator)
			.build();
		final ConstraintViolations nestedViolations = nested
			.validate(new Company(new Address(new Address.Country(""), "", new Address.PhoneNumber(""))));
		assertThat(nestedViolations).singleElement().satisfies(violation -> {
			assertThat(violation.name()).isEqualTo("address.country.name");
			assertThat(violation.message()).isEqualTo(
					"The size of \"address.country.name\" must be greater than or equal to 2. The given size is 0");
			assertThat(violation.path()).containsExactly(new PathSegment.Property("address"),
					new PathSegment.Property("country"), new PathSegment.Property("name"));
			assertThat(violation.pointer()).isEqualTo("/address/country/name");
		});
		assertThat(nested.validate(new Company(noCountry))).singleElement().satisfies(violation -> {
			assertThat(violation.name()).isEqualTo("address.country");
			assertThat(violation.messageKey()).isEqualTo("object.notNull");
			assertThat(violation.path()).containsExactly(new PathSegment.Property("address"),
					new PathSegment.Property("country"));
		});
		// nestIfPresent skips a null intermediate and uses the separator of the builder
		final Validator<Company> nestedIfPresent = new ValidatorBuilder<Company>("_")
			.nestIfPresent(_CompanyMeta.ADDRESS.andThen(_AddressMeta.COUNTRY),
					b -> b.constraint(_Address_CountryMeta.NAME, c -> c.greaterThanOrEqual(2)))
			.build();
		assertThat(nestedIfPresent.validate(new Company(noCountry)).isValid()).isTrue();
		final ConstraintViolations nestedSeparated = nestedIfPresent
			.validate(new Company(new Address(new Address.Country(""), "", new Address.PhoneNumber(""))));
		assertThat(nestedSeparated).singleElement()
			.extracting(violation -> violation.name())
			.isEqualTo("address_country_name");
	}

	@SuppressWarnings("NullAway")
	private static @Nullable String countryNameOf(@Nullable Address address) {
		return _AddressMeta.COUNTRY.andThen(_Address_CountryMeta.NAME).toValue().apply(address);
	}

	@Test
	void conditionalValueValidators() {
		ConstraintGroup group = ConstraintGroup.of("JP");
		ValueValidator<String, @Nullable String> passThrough = ValueValidator.passThrough();
		ValueValidator<String, String> validator = ValidatorBuilder.<String>of()
			.constraintOnCondition((String address, ConstraintContext c) -> !"JP".equalsIgnoreCase(c.name()),
					passThrough)
			.constraintOnGroup(group, PhoneNumber.validator().applicative().compose(PhoneNumber::new))
			.build()
			.applicative();
		assertThat(validator.validate("1234", group).isValid()).isFalse();
		assertThat(validator.validate("1234").isValid()).isTrue();
	}

	@Test
	void caseOfAppliesVariantSpecificConstraints() {
		final Validator<Payment> validator = ValidatorBuilder.<Payment>of()
			._string(Payment::id, "id", c -> c.notBlank())
			.caseOf(Card.class, b -> b._string(Card::number, "number", c -> c.notBlank().pattern("[0-9]{4}")))
			.caseOf(Transfer.class,
					ValidatorBuilder.<Transfer>of()
						._string(Transfer::accountNumber, "accountNumber", c -> c.notBlank().startsWith("T"))
						.build())
			.build();
		// only the case of the runtime type is applied
		assertThat(validator.validate(new Card("p1", "4111")).isValid()).isTrue();
		assertThat(validator.validate(new Transfer("p2", "T123")).isValid()).isTrue();
		// the violations of the case are accumulated with the other constraints, with
		// the names and paths built for the variant
		final ConstraintViolations cardViolations = validator.validate(new Card("", "41"));
		assertThat(cardViolations).hasSize(2);
		assertThat(cardViolations).extracting(ConstraintViolation::name).containsExactly("id", "number");
		assertThat(cardViolations.get(1).path()).containsExactly(new PathSegment.Property("number"));
		assertThat(validator.validate(new Transfer("p1", "123"))).singleElement().satisfies(violation -> {
			assertThat(violation.name()).isEqualTo("accountNumber");
			assertThat(violation.path()).containsExactly(new PathSegment.Property("accountNumber"));
		});
		// the builder is fail-fast: the variant validator is applied fail-fast too
		final ConstraintViolations failFast = ValidatorBuilder.<Payment>of()
			.caseOf(Card.class, b -> b._string(Card::number, "number", c -> c.notBlank().pattern("[0-9]{4}")))
			.failFast(true)
			.build()
			.validate(new Card("p1", "41"));
		assertThat(failFast).singleElement().extracting(ConstraintViolation::name).isEqualTo("number");
		// a nested builder prefixes the violations of the variant with its path
		record PaymentHolder(String reference, Payment payment) {
		}
		final Validator<PaymentHolder> holder = ValidatorBuilder.<PaymentHolder>of()
			.nest(PaymentHolder::payment, "payment", validator)
			.build();
		assertThat(holder.validate(new PaymentHolder("r1", new Card("p1", "41")))).singleElement()
			.satisfies(violation -> {
				assertThat(violation.name()).isEqualTo("payment.number");
				assertThat(violation.path()).containsExactly(new PathSegment.Property("payment"),
						new PathSegment.Property("number"));
			});
	}

	sealed interface Payment {

		String id();

	}

	record Card(String id, String number) implements Payment {
	}

	record Transfer(String id, String accountNumber) implements Payment {
	}

}
