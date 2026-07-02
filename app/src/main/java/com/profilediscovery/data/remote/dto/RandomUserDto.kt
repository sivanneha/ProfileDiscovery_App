package com.profilediscovery.data.remote.dto

import com.squareup.moshi.Json

/**
 * Response shape for https://randomuser.me/api/ - a free, no-auth-required
 * public API that's a natural fit for a "Profile Discovery" feed: it
 * returns realistic name/contact/photo/location data for fake people.
 */
data class RandomUserResponse(
    @Json(name = "results") val results: List<RandomUserDto>
)

data class RandomUserDto(
    @Json(name = "name") val name: NameDto,
    @Json(name = "email") val email: String,
    @Json(name = "phone") val phone: String,
    @Json(name = "dob") val dob: DobDto,
    @Json(name = "location") val location: LocationDto,
    @Json(name = "picture") val picture: PictureDto,
    @Json(name = "login") val login: LoginDto
)

data class NameDto(
    @Json(name = "first") val first: String,
    @Json(name = "last") val last: String
)

data class DobDto(
    @Json(name = "age") val age: Int
)

data class LocationDto(
    @Json(name = "city") val city: String,
    @Json(name = "country") val country: String
)

data class PictureDto(
    @Json(name = "large") val large: String
)

data class LoginDto(
    @Json(name = "uuid") val uuid: String
)
