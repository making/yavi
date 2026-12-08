/*
 * SPDX-FileCopyrightText: 2018-2026 Toshiaki Maki <makingx@gmail.com>
 * SPDX-License-Identifier: Apache-2.0
 */
package am.ik.yavi.builder

import am.ik.yavi.core.ConstraintGroup
import am.ik.yavi.core.Group
import org.assertj.core.api.Assertions
import org.junit.jupiter.api.Test
import java.math.BigDecimal
import java.math.BigInteger
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.OffsetDateTime
import java.time.ZonedDateTime
import java.time.temporal.ChronoUnit


data class DemoString(var x: String?)
data class DemoStringNotNullable(var x: String)
data class DemoBoolean(var x: Boolean?)
data class DemoInt(var x: Int?)
data class DemoChar(val x: Char?)
data class DemoByte(val x: Byte?)
data class DemoShort(val x: Short?)
data class DemoLong(val x: Long?)
data class DemoFloat(val x: Float?)
data class DemoBigInteger(val x: BigInteger?)
data class DemoBigDecimal(val x: BigDecimal?)
data class DemoLocalTime(val x: LocalTime?)
data class DemoLocalDate(val x: LocalDate?)
data class DemoLocalDateTime(val x: LocalDateTime?)
data class DemoZonedDateTime(val x: ZonedDateTime?)
data class DemoOffsetDateTime(val x: OffsetDateTime?)
data class DemoInstant(val x: Instant?)
data class DemoCollection(val x: Collection<String>?)
data class DemoMap(val x: Map<String, String>?)
data class DemoArray(val x: Array<String>?)
data class DemoBooleanArray(val x: BooleanArray?)
data class DemoCharArray(val x: CharArray?)
data class DemoByteArray(val x: ByteArray?)
data class DemoShortArray(val x: ShortArray?)
data class DemoIntArray(val x: IntArray?)
data class DemoLongArray(val x: LongArray?)
data class DemoFloatArray(val x: FloatArray?)
data class DemoDoubleArray(val x: DoubleArray?)
data class DemoNested(val x: DemoString)
data class DemoNestedIfPresent(val x: DemoString?)
data class DemoForEachCollection(val x: Collection<DemoString>)
data class DemoForEachIfPresentCollection(val x: Collection<DemoString>?)
data class DemoForEachCollectionOfNullableElements(val x: Collection<DemoString?>)
data class DemoForEachIfPresentCollectionOfNullableElements(val x: Collection<DemoString?>?)
data class DemoForEachMap(val x: Map<String, DemoString>)
data class DemoForEachIfPresentMap(val x: Map<String, DemoString?>?)
data class DemoForEachArray(val x: Array<DemoString>)
data class DemoForEachIfPresentArray(val x: Array<DemoString?>?)
data class DemoUnwrap(val x: Int, val y: Int)
data class DemoEnum(val color: Color) {
	enum class Color {
		RED,
		GREEN,
		BLUE
	}
}

data class DemoEnumNullable(val color: DemoEnum.Color?)

class ValidatorBuilderKtDslTest {
	private val demoStringValidator = validator<DemoString> {
		DemoString::x {
			greaterThan(1)
			lessThan(5)
		}
	}

	@Test
	fun constraintOnCharSequence() {
		val validator = validator<DemoString> {
			DemoString::x {
				notEmpty()
				lessThan(5)
			}
		}

		var demo = DemoString("foo")
		var violations = validator.validate(demo)
		Assertions.assertThat(violations.isValid).isTrue()

		demo = DemoString(null)
		violations = validator.validate(demo)
		Assertions.assertThat(violations.isValid).isFalse()
		Assertions.assertThat(violations.size).isEqualTo(1)
		var violation = violations[0]
		Assertions.assertThat(violation.message()).isEqualTo(""""x" must not be empty""")
		Assertions.assertThat(violation.messageKey()).isEqualTo("container.notEmpty")

		demo = DemoString("")
		violations = validator.validate(demo)
		Assertions.assertThat(violations.isValid).isFalse()
		Assertions.assertThat(violations.size).isEqualTo(1)
		violation = violations[0]
		Assertions.assertThat(violation.message()).isEqualTo(""""x" must not be empty""")
		Assertions.assertThat(violation.messageKey()).isEqualTo("container.notEmpty")

		demo = DemoString("foofoo")
		violations = validator.validate(demo)
		Assertions.assertThat(violations.isValid).isFalse()
		Assertions.assertThat(violations.size).isEqualTo(1)
		violation = violations[0]
		Assertions.assertThat(violation.message())
			.isEqualTo("""The size of "x" must be less than 5. The given size is 6""")
		Assertions.assertThat(violation.messageKey()).isEqualTo("container.lessThan")
	}

	@Test
	fun constraintOnCharSequenceNamed() {
		val validator = validator<DemoString> {
			(DemoString::x)("named") {
				notEmpty()
				lessThan(5)
			}
		}

		var demo = DemoString("foo")
		var violations = validator.validate(demo)
		Assertions.assertThat(violations.isValid).isTrue()

		demo = DemoString(null)
		violations = validator.validate(demo)
		Assertions.assertThat(violations.isValid).isFalse()
		Assertions.assertThat(violations.size).isEqualTo(1)
		var violation = violations[0]
		Assertions.assertThat(violation.message())
			.isEqualTo(""""named" must not be empty""")
		Assertions.assertThat(violation.messageKey()).isEqualTo("container.notEmpty")

		demo = DemoString("")
		violations = validator.validate(demo)
		Assertions.assertThat(violations.isValid).isFalse()
		Assertions.assertThat(violations.size).isEqualTo(1)
		violation = violations[0]
		Assertions.assertThat(violation.message())
			.isEqualTo(""""named" must not be empty""")
		Assertions.assertThat(violation.messageKey()).isEqualTo("container.notEmpty")

		demo = DemoString("foofoo")
		violations = validator.validate(demo)
		Assertions.assertThat(violations.isValid).isFalse()
		Assertions.assertThat(violations.size).isEqualTo(1)
		violation = violations[0]
		Assertions.assertThat(violation.message())
			.isEqualTo("""The size of "named" must be less than 5. The given size is 6""")
		Assertions.assertThat(violation.messageKey()).isEqualTo("container.lessThan")
	}

	@Test
	fun constraintOnCharSequenceIfPresent() {
		val validator = validator<DemoString> {
			DemoString::x {
				lessThan(5)
			}
		}

		var demo = DemoString("foo")
		var violations = validator.validate(demo)
		Assertions.assertThat(violations.isValid).isTrue()

		demo = DemoString(null)
		violations = validator.validate(demo)
		Assertions.assertThat(violations.isValid).isTrue()

		demo = DemoString("")
		violations = validator.validate(demo)
		Assertions.assertThat(violations.isValid).isTrue()

		demo = DemoString("foofoo")
		violations = validator.validate(demo)
		Assertions.assertThat(violations.isValid).isFalse()
		Assertions.assertThat(violations.size).isEqualTo(1)
		var violation = violations[0]
		Assertions.assertThat(violation.message())
			.isEqualTo("""The size of "x" must be less than 5. The given size is 6""")
		Assertions.assertThat(violation.messageKey()).isEqualTo("container.lessThan")
	}

