package com.example.legolist.DetailsPackage.viewModel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.legolist.DetailsPackage.model.DetailsUiModel
import com.example.legolist.DetailsPackage.model.SetsListViewState
import com.example.legolist.DetailsScreen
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
    private val interactor: SetsInteractor
): ViewModel() {
    private val mutableState = MutableStateFlow(SetsListViewState())
    val viewState = mutableState.asStateFlow()

    init {
        loadSets()
    }

    fun onDetailsClick(details: DetailsUiModel) {
        topLevelBackStack.add(DetailsScreen(details))
    }

    private fun loadSets() {
        viewModelScope.launch {
            updateState(SetsListViewState.State.Loading)
            try {
                val sets = interactor.getSets()
                updateState(SetsListViewState.State.Success(mapToUi(sets)))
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