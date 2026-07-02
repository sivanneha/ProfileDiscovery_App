package com.profilediscovery.data.remote.dto

import com.profilediscovery.data.local.entity.CachedProfileEntity
import com.profilediscovery.data.local.entity.FavoriteEntity
import com.profilediscovery.model.UserProfile

// randomuser.me has no "occupation" field, so we deterministically assign
// one per profile from a fixed list - documented as an assumption in the
// README rather than hidden.
private val OCCUPATIONS = listOf(
    "Software Engineer", "Graphic Designer", "Product Manager", "Photographer",
    "Teacher", "Marketing Specialist", "Architect", "Chef", "Nurse",
    "Data Analyst", "Entrepreneur", "Musician", "Civil Engineer", "Writer"
)

fun RandomUserDto.toDomain(): UserProfile {
    val id = login.uuid
    val occupation = OCCUPATIONS[id.hashCode().mod(OCCUPATIONS.size)]
    return UserProfile(
        id = id,
        fullName = "${name.first} ${name.last}",
        age = dob.age,
        email = email,
        phoneNumber = phone,
        occupation = occupation,
        location = "${location.city}, ${location.country}",
        aboutMe = "Hi, I'm ${name.first}! I work as a $occupation based in ${location.city}.",
        imageUrl = picture.large
    )
}

fun CachedProfileEntity.toDomain(isFavorite: Boolean = false): UserProfile = UserProfile(
    id = profileId,
    fullName = fullName,
    age = age,
    email = email,
    phoneNumber = phoneNumber,
    occupation = occupation,
    location = location,
    aboutMe = aboutMe,
    imageUrl = imageUrl,
    isFavorite = isFavorite
)

fun UserProfile.toCachedEntity(): CachedProfileEntity = CachedProfileEntity(
    profileId = id,
    fullName = fullName,
    age = age,
    email = email,
    phoneNumber = phoneNumber,
    occupation = occupation,
    location = location,
    aboutMe = aboutMe,
    imageUrl = imageUrl
)

fun UserProfile.toFavoriteEntity(): FavoriteEntity = FavoriteEntity(
    profileId = id,
    fullName = fullName,
    age = age,
    email = email,
    phoneNumber = phoneNumber,
    occupation = occupation,
    location = location,
    aboutMe = aboutMe,
    imageUrl = imageUrl
)

fun FavoriteEntity.toDomain(): UserProfile = UserProfile(
    id = profileId,
    fullName = fullName,
    age = age,
    email = email,
    phoneNumber = phoneNumber,
    occupation = occupation,
    location = location,
    aboutMe = aboutMe,
    imageUrl = imageUrl,
    isFavorite = true
)