	@Test
	fun constraintOnCharSequenceNotNullable() {
		val validator = validator<DemoStringNotNullable> {
			DemoStringNotNullable::x {
				notEmpty()
				lessThan(5)
			}
		}

		var demo = DemoStringNotNullable("foo")
		var violations = validator.validate(demo)
		Assertions.assertThat(violations.isValid).isTrue()

		demo = DemoStringNotNullable("")
		violations = validator.validate(demo)
		Assertions.assertThat(violations.isValid).isFalse()
		Assertions.assertThat(violations.size).isEqualTo(1)
		var violation = violations[0]
		Assertions.assertThat(violation.message()).isEqualTo(""""x" must not be empty""")
		Assertions.assertThat(violation.messageKey()).isEqualTo("container.notEmpty")

		demo = DemoStringNotNullable("foofoo")
		violations = validator.validate(demo)
		Assertions.assertThat(violations.isValid).isFalse()
		Assertions.assertThat(violations.size).isEqualTo(1)
		violation = violations[0]
		Assertions.assertThat(violation.message())
			.isEqualTo("""The size of "x" must be less than 5. The given size is 6""")
		Assertions.assertThat(violation.messageKey()).isEqualTo("container.lessThan")
	}

	@Test
	fun constraintOnENUM() {
		val validator = validator<DemoEnum> {
			DemoEnum::color {
			equalTo(DemoEnum.Color.BLUE)
			}
		}

		var demo = DemoEnum(DemoEnum.Color.BLUE)
		var violations = validator.validate(demo)
		Assertions.assertThat(violations.isValid).isTrue()

		demo = DemoEnum(DemoEnum.Color.RED)
		violations = validator.validate(demo)
		Assertions.assertThat(violations.isValid).isFalse()
		Assertions.assertThat(violations.size).isEqualTo(1)
		val violation = violations[0]
		Assertions.assertThat(violation.message()).isEqualTo("\"color\" must be equal to BLUE")
	}

	@Test
	fun constraintOnNullableENUM() {
		val validator = validator<DemoEnumNullable> {
			DemoEnumNullable::color {
				oneOf(DemoEnum.Color.BLUE, DemoEnum.Color.GREEN)
			}
		}

		var violations = validator.validate(DemoEnumNullable(DemoEnum.Color.BLUE))
		Assertions.assertThat(violations.isValid).isTrue()

		violations = validator.validate(DemoEnumNullable(null))
		Assertions.assertThat(violations.isValid).isTrue()

		violations = validator.validate(DemoEnumNullable(DemoEnum.Color.RED))
		Assertions.assertThat(violations.isValid).isFalse()
		Assertions.assertThat(violations.size).isEqualTo(1)
		Assertions.assertThat(violations[0].messageKey()).isEqualTo("object.oneOf")
	}

	@Test
	fun constraintOnBoolean() {
		val validator = validator<DemoBoolean> {
			DemoBoolean::x { isTrue }
		}

		var demo = DemoBoolean(true)
		var violations = validator.validate(demo)
		Assertions.assertThat(violations.isValid).isTrue()

		demo = DemoBoolean(false)
		violations = validator.validate(demo)
		Assertions.assertThat(violations.isValid).isFalse()
		Assertions.assertThat(violations.size).isEqualTo(1)
		val violation = violations[0]
		Assertions.assertThat(violation.message()).isEqualTo(""""x" must be true""")
		Assertions.assertThat(violation.messageKey()).isEqualTo("boolean.isTrue")
	}

	@Test
	fun constraintOnInteger() {
		val validator = validator<DemoInt> {
			DemoInt::x { greaterThan(1).lessThan(10) }
		}

		var demo = DemoInt(5)
		var violations = validator.validate(demo)
		Assertions.assertThat(violations.isValid).isTrue()

		demo = DemoInt(100)
		violations = validator.validate(demo)
		Assertions.assertThat(violations.isValid).isFalse()
		Assertions.assertThat(violations.size).isEqualTo(1)
		val violation = violations[0]
		Assertions.assertThat(violation.message())
			.isEqualTo(""""x" must be less than 10""")
		Assertions.assertThat(violation.messageKey()).isEqualTo("numeric.lessThan")
	}

	@Test
	fun constraintOnChar() {
		val validator = validator<DemoChar> {
			DemoChar::x { greaterThan('a').lessThan('z') }
		}

		var demo = DemoChar('c')
		var violations = validator.validate(demo)
		Assertions.assertThat(violations.isValid).isTrue()

		demo = DemoChar('A')
		violations = validator.validate(demo)
		Assertions.assertThat(violations.isValid).isFalse()
		Assertions.assertThat(violations.size).isEqualTo(1)
		val violation = violations[0]
		Assertions.assertThat(violation.message())
			.isEqualTo(""""x" must be greater than a""")
		Assertions.assertThat(violation.messageKey()).isEqualTo("numeric.greaterThan")
	}

	@Test
	fun constraintOnByte() {
		val validator = validator<DemoByte> {
			DemoByte::x { greaterThan(0x0).lessThan(0xf) }
		}

		var demo = DemoByte(0x5)
		var violations = validator.validate(demo)
		Assertions.assertThat(violations.isValid).isTrue()

		demo = DemoByte(0x10)
		violations = validator.validate(demo)
		Assertions.assertThat(violations.isValid).isFalse()
		Assertions.assertThat(violations.size).isEqualTo(1)
		val violation = violations[0]
		Assertions.assertThat(violation.message())
			.isEqualTo(""""x" must be less than 15""")
		Assertions.assertThat(violation.messageKey()).isEqualTo("numeric.lessThan")
	}

	@Test
	fun constraintOnShort() {
		val validator = validator<DemoShort> {
			DemoShort::x { greaterThan(1).lessThan(10) }
		}

		var demo = DemoShort(5)
		var violations = validator.validate(demo)
		Assertions.assertThat(violations.isValid).isTrue()

		demo = DemoShort(100)
		violations = validator.validate(demo)
		Assertions.assertThat(violations.isValid).isFalse()
		Assertions.assertThat(violations.size).isEqualTo(1)
		val violation = violations[0]
		Assertions.assertThat(violation.message())
			.isEqualTo(""""x" must be less than 10""")
		Assertions.assertThat(violation.messageKey()).isEqualTo("numeric.lessThan")
	}

	@Test
	fun constraintOnLong() {
		val validator = validator<DemoLong> {
			DemoLong::x { greaterThan(1).lessThan(10) }
		}

		var demo = DemoLong(5)
		var violations = validator.validate(demo)
		Assertions.assertThat(violations.isValid).isTrue()

		demo = DemoLong(100)
		violations = validator.validate(demo)
		Assertions.assertThat(violations.isValid).isFalse()
		Assertions.assertThat(violations.size).isEqualTo(1)
		val violation = violations[0]
		Assertions.assertThat(violation.message())
			.isEqualTo(""""x" must be less than 10""")
		Assertions.assertThat(violation.messageKey()).isEqualTo("numeric.lessThan")
	}

	@Test
	fun constraintOnFloat() {
		val validator = validator<DemoFloat> {
			DemoFloat::x { greaterThan(0.0f).lessThan(10.0f) }
		}

		var demo = DemoFloat(5.0f)
		var violations = validator.validate(demo)
		Assertions.assertThat(violations.isValid).isTrue()

		demo = DemoFloat(100.0f)
		violations = validator.validate(demo)
		Assertions.assertThat(violations.isValid).isFalse()
		Assertions.assertThat(violations.size).isEqualTo(1)
		val violation = violations[0]
		Assertions.assertThat(violation.message())
			.isEqualTo(""""x" must be less than 10""")
		Assertions.assertThat(violation.messageKey()).isEqualTo("numeric.lessThan")
	}

