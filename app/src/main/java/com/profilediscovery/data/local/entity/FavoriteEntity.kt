package com.profilediscovery.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * A saved/favorited profile from the Discovery feed. We persist the full
 * profile snapshot (not just an id) so favorites still render correctly
 * offline, even if the remote API result that produced them is gone.
 */
@Entity(tableName = "favorites")
data class FavoriteEntity(
    @PrimaryKey
    val profileId: String,
    val fullName: String,
    val age: Int,
    val email: String,
    val phoneNumber: String,
    val occupation: String,
    val location: String,
    val aboutMe: String,
    val imageUrl: String,
    val savedAtMillis: Long = System.currentTimeMillis()
)
