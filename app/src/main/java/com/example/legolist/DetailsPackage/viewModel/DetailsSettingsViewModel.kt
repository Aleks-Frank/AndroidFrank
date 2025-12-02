package com.example.legolist.DetailsPackage.viewModel

import androidx.lifecycle.ViewModel
import com.example.legolist.DetailsPackage.model.DitailsState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class DetailsSettingsViewModel: ViewModel() {
    private val mutableState = MutableStateFlow(DitailsState())
    val viewState = mutableState.asStateFlow()

    fun onDetailsChecker(isChecked: Boolean) {
        mutableState.update { currentState ->
            currentState.copy(isChecked = isChecked)
        }
    }

}