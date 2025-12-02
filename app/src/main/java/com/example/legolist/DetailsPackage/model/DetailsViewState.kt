package com.example.legolist.DetailsPackage.model

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

data class DetailsViewState(
    val details: DetailsUiModel,
) {
}