	@Test
	fun constraintOnBigInteger() {
		val validator = validator<DemoBigInteger> {
			DemoBigInteger::x { greaterThan(BigInteger.ZERO).lessThan(BigInteger.TEN) }
		}

		var demo = DemoBigInteger(BigInteger.valueOf(5))
		var violations = validator.validate(demo)
		Assertions.assertThat(violations.isValid).isTrue()

		demo = DemoBigInteger(BigInteger.valueOf(100))
		violations = validator.validate(demo)
		Assertions.assertThat(violations.isValid).isFalse()
		Assertions.assertThat(violations.size).isEqualTo(1)
		val violation = violations[0]
		Assertions.assertThat(violation.message())
			.isEqualTo(""""x" must be less than 10""")
		Assertions.assertThat(violation.messageKey()).isEqualTo("numeric.lessThan")
	}

	@Test
	fun constraintOnBigDecimal() {
		val validator = validator<DemoBigDecimal> {
			DemoBigDecimal::x { greaterThan(BigDecimal.ZERO).lessThan(BigDecimal.TEN) }
		}

		var demo = DemoBigDecimal(BigDecimal.valueOf(5))
		var violations = validator.validate(demo)
		Assertions.assertThat(violations.isValid).isTrue()

		demo = DemoBigDecimal(BigDecimal.valueOf(100))
		violations = validator.validate(demo)
		Assertions.assertThat(violations.isValid).isFalse()
		Assertions.assertThat(violations.size).isEqualTo(1)
		val violation = violations[0]
		Assertions.assertThat(violation.message())
			.isEqualTo(""""x" must be less than 10""")
		Assertions.assertThat(violation.messageKey()).isEqualTo("numeric.lessThan")
	}

	@Test
	fun constraintOnLocalTime() {
		val validator = validator<DemoLocalTime> {
			DemoLocalTime::x { future() }
		}
		var demo = DemoLocalTime(LocalTime.now().plus(60, ChronoUnit.SECONDS))
		var violations = validator.validate(demo)
		Assertions.assertThat(violations.isValid).isTrue()

		demo = DemoLocalTime(LocalTime.now().minus(60, ChronoUnit.SECONDS))
		violations = validator.validate(demo)
		Assertions.assertThat(violations.isValid).isFalse()
		Assertions.assertThat(violations.size).isEqualTo(1)
		val violation = violations[0]
		Assertions.assertThat(violation.message())
			.isEqualTo(""""x" must be a future date""")
		Assertions.assertThat(violation.messageKey()).isEqualTo("temporal.future")
	}

	@Test
	fun constraintOnLocalDate() {
		val validator = validator<DemoLocalDate> {
			DemoLocalDate::x { future() }
		}
		var demo = DemoLocalDate(LocalDate.now().plus(60, ChronoUnit.DAYS))
		var violations = validator.validate(demo)
		Assertions.assertThat(violations.isValid).isTrue()

		demo = DemoLocalDate(LocalDate.now().minus(60, ChronoUnit.DAYS))
		violations = validator.validate(demo)
		Assertions.assertThat(violations.isValid).isFalse()
		Assertions.assertThat(violations.size).isEqualTo(1)
		val violation = violations[0]
		Assertions.assertThat(violation.message())
			.isEqualTo(""""x" must be a future date""")
		Assertions.assertThat(violation.messageKey()).isEqualTo("temporal.future")
	}

	@Test
	fun constraintOnLocalDateTime() {
		val validator = validator<DemoLocalDateTime> {
			DemoLocalDateTime::x { future() }
		}
		var demo = DemoLocalDateTime(LocalDateTime.now().plus(60, ChronoUnit.SECONDS))
		var violations = validator.validate(demo)
		Assertions.assertThat(violations.isValid).isTrue()

		demo = DemoLocalDateTime(LocalDateTime.now().minus(60, ChronoUnit.SECONDS))
		violations = validator.validate(demo)
		Assertions.assertThat(violations.isValid).isFalse()
		Assertions.assertThat(violations.size).isEqualTo(1)
		val violation = violations[0]
		Assertions.assertThat(violation.message())
			.isEqualTo(""""x" must be a future date""")
		Assertions.assertThat(violation.messageKey()).isEqualTo("temporal.future")
	}

	@Test
	fun constraintOnZonedDateTime() {
		val validator = validator<DemoZonedDateTime> {
			DemoZonedDateTime::x { future() }
		}
		var demo = DemoZonedDateTime(ZonedDateTime.now().plus(60, ChronoUnit.SECONDS))
		var violations = validator.validate(demo)
		Assertions.assertThat(violations.isValid).isTrue()

		demo = DemoZonedDateTime(ZonedDateTime.now().minus(60, ChronoUnit.SECONDS))
		violations = validator.validate(demo)
		Assertions.assertThat(violations.isValid).isFalse()
		Assertions.assertThat(violations.size).isEqualTo(1)
		val violation = violations[0]
		Assertions.assertThat(violation.message())
			.isEqualTo(""""x" must be a future date""")
		Assertions.assertThat(violation.messageKey()).isEqualTo("temporal.future")
	}

	@Test
	fun constraintOnOffsetDateTime() {
		val validator = validator<DemoOffsetDateTime> {
			DemoOffsetDateTime::x { future() }
		}
		var demo = DemoOffsetDateTime(OffsetDateTime.now().plus(60, ChronoUnit.SECONDS))
		var violations = validator.validate(demo)
		Assertions.assertThat(violations.isValid).isTrue()

		demo = DemoOffsetDateTime(OffsetDateTime.now().minus(60, ChronoUnit.SECONDS))
		violations = validator.validate(demo)
		Assertions.assertThat(violations.isValid).isFalse()
		Assertions.assertThat(violations.size).isEqualTo(1)
		val violation = violations[0]
		Assertions.assertThat(violation.message())
			.isEqualTo(""""x" must be a future date""")
		Assertions.assertThat(violation.messageKey()).isEqualTo("temporal.future")
	}

	@Test
	fun constraintOnInstant() {
		val validator = validator<DemoInstant> {
			DemoInstant::x { future() }
		}
		var demo = DemoInstant(Instant.now().plus(60, ChronoUnit.SECONDS))
		var violations = validator.validate(demo)
		Assertions.assertThat(violations.isValid).isTrue()

		demo = DemoInstant(Instant.now().minus(60, ChronoUnit.SECONDS))
		violations = validator.validate(demo)
		Assertions.assertThat(violations.isValid).isFalse()
		Assertions.assertThat(violations.size).isEqualTo(1)
		val violation = violations[0]
		Assertions.assertThat(violation.message())
			.isEqualTo(""""x" must be a future date""")
		Assertions.assertThat(violation.messageKey()).isEqualTo("temporal.future")
	}

	@Test
	fun constraintOnCollection() {
		val validator = validator<DemoCollection> {
			DemoCollection::x { greaterThan(1).lessThan(3) }
		}

		var demo = DemoCollection(listOf("a", "b"))
		var violations = validator.validate(demo)
		Assertions.assertThat(violations.isValid).isTrue()

		demo = DemoCollection(listOf("a", "b", "c"))
		violations = validator.validate(demo)
		Assertions.assertThat(violations.isValid).isFalse()
		Assertions.assertThat(violations.size).isEqualTo(1)
		val violation = violations[0]
		Assertions.assertThat(violation.message())
			.isEqualTo("""The size of "x" must be less than 3. The given size is 3""")
		Assertions.assertThat(violation.messageKey()).isEqualTo("container.lessThan")
	}

	@Test
	fun constraintOnMap() {
		val validator = validator<DemoMap> {
			DemoMap::x { greaterThan(1).lessThan(3) }
		}

		var demo = DemoMap(mapOf("1" to "a", "2" to "a"))
		var violations = validator.validate(demo)
		Assertions.assertThat(violations.isValid).isTrue()

		demo = DemoMap(mapOf("1" to "a", "2" to "b", "3" to "c"))
		violations = validator.validate(demo)
		Assertions.assertThat(violations.isValid).isFalse()
		Assertions.assertThat(violations.size).isEqualTo(1)
		val violation = violations[0]
		Assertions.assertThat(violation.message())
			.isEqualTo("""The size of "x" must be less than 3. The given size is 3""")
		Assertions.assertThat(violation.messageKey()).isEqualTo("container.lessThan")
	}

