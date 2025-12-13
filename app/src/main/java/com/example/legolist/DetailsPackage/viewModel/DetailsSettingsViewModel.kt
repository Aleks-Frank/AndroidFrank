package com.example.legolist.DetailsPackage.viewModel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.legolist.DetailsPackage.model.DetailsSettingsState
import com.example.legolist.details.domain.interactor.SetsInteractorImpl
import com.example.legolist.navigation.Route
import com.example.legolist.navigation.TopLevelBackStack
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.compose
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class DetailsSettingsViewModel(
    private val topLevelBackStack: TopLevelBackStack<Route>,
    private val interactorImpl: SetsInteractorImpl,
): ViewModel() {
    private val mutableState = MutableStateFlow(DetailsSettingsState())
    val viewState = mutableState.asStateFlow()

    init {
        viewModelScope.launch {
            // Получаем Boolean значение
            interactorImpl.observeSortByNameSetting().collect { shouldSort ->
                mutableState.update { it.copy(shouldSortByName = shouldSort) }
            }
        }
    }

    // Принимаем Boolean
    fun onDetailsCheckerChange(isChecked: Boolean) {
        mutableState.update { it.copy(shouldSortByName = isChecked) }
    }

    fun onBack() {
        topLevelBackStack.removeLast()
    }

    fun onSaveClicked() {
        viewModelScope.launch {
            interactorImpl.setSortByNameSetting(viewState.value.shouldSortByName)
            onBack()
        }
    }
}

