package com.profilediscovery.model

/**
 * Domain-level representation of a profile, used uniformly by the UI layer
 * regardless of whether it originated from the remote API (discovery feed)
 * or was created locally by the signed-in user (My Profile).
 */
data class UserProfile(
    val id: String,
    val fullName: String,
    val age: Int,
    val email: String,
    val phoneNumber: String,
    val occupation: String,
    val location: String,
    val aboutMe: String,
    val imageUrl: String,
    val isFavorite: Boolean = false,
    val isOwnProfile: Boolean = false
)