	@Test
	fun constraintOnArray() {
		val validator = validator<DemoArray> {
			DemoArray::x { greaterThan(1).lessThan(3) }
		}

		var demo = DemoArray(arrayOf("a", "b"))
		var violations = validator.validate(demo)
		Assertions.assertThat(violations.isValid).isTrue()

		demo = DemoArray(arrayOf("a", "b", "c"))
		violations = validator.validate(demo)
		Assertions.assertThat(violations.isValid).isFalse()
		Assertions.assertThat(violations.size).isEqualTo(1)
		val violation = violations[0]
		Assertions.assertThat(violation.message())
			.isEqualTo("""The size of "x" must be less than 3. The given size is 3""")
		Assertions.assertThat(violation.messageKey()).isEqualTo("container.lessThan")
	}

	@Test
	fun constraintOnBooleanArray() {
		val validator = validator<DemoBooleanArray> {
			DemoBooleanArray::x { greaterThan(1).lessThan(3) }
		}

		var demo = DemoBooleanArray(booleanArrayOf(true, true))
		var violations = validator.validate(demo)
		Assertions.assertThat(violations.isValid).isTrue()

		demo = DemoBooleanArray(booleanArrayOf(true, true, true))
		violations = validator.validate(demo)
		Assertions.assertThat(violations.isValid).isFalse()
		Assertions.assertThat(violations.size).isEqualTo(1)
		val violation = violations[0]
		Assertions.assertThat(violation.message())
			.isEqualTo("""The size of "x" must be less than 3. The given size is 3""")
		Assertions.assertThat(violation.messageKey()).isEqualTo("container.lessThan")
	}

	@Test
	fun constraintOnCharArray() {
		val validator = validator<DemoCharArray> {
			DemoCharArray::x { greaterThan(1).lessThan(3) }
		}

		var demo = DemoCharArray(charArrayOf('1', '2'))
		var violations = validator.validate(demo)
		Assertions.assertThat(violations.isValid).isTrue()

		demo = DemoCharArray(charArrayOf('1', '2', '3'))
		violations = validator.validate(demo)
		Assertions.assertThat(violations.isValid).isFalse()
		Assertions.assertThat(violations.size).isEqualTo(1)
		val violation = violations[0]
		Assertions.assertThat(violation.message())
			.isEqualTo("""The size of "x" must be less than 3. The given size is 3""")
		Assertions.assertThat(violation.messageKey()).isEqualTo("container.lessThan")
	}

	@Test
	fun constraintOnByteArray() {
		val validator = validator<DemoByteArray> {
			DemoByteArray::x { greaterThan(1).lessThan(3) }
		}

		var demo = DemoByteArray(byteArrayOf(1, 2))
		var violations = validator.validate(demo)
		Assertions.assertThat(violations.isValid).isTrue()

		demo = DemoByteArray(byteArrayOf(1, 2, 3))
		violations = validator.validate(demo)
		Assertions.assertThat(violations.isValid).isFalse()
		Assertions.assertThat(violations.size).isEqualTo(1)
		val violation = violations[0]
		Assertions.assertThat(violation.message())
			.isEqualTo("""The size of "x" must be less than 3. The given size is 3""")
		Assertions.assertThat(violation.messageKey()).isEqualTo("container.lessThan")
	}

	@Test
	fun constraintOnShortArray() {
		val validator = validator<DemoShortArray> {
			DemoShortArray::x { greaterThan(1).lessThan(3) }
		}

		var demo = DemoShortArray(shortArrayOf(1, 2))
		var violations = validator.validate(demo)
		Assertions.assertThat(violations.isValid).isTrue()

		demo = DemoShortArray(shortArrayOf(1, 2, 3))
		violations = validator.validate(demo)
		Assertions.assertThat(violations.isValid).isFalse()
		Assertions.assertThat(violations.size).isEqualTo(1)
		val violation = violations[0]
		Assertions.assertThat(violation.message())
			.isEqualTo("""The size of "x" must be less than 3. The given size is 3""")
		Assertions.assertThat(violation.messageKey()).isEqualTo("container.lessThan")
	}

	@Test
	fun constraintOnIntArray() {
		val validator = validator<DemoIntArray> {
			DemoIntArray::x { greaterThan(1).lessThan(3) }
		}

		var demo = DemoIntArray(intArrayOf(1, 2))
		var violations = validator.validate(demo)
		Assertions.assertThat(violations.isValid).isTrue()

		demo = DemoIntArray(intArrayOf(1, 2, 3))
		violations = validator.validate(demo)
		Assertions.assertThat(violations.isValid).isFalse()
		Assertions.assertThat(violations.size).isEqualTo(1)
		val violation = violations[0]
		Assertions.assertThat(violation.message())
			.isEqualTo("""The size of "x" must be less than 3. The given size is 3""")
		Assertions.assertThat(violation.messageKey()).isEqualTo("container.lessThan")
	}

	@Test
	fun constraintOnLongArray() {
		val validator = validator<DemoLongArray> {
			DemoLongArray::x { greaterThan(1).lessThan(3) }
		}

		var demo = DemoLongArray(longArrayOf(1, 2))
		var violations = validator.validate(demo)
		Assertions.assertThat(violations.isValid).isTrue()

		demo = DemoLongArray(longArrayOf(1, 2, 3))
		violations = validator.validate(demo)
		Assertions.assertThat(violations.isValid).isFalse()
		Assertions.assertThat(violations.size).isEqualTo(1)
		val violation = violations[0]
		Assertions.assertThat(violation.message())
			.isEqualTo("""The size of "x" must be less than 3. The given size is 3""")
		Assertions.assertThat(violation.messageKey()).isEqualTo("container.lessThan")
	}

	@Test
	fun constraintOnFloatArray() {
		val validator = validator<DemoFloatArray> {
			DemoFloatArray::x { greaterThan(1).lessThan(3) }
		}

		var demo = DemoFloatArray(floatArrayOf(1f, 2f))
		var violations = validator.validate(demo)
		Assertions.assertThat(violations.isValid).isTrue()

		demo = DemoFloatArray(floatArrayOf(1f, 2f, 3f))
		violations = validator.validate(demo)
		Assertions.assertThat(violations.isValid).isFalse()
		Assertions.assertThat(violations.size).isEqualTo(1)
		val violation = violations[0]
		Assertions.assertThat(violation.message())
			.isEqualTo("""The size of "x" must be less than 3. The given size is 3""")
		Assertions.assertThat(violation.messageKey()).isEqualTo("container.lessThan")
	}

	@Test
	fun constraintOnDoubleArray() {
		val validator = validator<DemoDoubleArray> {
			DemoDoubleArray::x { greaterThan(1).lessThan(3) }
		}

		var demo = DemoDoubleArray(doubleArrayOf(1.0, 2.0))
		var violations = validator.validate(demo)
		Assertions.assertThat(violations.isValid).isTrue()

		demo = DemoDoubleArray(doubleArrayOf(1.0, 2.0, 3.0))
		violations = validator.validate(demo)
		Assertions.assertThat(violations.isValid).isFalse()
		Assertions.assertThat(violations.size).isEqualTo(1)
		val violation = violations[0]
		Assertions.assertThat(violation.message())
			.isEqualTo("""The size of "x" must be less than 3. The given size is 3""")
		Assertions.assertThat(violation.messageKey()).isEqualTo("container.lessThan")
	}

