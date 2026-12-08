/*
 * SPDX-FileCopyrightText: 2018-2026 Toshiaki Maki <makingx@gmail.com>
 * SPDX-License-Identifier: Apache-2.0
 */
package am.ik.yavi.input

import am.ik.yavi.validator.Yavi
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

class ObjectInputValidatorKotlinTest {

    data class Form(val name: String, val nickname: String?)

    @Test
    fun fromMapAcceptsNullValues() {
        val validator = Yavi.schema()
            ._string("name") { it.notBlank() }
            ._string("nickname") { it.lessThanOrEqual(10) }.nullable()
            .fromMap(::Form)

        assertThat(validator.validate(mapOf("name" to "a", "nickname" to null)).isValid).isTrue()
        assertThat(validator.validate(mapOf("name" to null, "nickname" to "b")).errors().map { it.messageKey() })
            .containsExactly("charSequence.notBlank")
    }
}
