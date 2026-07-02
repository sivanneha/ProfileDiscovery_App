package com.profilediscovery.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * The signed-in user's own profile (Create/Edit/View Profile feature).
 * One row per userId (foreign key to UserEntity, enforced at the
 * repository level rather than via @ForeignKey to keep writes simple
 * for this assignment-scale app).
 */
@Entity(tableName = "own_profile")
data class ProfileEntity(
    @PrimaryKey
    val userId: Long,
    val fullName: String,
    val age: Int,
    val email: String,
    val phoneNumber: String,
    val occupation: String,
    val location: String,
    val aboutMe: String,
    val profileImageUri: String? = null
)