	@Test
	fun constraintNested() {
		val validator = validator<DemoNested> {
			DemoNested::x nest {
				DemoString::x { greaterThan(1).lessThan(5) }
			}
		}

		var demo = DemoNested(DemoString("foo"))
		var violations = validator.validate(demo)
		Assertions.assertThat(violations.isValid).isTrue()

		demo = DemoNested(DemoString("foofoo"))
		violations = validator.validate(demo)
		Assertions.assertThat(violations.isValid).isFalse()
		Assertions.assertThat(violations.size).isEqualTo(1)
		val violation = violations[0]
		Assertions.assertThat(violation.message())
			.isEqualTo("""The size of "x.x" must be less than 5. The given size is 6""")
		Assertions.assertThat(violation.messageKey()).isEqualTo("container.lessThan")
	}

	@Test
	fun constraintNestedValidator() {
		val validator = validator<DemoNested> {
			DemoNested::x nest demoStringValidator
		}

		var demo = DemoNested(DemoString("foo"))
		var violations = validator.validate(demo)
		Assertions.assertThat(violations.isValid).isTrue()

		demo = DemoNested(DemoString("foofoo"))
		violations = validator.validate(demo)
		Assertions.assertThat(violations.isValid).isFalse()
		Assertions.assertThat(violations.size).isEqualTo(1)
		val violation = violations[0]
		Assertions.assertThat(violation.message())
			.isEqualTo("""The size of "x.x" must be less than 5. The given size is 6""")
		Assertions.assertThat(violation.messageKey()).isEqualTo("container.lessThan")
	}

	@Test
	fun constraintNestedIfPresent() {
		val validator = validator<DemoNestedIfPresent> {
			DemoNestedIfPresent::x nestIfPresent {
				DemoString::x { greaterThan(1).lessThan(5) }
			}
		}

		var demo = DemoNestedIfPresent(DemoString("foo"))
		var violations = validator.validate(demo)
		Assertions.assertThat(violations.isValid).isTrue()

		demo = DemoNestedIfPresent(null)
		violations = validator.validate(demo)
		Assertions.assertThat(violations.isValid).isTrue()

		demo = DemoNestedIfPresent(DemoString("foofoo"))
		violations = validator.validate(demo)
		Assertions.assertThat(violations.isValid).isFalse()
		Assertions.assertThat(violations.size).isEqualTo(1)
		val violation = violations[0]
		Assertions.assertThat(violation.message())
			.isEqualTo("""The size of "x.x" must be less than 5. The given size is 6""")
		Assertions.assertThat(violation.messageKey()).isEqualTo("container.lessThan")
	}

	@Test
	fun constraintNestedIfPresentValidator() {
		val validator = validator<DemoNestedIfPresent> {
			DemoNestedIfPresent::x nestIfPresent demoStringValidator
		}

		var demo = DemoNestedIfPresent(DemoString("foo"))
		var violations = validator.validate(demo)
		Assertions.assertThat(violations.isValid).isTrue()

		demo = DemoNestedIfPresent(null)
		violations = validator.validate(demo)
		Assertions.assertThat(violations.isValid).isTrue()

		demo = DemoNestedIfPresent(DemoString("foofoo"))
		violations = validator.validate(demo)
		Assertions.assertThat(violations.isValid).isFalse()
		Assertions.assertThat(violations.size).isEqualTo(1)
		val violation = violations[0]
		Assertions.assertThat(violation.message())
			.isEqualTo("""The size of "x.x" must be less than 5. The given size is 6""")
		Assertions.assertThat(violation.messageKey()).isEqualTo("container.lessThan")
	}

	@Test
	fun constraintForEachCollection() {
		val validator = validator<DemoForEachCollection> {
			DemoForEachCollection::x forEach {
				DemoString::x {
					greaterThan(1)
					lessThan(5)
				}
			}
		}

		var demo = DemoForEachCollection(listOf(DemoString("foo")))
		var violations = validator.validate(demo)
		Assertions.assertThat(violations.isValid).isTrue()

		demo = DemoForEachCollection(listOf(DemoString("foofoo")))
		violations = validator.validate(demo)
		Assertions.assertThat(violations.isValid).isFalse()
		Assertions.assertThat(violations.size).isEqualTo(1)
		val violation = violations[0]
		Assertions.assertThat(violation.message())
			.isEqualTo("""The size of "x[0].x" must be less than 5. The given size is 6""")
		Assertions.assertThat(violation.messageKey()).isEqualTo("container.lessThan")
	}

	@Test
	fun constraintForEachCollectionValidator() {
		val validator = validator<DemoForEachCollection> {
			DemoForEachCollection::x forEach demoStringValidator
		}

		var demo = DemoForEachCollection(listOf(DemoString("foo")))
		var violations = validator.validate(demo)
		Assertions.assertThat(violations.isValid).isTrue()

		demo = DemoForEachCollection(listOf(DemoString("foofoo")))
		violations = validator.validate(demo)
		Assertions.assertThat(violations.isValid).isFalse()
		Assertions.assertThat(violations.size).isEqualTo(1)
		val violation = violations[0]
		Assertions.assertThat(violation.message())
			.isEqualTo("""The size of "x[0].x" must be less than 5. The given size is 6""")
		Assertions.assertThat(violation.messageKey()).isEqualTo("container.lessThan")
	}

	@Test
	fun constraintForEachIfPresentCollection() {
		val validator = validator<DemoForEachIfPresentCollection> {
			DemoForEachIfPresentCollection::x forEachIfPresent {
				DemoString::x { greaterThan(1).lessThan(5) }
			}
		}

		var demo = DemoForEachIfPresentCollection(listOf(DemoString("foo")))
		var violations = validator.validate(demo)
		Assertions.assertThat(violations.isValid).isTrue()

		demo = DemoForEachIfPresentCollection(null)
		violations = validator.validate(demo)
		Assertions.assertThat(violations.isValid).isTrue()

		demo = DemoForEachIfPresentCollection(listOf(DemoString("foofoo")))
		violations = validator.validate(demo)
		Assertions.assertThat(violations.isValid).isFalse()
		Assertions.assertThat(violations.size).isEqualTo(1)
		val violation = violations[0]
		Assertions.assertThat(violation.message())
			.isEqualTo("""The size of "x[0].x" must be less than 5. The given size is 6""")
		Assertions.assertThat(violation.messageKey()).isEqualTo("container.lessThan")
	}

	@Test
	fun constraintForEachIfPresentCollectionValidator() {
		val validator = validator<DemoForEachIfPresentCollection> {
			DemoForEachIfPresentCollection::x forEachIfPresent demoStringValidator
		}

		var demo = DemoForEachIfPresentCollection(listOf(DemoString("foo")))
		var violations = validator.validate(demo)
		Assertions.assertThat(violations.isValid).isTrue()

		demo = DemoForEachIfPresentCollection(null)
		violations = validator.validate(demo)
		Assertions.assertThat(violations.isValid).isTrue()

		demo = DemoForEachIfPresentCollection(listOf(DemoString("foofoo")))
		violations = validator.validate(demo)
		Assertions.assertThat(violations.isValid).isFalse()
		Assertions.assertThat(violations.size).isEqualTo(1)
		val violation = violations[0]
		Assertions.assertThat(violation.message())
			.isEqualTo("""The size of "x[0].x" must be less than 5. The given size is 6""")
		Assertions.assertThat(violation.messageKey()).isEqualTo("container.lessThan")
	}

