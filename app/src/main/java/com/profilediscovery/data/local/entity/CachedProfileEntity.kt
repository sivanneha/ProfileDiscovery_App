package com.profilediscovery.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Optional cache of the last successfully fetched discovery feed, so the
 * Browse screen has something to show immediately while a fresh network
 * request is in flight (and can still show something if that request fails).
 */
@Entity(tableName = "cached_discovery_profiles")
data class CachedProfileEntity(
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
    val fetchedAtMillis: Long = System.currentTimeMillis()
)
