package com.example.data.security

import java.security.MessageDigest
import java.security.SecureRandom
import javax.crypto.Mac
import javax.crypto.spec.SecretKeySpec

object PasswordHasher {
    private const val SCHEME = "pbkdf2_sha256"
    private const val DEFAULT_ITERATIONS = 65_536
    private const val SALT_BYTES = 16
    private const val HASH_BYTES = 32
    private val secureRandom = SecureRandom()

    fun hash(rawPassword: String, iterations: Int = DEFAULT_ITERATIONS): String {
        val salt = ByteArray(SALT_BYTES)
        secureRandom.nextBytes(salt)
        val derived = pbkdf2HmacSha256(rawPassword.toByteArray(Charsets.UTF_8), salt, iterations)
        return "$SCHEME$$iterations$${salt.toHex()}$${derived.toHex()}"
    }

    fun verify(rawPassword: String, storedHash: String): Boolean {
        if (storedHash.startsWith("$SCHEME$")) {
            val parts = storedHash.split('$')
            if (parts.size != 4) return false
            val iterations = parts[1].toIntOrNull()?.takeIf { it > 0 } ?: return false
            val salt = parts[2].hexToBytesOrNull() ?: return false
            val expected = parts[3].hexToBytesOrNull() ?: return false
            val actual = pbkdf2HmacSha256(rawPassword.toByteArray(Charsets.UTF_8), salt, iterations)
            return MessageDigest.isEqual(actual, expected)
        }
        // Legacy unsalted SHA-256 hex format kept for transparent upgrade on login.
        val expectedLegacy = storedHash.hexToBytesOrNull()?.takeIf { it.size == HASH_BYTES } ?: return false
        val actualLegacy = MessageDigest.getInstance("SHA-256").digest(rawPassword.toByteArray(Charsets.UTF_8))
        return MessageDigest.isEqual(actualLegacy, expectedLegacy)
    }

    fun needsRehash(storedHash: String): Boolean = !storedHash.startsWith("$SCHEME$")

    // Implemented directly with HmacSHA256 because SecretKeyFactory PBKDF2WithHmacSHA256 requires API 26+, while minSdk is 24.
    private fun pbkdf2HmacSha256(password: ByteArray, salt: ByteArray, iterations: Int): ByteArray {
        val mac = Mac.getInstance("HmacSHA256").apply {
            init(SecretKeySpec(password, "HmacSHA256"))
        }
        val blockInput = ByteArray(salt.size + 4)
        System.arraycopy(salt, 0, blockInput, 0, salt.size)
        blockInput[salt.size] = 0
        blockInput[salt.size + 1] = 0
        blockInput[salt.size + 2] = 0
        blockInput[salt.size + 3] = 1

        var u = mac.doFinal(blockInput)
        val result = u.copyOf()
        for (i in 1 until iterations) {
            u = mac.doFinal(u)
            for (j in result.indices) {
                result[j] = (result[j].toInt() xor u[j].toInt()).toByte()
            }
        }
        return result
    }

    private fun ByteArray.toHex(): String = joinToString("") { "%02x".format(it) }

    private fun String.hexToBytesOrNull(): ByteArray? {
        if (length % 2 != 0) return null
        val out = ByteArray(length / 2)
        for (i in out.indices) {
            val high = Character.digit(this[i * 2], 16)
            val low = Character.digit(this[i * 2 + 1], 16)
            if (high < 0 || low < 0) return null
            out[i] = ((high shl 4) or low).toByte()
        }
        return out
    }
}
