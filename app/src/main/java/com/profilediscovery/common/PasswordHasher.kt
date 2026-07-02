package com.profilediscovery.common

import java.security.MessageDigest

/**
 * Lightweight password hashing so credentials are never stored in plain
 * text in Room. For a production backend this would be replaced by
 * server-side hashing (bcrypt/argon2) - this is the local-only equivalent
 * appropriate for a self-contained demo auth module.
 */
object PasswordHasher {
    fun hash(password: String): String {
        val bytes = MessageDigest.getInstance("SHA-256").digest(password.toByteArray())
        return bytes.joinToString("") { "%02x".format(it) }
    }

    fun matches(rawPassword: String, hashedPassword: String): Boolean =
        hash(rawPassword) == hashedPassword
}
