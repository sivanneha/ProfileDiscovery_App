package com.profilediscovery.ui.discovery

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.k2l.profilediscovery.data.repository.DiscoveryRepository
import com.k2l.profilediscovery.model.UserProfile
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ProfileDetailViewModel @Inject constructor(
    private val repository: DiscoveryRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val profileId: String = checkNotNull(savedStateHandle["profileId"])

    private val _profile = MutableStateFlow<UserProfile?>(null)
    val profile: StateFlow<UserProfile?> = _profile.asStateFlow()

    val isFavorite: StateFlow<Boolean> = MutableStateFlow(false)

    init {
        viewModelScope.launch {
            // The detail screen is opened from either Discovery or Favorites,
            // both of which already hold the full profile in memory/cache;
            // we re-fetch the cached feed + favorites here so deep navigation
            // (e.g. after a process restart) still resolves correctly.
            val result = repository.fetchProfiles()
            val fromFeed = (result as? com.k2l.profilediscovery.common.Resource.Success)
                ?.data?.find { it.id == profileId }

            repository.observeFavorites().collect { favorites ->
                val fromFavorites = favorites.find { it.id == profileId }
                val resolved = fromFavorites ?: fromFeed
                if (resolved != null) {
                    _profile.value = resolved.copy(isFavorite = fromFavorites != null)
                }
            }
        }
    }

    fun toggleFavorite() {
        val current = _profile.value ?: return
        viewModelScope.launch {
            repository.toggleFavorite(current)
        }
    }
}