	@Test
	fun constraintForEachCollectionOfNullableElements() {
		val validator = validator<DemoForEachCollectionOfNullableElements> {
			DemoForEachCollectionOfNullableElements::x forEach {
				DemoString::x { greaterThan(1).lessThan(5) }
			}
		}

		var demo = DemoForEachCollectionOfNullableElements(listOf(DemoString("foo")))
		var violations = validator.validate(demo)
		Assertions.assertThat(violations.isValid).isTrue()

		demo = DemoForEachCollectionOfNullableElements(listOf(DemoString("foofoo"), null))
		violations = validator.validate(demo)
		Assertions.assertThat(violations.isValid).isFalse()
		Assertions.assertThat(violations.size).isEqualTo(2)
		Assertions.assertThat(violations[0].message())
			.isEqualTo("""The size of "x[0].x" must be less than 5. The given size is 6""")
		Assertions.assertThat(violations[0].messageKey()).isEqualTo("container.lessThan")
		Assertions.assertThat(violations[1].message()).isEqualTo(""""x[1]" must not be null""")
		Assertions.assertThat(violations[1].messageKey()).isEqualTo("object.notNull")
	}

	@Test
	fun constraintForEachCollectionOfNullableElementsValidator() {
		val validator = validator<DemoForEachCollectionOfNullableElements> {
			DemoForEachCollectionOfNullableElements::x forEach demoStringValidator
		}

		var demo = DemoForEachCollectionOfNullableElements(listOf(DemoString("foo")))
		var violations = validator.validate(demo)
		Assertions.assertThat(violations.isValid).isTrue()

		demo = DemoForEachCollectionOfNullableElements(listOf(DemoString("foofoo"), null))
		violations = validator.validate(demo)
		Assertions.assertThat(violations.isValid).isFalse()
		Assertions.assertThat(violations.size).isEqualTo(2)
		Assertions.assertThat(violations[0].message())
			.isEqualTo("""The size of "x[0].x" must be less than 5. The given size is 6""")
		Assertions.assertThat(violations[0].messageKey()).isEqualTo("container.lessThan")
		Assertions.assertThat(violations[1].message()).isEqualTo(""""x[1]" must not be null""")
		Assertions.assertThat(violations[1].messageKey()).isEqualTo("object.notNull")
	}

	@Test
	fun constraintForEachIfPresentCollectionOfNullableElements() {
		val validator = validator<DemoForEachIfPresentCollectionOfNullableElements> {
			DemoForEachIfPresentCollectionOfNullableElements::x forEachIfPresent {
				DemoString::x { greaterThan(1).lessThan(5) }
			}
		}

		var demo = DemoForEachIfPresentCollectionOfNullableElements(listOf(DemoString("foo")))
		var violations = validator.validate(demo)
		Assertions.assertThat(violations.isValid).isTrue()

		demo = DemoForEachIfPresentCollectionOfNullableElements(null)
		violations = validator.validate(demo)
		Assertions.assertThat(violations.isValid).isTrue()

		demo = DemoForEachIfPresentCollectionOfNullableElements(listOf(DemoString("foo"), null))
		violations = validator.validate(demo)
		Assertions.assertThat(violations.isValid).isFalse()
		Assertions.assertThat(violations.size).isEqualTo(1)
		val violation = violations[0]
		Assertions.assertThat(violation.message()).isEqualTo(""""x[1]" must not be null""")
		Assertions.assertThat(violation.messageKey()).isEqualTo("object.notNull")
	}

	@Test
	fun constraintForEachIfPresentCollectionOfNullableElementsValidator() {
		val validator = validator<DemoForEachIfPresentCollectionOfNullableElements> {
			DemoForEachIfPresentCollectionOfNullableElements::x forEachIfPresent demoStringValidator
		}

		var demo = DemoForEachIfPresentCollectionOfNullableElements(listOf(DemoString("foo")))
		var violations = validator.validate(demo)
		Assertions.assertThat(violations.isValid).isTrue()

		demo = DemoForEachIfPresentCollectionOfNullableElements(null)
		violations = validator.validate(demo)
		Assertions.assertThat(violations.isValid).isTrue()

		demo = DemoForEachIfPresentCollectionOfNullableElements(listOf(DemoString("foo"), null))
		violations = validator.validate(demo)
		Assertions.assertThat(violations.isValid).isFalse()
		Assertions.assertThat(violations.size).isEqualTo(1)
		val violation = violations[0]
		Assertions.assertThat(violation.message()).isEqualTo(""""x[1]" must not be null""")
		Assertions.assertThat(violation.messageKey()).isEqualTo("object.notNull")
	}

	@Test
	fun forEachOfJavaBuilderAcceptsCollectionOfNullableElements() {
		val validator = ValidatorBuilder.of<DemoForEachCollectionOfNullableElements>()
			.forEach(DemoForEachCollectionOfNullableElements::x, "x", demoStringValidator)
			.build()

		var demo = DemoForEachCollectionOfNullableElements(listOf(DemoString("foo")))
		var violations = validator.validate(demo)
		Assertions.assertThat(violations.isValid).isTrue()

		demo = DemoForEachCollectionOfNullableElements(listOf(DemoString("foo"), null))
		violations = validator.validate(demo)
		Assertions.assertThat(violations.isValid).isFalse()
		Assertions.assertThat(violations.size).isEqualTo(1)
		val violation = violations[0]
		Assertions.assertThat(violation.message()).isEqualTo(""""x[1]" must not be null""")
		Assertions.assertThat(violation.messageKey()).isEqualTo("object.notNull")
	}

	@Test
	fun forEachOfJavaBuilderWithConverterAcceptsCollectionOfNullableElements() {
		val validator = ValidatorBuilder.of<DemoForEachCollectionOfNullableElements>()
			.forEach(DemoForEachCollectionOfNullableElements::x, "x") { b ->
				b.constraint(DemoString::x, "x") { c -> c.lessThan(5) }
			}
			.build()

		var demo = DemoForEachCollectionOfNullableElements(listOf(DemoString("foo")))
		var violations = validator.validate(demo)
		Assertions.assertThat(violations.isValid).isTrue()

		demo = DemoForEachCollectionOfNullableElements(listOf(DemoString("foofoo"), null))
		violations = validator.validate(demo)
		Assertions.assertThat(violations.isValid).isFalse()
		Assertions.assertThat(violations.size).isEqualTo(2)
		Assertions.assertThat(violations[0].message())
			.isEqualTo("""The size of "x[0].x" must be less than 5. The given size is 6""")
		Assertions.assertThat(violations[0].messageKey()).isEqualTo("container.lessThan")
		Assertions.assertThat(violations[1].message()).isEqualTo(""""x[1]" must not be null""")
		Assertions.assertThat(violations[1].messageKey()).isEqualTo("object.notNull")
	}

	@Test
	fun forEachIfPresentOfJavaBuilderAcceptsNullableCollectionOfNullableElements() {
		val validator = ValidatorBuilder.of<DemoForEachIfPresentCollectionOfNullableElements>()
			.forEachIfPresent(
				DemoForEachIfPresentCollectionOfNullableElements::x,
				"x",
				demoStringValidator
			)
			.build()

		var demo = DemoForEachIfPresentCollectionOfNullableElements(listOf(DemoString("foo")))
		var violations = validator.validate(demo)
		Assertions.assertThat(violations.isValid).isTrue()

		demo = DemoForEachIfPresentCollectionOfNullableElements(null)
		violations = validator.validate(demo)
		Assertions.assertThat(violations.isValid).isTrue()

		demo = DemoForEachIfPresentCollectionOfNullableElements(listOf(DemoString("foo"), null))
		violations = validator.validate(demo)
		Assertions.assertThat(violations.isValid).isFalse()
		Assertions.assertThat(violations.size).isEqualTo(1)
		val violation = violations[0]
		Assertions.assertThat(violation.message()).isEqualTo(""""x[1]" must not be null""")
		Assertions.assertThat(violation.messageKey()).isEqualTo("object.notNull")
	}

