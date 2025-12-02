package com.example.legolist.DetailsPackage.model

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.legolist.details.data.filter.FilterPreferences
import com.example.legolist.details.data.repository.FilterPreferencesRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class FilterViewModel(
    private val filterRepository: FilterPreferencesRepository
) : ViewModel() {

    private val _state = MutableStateFlow(FilterPreferences())
    val state = _state.asStateFlow()

    init {
        viewModelScope.launch {
            filterRepository.filterFlow.collect { preferences ->
                _state.value = preferences
            }
        }
    }

    fun updateMinParts(minParts: Int?) {
        viewModelScope.launch {
            filterRepository.updateMinParts(minParts)
        }
    }

    fun updateSearchQuery(query: String) {
        viewModelScope.launch {
            filterRepository.updateSearchQuery(query)
        }
    }

    fun updateSortBy(sortBy: String) {
        viewModelScope.launch {
            filterRepository.updateSortBy(sortBy)
        }
    }

    fun clearFilters() {
        viewModelScope.launch {
            filterRepository.clearAll()
        }
    }
}