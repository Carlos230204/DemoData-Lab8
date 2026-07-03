package com.illareklab.demodata.security

import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

object PasswordHasher {

    private const val ALGORITHM = "PBKDF2WithHmacSHA256"
    private const val ITERATIONS = 120_000
    private const val HASH_LENGTH_BITS = 256

    fun hash(password: String, salt: ByteArray): String {
        val spec = PBEKeySpec(
            password.toCharArray(),
            salt,
            ITERATIONS,
            HASH_LENGTH_BITS
        )

        return try {
            val factory = SecretKeyFactory.getInstance(ALGORITHM)
            val bytes = factory.generateSecret(spec).encoded

            bytes.joinToString(separator = "") { byte ->
                "%02x".format(byte.toInt() and 0xff)
            }
        } finally {
            spec.clearPassword()
        }
    }

    fun constantTimeEquals(a: String, b: String): Boolean {
        if (a.length != b.length) return false

        var diff = 0

        for (i in a.indices) {
            diff = diff or (a[i].code xor b[i].code)
        }

        return diff == 0
    }
}