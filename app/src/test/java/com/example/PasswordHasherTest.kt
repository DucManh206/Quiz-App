package com.example

import com.example.data.security.PasswordHasher
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.security.MessageDigest

class PasswordHasherTest {

    @Test
    fun `hash produces unique salted pbkdf2 digest and verifies correctly`() {
        val hash1 = PasswordHasher.hash("secret123", iterations = 1_000)
        val hash2 = PasswordHasher.hash("secret123", iterations = 1_000)

        assertTrue(hash1.startsWith("pbkdf2_sha256$1000$"))
        assertNotEquals(hash1, hash2)
        assertTrue(PasswordHasher.verify("secret123", hash1))
        assertFalse(PasswordHasher.verify("wrong_pass", hash1))
        assertFalse(PasswordHasher.needsRehash(hash1))
    }

    @Test
    fun `verify supports legacy unsalted sha256 and marks for rehash`() {
        val legacyHash = MessageDigest.getInstance("SHA-256")
            .digest("admin123".toByteArray(Charsets.UTF_8))
            .joinToString("") { "%02x".format(it) }

        assertTrue(PasswordHasher.verify("admin123", legacyHash))
        assertFalse(PasswordHasher.verify("other", legacyHash))
        assertTrue(PasswordHasher.needsRehash(legacyHash))
    }
}
