package com.example.legolist.DetailsPackage

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.legolist.DetailsPackage.model.DetailsUiModel
import com.example.legolist.DetailsPackage.model.DetailsViewState
import com.example.legolist.details.data.model.MinifigResponse
import com.example.legolist.navigation.Route
import com.example.legolist.navigation.TopLevelBackStack
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class DetailsViewModel(
    private val topLevelBackStack: TopLevelBackStack<Route>,
    val details: DetailsUiModel,
): ViewModel() {
    private val mutableState = MutableStateFlow(DetailsViewState(details))
    val state = mutableState.asStateFlow()

    fun onBack(){
        topLevelBackStack.removeLast()
    }
}