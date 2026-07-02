package com.profilediscovery.data.repository

import com.profilediscovery.common.ErrorMapper
import com.profilediscovery.common.Resource
import com.profilediscovery.data.local.dao.CachedProfileDao
import com.profilediscovery.data.local.dao.FavoriteDao
import com.profilediscovery.data.local.entity.CachedProfileEntity
import com.profilediscovery.data.local.entity.FavoriteEntity
import com.profilediscovery.data.remote.api.RandomUserApiService
import com.profilediscovery.data.remote.dto.toCachedEntity
import com.profilediscovery.data.remote.dto.toDomain
import com.profilediscovery.data.remote.dto.toFavoriteEntity
import com.profilediscovery.model.UserProfile
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import javax.inject.Inject
import javax.inject.Singleton

private fun CachedProfileEntity.toUserProfile(isFavorite: Boolean): UserProfile = UserProfile(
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

private fun FavoriteEntity.toUserProfile(): UserProfile = UserProfile(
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

@Singleton
class DiscoveryRepository @Inject constructor(
    private val api: RandomUserApiService,
    private val cachedProfileDao: CachedProfileDao,
    private val favoriteDao: FavoriteDao
) {

    /** Browse Profiles: hits the public API, falls back to local cache on failure. */
    suspend fun fetchProfiles(page: Int = 1, pageSize: Int = 25): Resource<List<UserProfile>> {
        return try {
            val response = api.fetchProfiles(results = pageSize, page = page)
            val favoriteIds = favoriteDao.getAllIds().toSet()
            val profiles = response.results.map { dto ->
                dto.toDomain().let { it.copy(isFavorite = favoriteIds.contains(it.id)) }
            }
            if (page == 1) {
                cachedProfileDao.replaceAll(profiles.map { it.toCachedEntity() })
            }
            Resource.Success(profiles)
        } catch (e: Exception) {
            // Network/API failure -> gracefully degrade to whatever was cached
            // from the last successful fetch (Cached Data requirement).
            val cached = cachedProfileDao.getAll()
            if (cached.isNotEmpty() && page == 1) {
                val favoriteIds = favoriteDao.getAllIds().toSet()
                val fallback = cached.map { it.toUserProfile(favoriteIds.contains(it.profileId)) }
                Resource.Success(fallback)
            } else {
                Resource.Error(ErrorMapper.map(e))
            }
        }
    }

    /** Saved/Favorite Profiles, observed reactively so the Favorites screen auto-updates. */
    fun observeFavorites(): Flow<List<UserProfile>> = flow {
        favoriteDao.observeAll().collect { favorites ->
            emit(favorites.map { it.toUserProfile() })
        }
    }

    fun observeIsFavorite(profileId: String): Flow<Boolean> =
        favoriteDao.observeIsFavorite(profileId)

    suspend fun toggleFavorite(profile: UserProfile) {
        val isCurrentlyFavorite = favoriteDao.observeIsFavorite(profile.id).first()
        if (isCurrentlyFavorite) {
            favoriteDao.deleteById(profile.id)
        } else {
            favoriteDao.insert(profile.toFavoriteEntity())
        }
    }
}