	@Test
	fun forEachOfJavaBuilderAcceptsNullableValuesAndElements() {
		val mapValidator = ValidatorBuilder.of<DemoForEachIfPresentMap>()
			.forEach(DemoForEachIfPresentMap::x, "x", demoStringValidator)
			.build()
		var violations = mapValidator.validate(DemoForEachIfPresentMap(mapOf("a" to DemoString("foo"), "b" to null)))
		Assertions.assertThat(violations.isValid).isFalse()
		Assertions.assertThat(violations.size).isEqualTo(1)
		Assertions.assertThat(violations[0].messageKey()).isEqualTo("object.notNull")

		val arrayValidator = ValidatorBuilder.of<DemoForEachIfPresentArray>()
			.forEachIfPresent(DemoForEachIfPresentArray::x, "x") { b ->
				b.constraint(DemoString::x, "x") { c -> c.lessThan(5) }
			}
			.build()
		Assertions.assertThat(arrayValidator.validate(DemoForEachIfPresentArray(null)).isValid).isTrue()
		violations = arrayValidator.validate(DemoForEachIfPresentArray(arrayOf(DemoString("foo"), null)))
		Assertions.assertThat(violations.size).isEqualTo(1)
		Assertions.assertThat(violations[0].messageKey()).isEqualTo("object.notNull")
	}

	@Test
	fun constraintForEachMap() {
		val validator = validator<DemoForEachMap> {
			DemoForEachMap::x forEach {
				DemoString::x { greaterThan(1).lessThan(5) }
			}
		}

		var demo = DemoForEachMap(mapOf("a" to DemoString("foo")))
		var violations = validator.validate(demo)
		Assertions.assertThat(violations.isValid).isTrue()

		demo = DemoForEachMap(mapOf("a" to DemoString("foofoo")))
		violations = validator.validate(demo)
		Assertions.assertThat(violations.isValid).isFalse()
		Assertions.assertThat(violations.size).isEqualTo(1)
		val violation = violations[0]
		Assertions.assertThat(violation.message())
			.isEqualTo("""The size of "x[0].x" must be less than 5. The given size is 6""")
		Assertions.assertThat(violation.messageKey()).isEqualTo("container.lessThan")
	}

	@Test
	fun constraintForEachIfPresentMap() {
		val validator = validator<DemoForEachIfPresentMap> {
			DemoForEachIfPresentMap::x forEachIfPresent {
				DemoString::x { greaterThan(1).lessThan(5) }
			}
		}

		var demo = DemoForEachIfPresentMap(mapOf("a" to DemoString("foo")))
		var violations = validator.validate(demo)
		Assertions.assertThat(violations.isValid).isTrue()

		demo = DemoForEachIfPresentMap(null)
		violations = validator.validate(demo)
		Assertions.assertThat(violations.isValid).isTrue()

		demo = DemoForEachIfPresentMap(mapOf("a" to DemoString("foofoo")))
		violations = validator.validate(demo)
		Assertions.assertThat(violations.isValid).isFalse()
		Assertions.assertThat(violations.size).isEqualTo(1)
		val violation = violations[0]
		Assertions.assertThat(violation.message())
			.isEqualTo("""The size of "x[0].x" must be less than 5. The given size is 6""")
		Assertions.assertThat(violation.messageKey()).isEqualTo("container.lessThan")

		demo = DemoForEachIfPresentMap(mapOf("a" to DemoString("foo"), "b" to null))
		violations = validator.validate(demo)
		Assertions.assertThat(violations.isValid).isFalse()
		Assertions.assertThat(violations.size).isEqualTo(1)
		val nullViolation = violations[0]
		Assertions.assertThat(nullViolation.message()).isEqualTo(""""x[1]" must not be null""")
		Assertions.assertThat(nullViolation.messageKey()).isEqualTo("object.notNull")
	}

	@Test
	fun constraintForEachMapValidator() {
		val validator = validator<DemoForEachMap> {
			DemoForEachMap::x forEach demoStringValidator
		}

		var demo = DemoForEachMap(mapOf("a" to DemoString("foo")))
		var violations = validator.validate(demo)
		Assertions.assertThat(violations.isValid).isTrue()

		demo = DemoForEachMap(mapOf("a" to DemoString("foofoo")))
		violations = validator.validate(demo)
		Assertions.assertThat(violations.isValid).isFalse()
		Assertions.assertThat(violations.size).isEqualTo(1)
		val violation = violations[0]
		Assertions.assertThat(violation.message())
			.isEqualTo("""The size of "x[0].x" must be less than 5. The given size is 6""")
		Assertions.assertThat(violation.messageKey()).isEqualTo("container.lessThan")
	}

	@Test
	fun constraintForEachIfPresentMapValidator() {
		val validator = validator<DemoForEachIfPresentMap> {
			DemoForEachIfPresentMap::x forEachIfPresent demoStringValidator
		}

		var demo = DemoForEachIfPresentMap(mapOf("a" to DemoString("foo")))
		var violations = validator.validate(demo)
		Assertions.assertThat(violations.isValid).isTrue()

		demo = DemoForEachIfPresentMap(null)
		violations = validator.validate(demo)
		Assertions.assertThat(violations.isValid).isTrue()

		demo = DemoForEachIfPresentMap(mapOf("a" to DemoString("foofoo")))
		violations = validator.validate(demo)
		Assertions.assertThat(violations.isValid).isFalse()
		Assertions.assertThat(violations.size).isEqualTo(1)
		val violation = violations[0]
		Assertions.assertThat(violation.message())
			.isEqualTo("""The size of "x[0].x" must be less than 5. The given size is 6""")
		Assertions.assertThat(violation.messageKey()).isEqualTo("container.lessThan")
	}

	@Test
	fun constraintForEachArray() {
		val validator = validator<DemoForEachArray> {
			DemoForEachArray::x forEach {
				DemoString::x { greaterThan(1).lessThan(5) }
			}
		}

		var demo = DemoForEachArray(arrayOf(DemoString("foo")))
		var violations = validator.validate(demo)
		Assertions.assertThat(violations.isValid).isTrue()

		demo = DemoForEachArray(arrayOf(DemoString("foofoo")))
		violations = validator.validate(demo)
		Assertions.assertThat(violations.isValid).isFalse()
		Assertions.assertThat(violations.size).isEqualTo(1)
		val violation = violations[0]
		Assertions.assertThat(violation.message())
			.isEqualTo("""The size of "x[0].x" must be less than 5. The given size is 6""")
		Assertions.assertThat(violation.messageKey()).isEqualTo("container.lessThan")
	}

	@Test
	fun constraintForEachIfPresentArray() {
		val validator = validator<DemoForEachIfPresentArray> {
			DemoForEachIfPresentArray::x forEachIfPresent {
				DemoString::x { greaterThan(1).lessThan(5) }
			}
		}

		var demo = DemoForEachIfPresentArray(arrayOf(DemoString("foo")))
		var violations = validator.validate(demo)
		Assertions.assertThat(violations.isValid).isTrue()

		demo = DemoForEachIfPresentArray(null)
		violations = validator.validate(demo)
		Assertions.assertThat(violations.isValid).isTrue()

		demo = DemoForEachIfPresentArray(arrayOf(DemoString("foofoo")))
		violations = validator.validate(demo)
		Assertions.assertThat(violations.isValid).isFalse()
		Assertions.assertThat(violations.size).isEqualTo(1)
		val violation = violations[0]
		Assertions.assertThat(violation.message())
			.isEqualTo("""The size of "x[0].x" must be less than 5. The given size is 6""")
		Assertions.assertThat(violation.messageKey()).isEqualTo("container.lessThan")

		demo = DemoForEachIfPresentArray(arrayOf(DemoString("foo"), null))
		violations = validator.validate(demo)
		Assertions.assertThat(violations.isValid).isFalse()
		Assertions.assertThat(violations.size).isEqualTo(1)
		val nullViolation = violations[0]
		Assertions.assertThat(nullViolation.message()).isEqualTo(""""x[1]" must not be null""")
		Assertions.assertThat(nullViolation.messageKey()).isEqualTo("object.notNull")
	}

