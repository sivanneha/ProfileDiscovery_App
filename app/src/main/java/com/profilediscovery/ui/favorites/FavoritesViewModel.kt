package com.profilediscovery.ui.favorites

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.profilediscovery.data.repository.DiscoveryRepository
import com.profilediscovery.model.UserProfile
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class FavoritesViewModel @Inject constructor(
    private val repository: DiscoveryRepository
) : ViewModel() {

    private val _favorites = MutableStateFlow<List<UserProfile>>(emptyList())
    val favorites: StateFlow<List<UserProfile>> = _favorites.asStateFlow()

    init {
        viewModelScope.launch {
            repository.observeFavorites().collect { _favorites.value = it }
        }
    }

    fun removeFavorite(profile: UserProfile) {
        viewModelScope.launch { repository.toggleFavorite(profile) }
    }
}
