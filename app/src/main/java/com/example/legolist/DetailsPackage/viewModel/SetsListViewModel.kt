package com.example.legolist.DetailsPackage.viewModel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.legolist.DetailsPackage.model.DetailsUiModel
import com.example.legolist.DetailsPackage.model.SetsListViewState
import com.example.legolist.DetailsScreen
import com.example.legolist.details.data.filter.FilterPreferences
import com.example.legolist.details.data.repository.FilterPreferencesRepository
import com.example.legolist.details.domain.interactor.SetsInteractor
import com.example.legolist.details.domain.model.SetsEntity
import com.example.legolist.navigation.Route
import com.example.legolist.navigation.TopLevelBackStack
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class SetsListViewModel(
    private val topLevelBackStack: TopLevelBackStack<Route>,
    private val interactor: SetsInteractor,
    private val filterRepository: FilterPreferencesRepository
): ViewModel() {
    private val mutableState = MutableStateFlow(SetsListViewState())
    val viewState = mutableState.asStateFlow()

    private var allSets = emptyList<SetsEntity>()  // Храним все загруженные наборы
    private var currentFilters = FilterPreferences()

    init {
        loadSets()
        observeFilters()
    }

    fun onDetailsClick(details: DetailsUiModel) {
        topLevelBackStack.add(DetailsScreen(details))
    }

    private fun observeFilters() {
        viewModelScope.launch {
            filterRepository.filterFlow.collect { filters ->
                currentFilters = filters
                applyFilters()  // Применяем фильтры при их изменении
            }
        }
    }

    private fun applyFilters() {
        val filteredSets = allSets.filter { set ->
            // Фильтрация по количеству деталей
            val passesMinParts = currentFilters.minParts?.let { minParts ->
                set.countDetails.toIntOrNull() ?: 0 >= minParts
            } ?: true

            // Фильтрация по поисковому запросу
            val passesSearch = currentFilters.searchQuery.let { query ->
                if (query.isBlank()) true
                else set.idName.contains(query, ignoreCase = true)
            }

            passesMinParts && passesSearch
        }

        // Сортировка
        val sortedSets = when (currentFilters.sortBy) {
            "parts" -> filteredSets.sortedByDescending {
                it.countDetails.toIntOrNull() ?: 0
            }
            else -> filteredSets.sortedBy { it.idName }  // По умолчанию по имени
        }

        updateState(SetsListViewState.State.Success(mapToUi(sortedSets)))
    }

    private fun loadSets() {
        viewModelScope.launch {
            updateState(SetsListViewState.State.Loading)
            try {
                allSets = interactor.getSets()
                applyFilters()
            } catch (e: Exception) {
                updateState(SetsListViewState.State.Error(e.message ?: "Unknown error"))
                e.printStackTrace()
            }
        }
    }

    private fun mapToUi(sets: List<SetsEntity>): List<DetailsUiModel> = sets.map { set ->
        DetailsUiModel(
            id = set.id,
            idName = set.idName,
            type = set.type,
            countDetails = set.countDetails,
            imageUrl = set.imageUrl
        )
    }

    private fun updateState(state: SetsListViewState.State) =
        mutableState.update { it.copy(state = state) }
}