	@Test
	fun constraintForEachArrayValidator() {
		val validator = validator<DemoForEachArray> {
			DemoForEachArray::x forEach demoStringValidator
		}

		var demo = DemoForEachArray(arrayOf(DemoString("foo")))
		var violations = validator.validate(demo)
		Assertions.assertThat(violations.isValid).isTrue()

		demo = DemoForEachArray(arrayOf(DemoString("foofoo")))
		violations = validator.validate(demo)
		Assertions.assertThat(violations.isValid).isFalse()
		Assertions.assertThat(violations.size).isEqualTo(1)
		val violation = violations[0]
		Assertions.assertThat(violation.message())
			.isEqualTo("""The size of "x[0].x" must be less than 5. The given size is 6""")
		Assertions.assertThat(violation.messageKey()).isEqualTo("container.lessThan")
	}

	@Test
	fun constraintForEachIfPresentArrayValidator() {
		val validator = validator<DemoForEachIfPresentArray> {
			DemoForEachIfPresentArray::x forEachIfPresent demoStringValidator
		}

		var demo = DemoForEachIfPresentArray(arrayOf(DemoString("foo")))
		var violations = validator.validate(demo)
		Assertions.assertThat(violations.isValid).isTrue()

		demo = DemoForEachIfPresentArray(null)
		violations = validator.validate(demo)
		Assertions.assertThat(violations.isValid).isTrue()

		demo = DemoForEachIfPresentArray(arrayOf(DemoString("foofoo")))
		violations = validator.validate(demo)
		Assertions.assertThat(violations.isValid).isFalse()
		Assertions.assertThat(violations.size).isEqualTo(1)
		val violation = violations[0]
		Assertions.assertThat(violation.message())
			.isEqualTo("""The size of "x[0].x" must be less than 5. The given size is 6""")
		Assertions.assertThat(violation.messageKey()).isEqualTo("container.lessThan")
	}

	@Test
	fun constraintOnCondition() {
		val groupA = ConstraintGroup.of("A")
		val groupB = ConstraintGroup.of("B")

		val validator = validator<DemoString> {
			onCondition(groupA.toCondition()) {
				DemoString::x { greaterThan(1) }
			}
			onCondition(groupB.toCondition()) {
				DemoString::x { lessThan(3) }
			}
		}

		// valid for A and B
		var demo = DemoString("aa")
		var violations = validator.validate(demo, groupA)
		Assertions.assertThat(violations.isValid).isTrue()

		violations = validator.validate(demo, groupB)
		Assertions.assertThat(violations.isValid).isTrue()

		// valid for only A
		demo = DemoString("aaa")
		violations = validator.validate(demo, groupA)
		Assertions.assertThat(violations.isValid).isTrue()

		violations = validator.validate(demo, groupB)
		Assertions.assertThat(violations.isValid).isFalse()
		var violation = violations[0]
		Assertions.assertThat(violation.message())
			.isEqualTo("""The size of "x" must be less than 3. The given size is 3""")
		Assertions.assertThat(violation.messageKey()).isEqualTo("container.lessThan")

		// valid for only B
		demo = DemoString("a")
		violations = validator.validate(demo, groupA)
		Assertions.assertThat(violations.isValid).isFalse()
		violation = violations[0]
		Assertions.assertThat(violation.message())
			.isEqualTo("""The size of "x" must be greater than 1. The given size is 1""")
		Assertions.assertThat(violation.messageKey()).isEqualTo("container.greaterThan")

		violations = validator.validate(demo, groupB)
		Assertions.assertThat(violations.isValid).isTrue()
	}

	@Test
	fun constraintOnGroup() {
		val validator = validator<DemoString> {
			onGroup(Group.UPDATE) {
				DemoString::x { greaterThan(1) }
			}
			onGroup(Group.DELETE) {
				DemoString::x { lessThan(3) }
			}
		}

		// valid for UPDATE and DELETe
		var demo = DemoString("aa")
		var violations = validator.validate(demo, Group.UPDATE)
		Assertions.assertThat(violations.isValid).isTrue()

		violations = validator.validate(demo, Group.DELETE)
		Assertions.assertThat(violations.isValid).isTrue()

		// valid for only UPDATE
		demo = DemoString("aaa")
		violations = validator.validate(demo, Group.UPDATE)
		Assertions.assertThat(violations.isValid).isTrue()

		violations = validator.validate(demo, Group.DELETE)
		Assertions.assertThat(violations.isValid).isFalse()
		var violation = violations[0]
		Assertions.assertThat(violation.message())
			.isEqualTo("""The size of "x" must be less than 3. The given size is 3""")
		Assertions.assertThat(violation.messageKey()).isEqualTo("container.lessThan")

		// valid for only DELETE
		demo = DemoString("a")
		violations = validator.validate(demo, Group.UPDATE)
		Assertions.assertThat(violations.isValid).isFalse()
		violation = violations[0]
		Assertions.assertThat(violation.message())
			.isEqualTo("""The size of "x" must be greater than 1. The given size is 1""")
		Assertions.assertThat(violation.messageKey()).isEqualTo("container.greaterThan")

		violations = validator.validate(demo, Group.DELETE)
		Assertions.assertThat(violations.isValid).isTrue()
	}

	@Test
	fun constraintOnObject() {
		val validator = validator<DemoNestedIfPresent> {
			DemoNestedIfPresent::x onObject { notNull() }
		}

		var demo = DemoNestedIfPresent(DemoString("foo"))
		var violations = validator.validate(demo)
		Assertions.assertThat(violations.isValid).isTrue()

		demo = DemoNestedIfPresent(null)
		violations = validator.validate(demo)
		Assertions.assertThat(violations.isValid).isFalse()
		Assertions.assertThat(violations.size).isEqualTo(1)
		val violation = violations[0]
		Assertions.assertThat(violation.message()).isEqualTo(""""x" must not be null""")
		Assertions.assertThat(violation.messageKey()).isEqualTo("object.notNull")
	}

	@Test
	fun unwrap() {
		val validator = validator<DemoUnwrap> {
			unwrap().constraintOnTarget({ it.x > it.y }, "x", "x.isGreaterThanFrom", """"x" must be greater than "y"""")
		}

		var demo = DemoUnwrap(x = 2, y = 1)
		var violations = validator.validate(demo)
		Assertions.assertThat(violations.isValid).isTrue()

		demo = DemoUnwrap(x = 1, y = 1)
		violations = validator.validate(demo)
		Assertions.assertThat(violations.isValid).isFalse()
		Assertions.assertThat(violations.size).isEqualTo(1)
		val violation = violations[0]
		Assertions.assertThat(violation.name()).isEqualTo("x")
		Assertions.assertThat(violation.message()).isEqualTo(""""x" must be greater than "y"""")
		Assertions.assertThat(violation.messageKey()).isEqualTo("x.isGreaterThanFrom")
	}
}
