package com.example

import com.example.core.TextNormalizer
import com.example.data.local.TopicIconKeys
import com.example.ui.logic.AuthValidator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.text.Normalizer

class AuthValidatorAndNormalizerTest {

    @Test
    fun `validateLogin distinguishes empty username and empty password`() {
        assertEquals("Vui lòng nhập tên đăng nhập.", AuthValidator.validateLogin("   ", "123"))
        assertEquals("Vui lòng nhập mật khẩu.", AuthValidator.validateLogin("admin", ""))
        assertNull(AuthValidator.validateLogin("admin", "admin123"))
    }

    @Test
    fun `validateRegistration enforces username rules password length and confirmation`() {
        val invalid = AuthValidator.validateRegistration("ab", "short", "mismatch")
        assertFalse(invalid.isValid)
        assertNotNull(invalid.usernameError)
        assertNotNull(invalid.passwordError)
        assertNotNull(invalid.confirmError)

        val valid = AuthValidator.validateRegistration("  Player_01 ", "12345678", "12345678")
        assertTrue(valid.isValid)
        assertEquals("Player_01", valid.normalizedUsername)
    }

    @Test
    fun `normalizeKey matches Vietnamese diacritics across NFD and case differences`() {
        val upperNfc = "Địa lý"
        val lowerNfd = Normalizer.normalize("  địa lý ", Normalizer.Form.NFD)

        assertEquals(TextNormalizer.normalizeKey(upperNfc), TextNormalizer.normalizeKey(lowerNfd))
        assertEquals(TopicIconKeys.GEOGRAPHY, TopicIconKeys.inferFromName(lowerNfd))
    }
}
