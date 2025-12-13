package com.example.legolist.DetailsPackage.viewModel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.legolist.DetailsPackage.model.DetailsListFilter
import com.example.legolist.DetailsPackage.model.DetailsUiModel
import com.example.legolist.DetailsPackage.model.SetsListViewState
import com.example.legolist.DetailsScreen
import com.example.legolist.DetailsSettings
import com.example.legolist.details.domain.interactor.SetsInteractorImpl
import com.example.legolist.details.domain.model.SetsEntity
import com.example.legolist.navigation.Route
import com.example.legolist.navigation.TopLevelBackStack
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class SetsListViewModel(
    private val topLevelBackStack: TopLevelBackStack<Route>,
    private val interactor: SetsInteractorImpl,
): ViewModel() {
    private val mutableState = MutableStateFlow(SetsListViewState())
    val viewState = mutableState.asStateFlow()

    init {
        observeSortSetting()
        loadSets()
    }

    private fun observeSortSetting() {
        viewModelScope.launch {
            interactor.observeSortByNameSetting()
                .collect { shouldSort ->
                    loadSetsWithCurrentFilter()
                }
        }
    }

    private suspend fun loadSetsWithCurrentFilter() {
        updateState(SetsListViewState.State.Loading)
        try {
            val sets = when (viewState.value.currentFilter) {
                DetailsListFilter.ALL -> {
                    val shouldSort = interactor.observeSortByNameSetting().first()
                    val allSets = if (shouldSort) {
                        interactor.getSetsSorted()
                    } else {
                        interactor.getSets()
                    }
                    // Добавляем информацию об избранных для каждого элемента
                    val favorites = interactor.getFavorites()
                    val favoriteIds = favorites.map { it.idName }.toSet()
                    allSets.map { set ->
                        set.copy(isFavorite = favoriteIds.contains(set.idName))
                    }
                }
                DetailsListFilter.FAVORITES -> {
                    val shouldSort = interactor.observeSortByNameSetting().first()
                    val favorites = interactor.getFavorites()
                    val sortedFavorites = if (shouldSort) {
                        favorites.sortedBy { it.idName }
                    } else {
                        favorites
                    }
                    // Все элементы в избранном помечаем как избранные
                    sortedFavorites.map { it.copy(isFavorite = true) }
                }
            }
            updateState(SetsListViewState.State.Success(mapToUi(sets)))
        } catch (e: Exception) {
            updateState(SetsListViewState.State.Error(e.message ?: "Unknown error"))
            e.printStackTrace()
        }
    }

    private fun loadSets() {
        viewModelScope.launch {
            loadSetsWithCurrentFilter()
        }
    }

    fun onDetailsClick(details: DetailsUiModel) {
        topLevelBackStack.add(DetailsScreen(details))
    }

    private fun mapToUi(sets: List<SetsEntity>): List<DetailsUiModel> = sets.map { set ->
        DetailsUiModel(
            id = set.id,
            idName = set.idName,
            type = set.type,
            countDetails = set.countDetails,
            imageUrl = set.imageUrl,
            isFavorite = set.isFavorite // Добавляем информацию об избранном
        )
    }

    fun onSettingsClick() {
        topLevelBackStack.add(DetailsSettings)
    }

    private fun updateState(state: SetsListViewState.State) =
        mutableState.update { it.copy(listState = state) }

    fun onFilterChange(filter: DetailsListFilter) {
        mutableState.update { it.copy(currentFilter = filter) }
        loadSets()
    }

    // Новый метод для переключения избранного
    fun onToggleFavorite(details: DetailsUiModel) {
        viewModelScope.launch {
            try {
                val setsEntity = SetsEntity(
                    id = details.id,
                    idName = details.idName,
                    type = details.type,
                    countDetails = details.countDetails,
                    imageUrl = details.imageUrl
                )

                // Переключаем состояние избранного
                interactor.toggleFavorite(setsEntity)

                // Если текущий фильтр - FAVORITES и мы удалили элемент,
                // нужно обновить список сразу
                if (viewState.value.currentFilter == DetailsListFilter.FAVORITES) {
                    loadSets()
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun onRetryClick() {
        loadSets()
    }
}