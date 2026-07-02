package com.profilediscovery.ui.discovery

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.k2l.profilediscovery.common.Resource
import com.k2l.profilediscovery.data.repository.DiscoveryRepository
import com.k2l.profilediscovery.model.UserProfile
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class DiscoveryFilter(
    val minAge: Int = 18,
    val maxAge: Int = 90,
    val occupation: String? = null // null = any
)

data class DiscoveryUiState(
    val isLoading: Boolean = false,
    val isRefreshing: Boolean = false,
    val allProfiles: List<UserProfile> = emptyList(),
    val visibleProfiles: List<UserProfile> = emptyList(),
    val searchQuery: String = "",
    val filter: DiscoveryFilter = DiscoveryFilter(),
    val errorMessage: String? = null
)

@HiltViewModel
class DiscoveryViewModel @Inject constructor(
    private val repository: DiscoveryRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(DiscoveryUiState())
    val uiState: StateFlow<DiscoveryUiState> = _uiState.asStateFlow()

    init {
        loadProfiles()
    }

    fun loadProfiles(isRefresh: Boolean = false) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = !isRefresh, isRefreshing = isRefresh, errorMessage = null) }
            when (val result = repository.fetchProfiles()) {
                is Resource.Success -> _uiState.update {
                    it.copy(
                        isLoading = false,
                        isRefreshing = false,
                        allProfiles = result.data,
                        visibleProfiles = applyFilters(result.data, it.searchQuery, it.filter)
                    )
                }
                is Resource.Error -> _uiState.update {
                    it.copy(isLoading = false, isRefreshing = false, errorMessage = result.message)
                }
                Resource.Loading -> Unit
            }
        }
    }

    fun onSearchQueryChange(query: String) {
        _uiState.update {
            it.copy(searchQuery = query, visibleProfiles = applyFilters(it.allProfiles, query, it.filter))
        }
    }

    fun onFilterChange(filter: DiscoveryFilter) {
        _uiState.update {
            it.copy(filter = filter, visibleProfiles = applyFilters(it.allProfiles, it.searchQuery, filter))
        }
    }

    fun toggleFavorite(profile: UserProfile) {
        viewModelScope.launch {
            repository.toggleFavorite(profile)
            // Optimistically flip favorite state in both lists so the UI
            // updates instantly without waiting for a full reload.
            _uiState.update { state ->
                val updatedAll = state.allProfiles.map {
                    if (it.id == profile.id) it.copy(isFavorite = !it.isFavorite) else it
                }
                state.copy(
                    allProfiles = updatedAll,
                    visibleProfiles = applyFilters(updatedAll, state.searchQuery, state.filter)
                )
            }
        }
    }

    private fun applyFilters(
        profiles: List<UserProfile>,
        query: String,
        filter: DiscoveryFilter
    ): List<UserProfile> {
        return profiles.filter { profile ->
            val matchesQuery = query.isBlank() ||
                profile.fullName.contains(query, ignoreCase = true) ||
                profile.occupation.contains(query, ignoreCase = true) ||
                profile.location.contains(query, ignoreCase = true)
            val matchesAge = profile.age in filter.minAge..filter.maxAge
            val matchesOccupation = filter.occupation == null || profile.occupation == filter.occupation
            matchesQuery && matchesAge && matchesOccupation
        }
    }
}
