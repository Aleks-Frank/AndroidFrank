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
    private var isFirstLoad = true

    init {
        observeSortSetting()
        loadSets() // Только начальная загрузка
    }

    private fun observeSortSetting() {
        viewModelScope.launch {
            // Наблюдаем за изменениями настройки сортировки
            interactor.observeSortByNameSetting()
                .collect { shouldSort ->
                    // При изменении настройки перезагружаем данные
                    loadSetsWithCurrentFilter()
                }
        }
    }

    private suspend fun loadSetsWithCurrentFilter() {
        updateState(SetsListViewState.State.Loading)
        try {
            val sets = when (viewState.value.currentFilter) {
                DetailsListFilter.ALL -> {
                    // Получаем текущую настройку сортировки
                    val shouldSort = interactor.observeSortByNameSetting().first()
                    if (shouldSort) {
                        interactor.getSetsSorted()
                    } else {
                        interactor.getSets()
                    }
                }
                DetailsListFilter.FAVORITES -> {
                    // Получаем текущую настройку сортировки
                    val shouldSort = interactor.observeSortByNameSetting().first()
                    val favorites = interactor.getFavorites()
                    if (shouldSort) {
                        favorites.sortedBy { it.idName }
                    } else {
                        favorites
                    }
                }
            }
            updateState(SetsListViewState.State.Success(mapToUi(sets)))
        } catch (e: Exception) {
            updateState(SetsListViewState.State.Error(e.message ?: "Unknown error"))
            e.printStackTrace()
        }
    }

    private fun loadSets(forceRefresh: Boolean = false) {
        viewModelScope.launch {
            // Если не принудительное обновление и не первая загрузка,
            // можно сразу показать cached данные если они есть
            if (!forceRefresh && !isFirstLoad) {
                updateState(SetsListViewState.State.LoadingFromCache)
            } else {
                updateState(SetsListViewState.State.Loading)
            }

            try {
                val sets = when (viewState.value.currentFilter) {
                    DetailsListFilter.ALL -> {
                        val shouldSort = interactor.observeSortByNameSetting().first()
                        if (forceRefresh) {
                            // Принудительное обновление
                            if (shouldSort) {
                                interactor.getSetsSorted() // перезагрузит из-за отсутствия кэша
                            } else {
                                interactor.refreshSets()
                            }
                        } else {
                            if (shouldSort) {
                                interactor.getSetsSorted()
                            } else {
                                interactor.getSets()
                            }
                        }
                    }
                    DetailsListFilter.FAVORITES -> {
                        // Для избранных всегда из базы
                        val shouldSort = interactor.observeSortByNameSetting().first()
                        val favorites = interactor.getFavorites()
                        if (shouldSort) {
                            favorites.sortedBy { it.idName }
                        } else {
                            favorites
                        }
                    }
                }

                isFirstLoad = false
                updateState(SetsListViewState.State.Success(mapToUi(sets)))
            } catch (e: Exception) {
                updateState(SetsListViewState.State.Error(e.message ?: "Unknown error"))
                e.printStackTrace()
            }
        }
    }

    fun refresh() {
        loadSets(forceRefresh = true)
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
            imageUrl = set.imageUrl
        )
    }

    fun onSettingsClick() {
        topLevelBackStack.add(DetailsSettings)
    }

    private fun updateState(state: SetsListViewState.State) =
        mutableState.update { it.copy(listState = state) }

    fun onFilterChange(filter: DetailsListFilter) {
        mutableState.update { it.copy(currentFilter = filter) }
        loadSets() // Загружаем данные для нового фильтра
    }

}