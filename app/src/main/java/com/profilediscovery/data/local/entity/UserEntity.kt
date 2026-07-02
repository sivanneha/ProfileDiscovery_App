package com.profilediscovery.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Stores registered user credentials locally. The password is always
 * persisted as a SHA-256 hash (see PasswordHasher), never in plain text.
 */
@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey(autoGenerate = true)
    val userId: Long = 0,
    val email: String,
    val hashedPassword: String,
    val securityAnswer: String // used by the "Forgot Password" flow
)
