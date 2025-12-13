package com.example.legolist.DetailsPackage

import android.media.Rating
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.legolist.DetailsPackage.model.DetailsUiModel
import com.example.legolist.DetailsPackage.model.DetailsViewState
import com.example.legolist.DetailsSettings
import com.example.legolist.details.data.model.MinifigResponse
import com.example.legolist.details.domain.interactor.SetsInteractorImpl
import com.example.legolist.details.domain.model.SetsEntity
import com.example.legolist.navigation.Route
import com.example.legolist.navigation.TopLevelBackStack
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class DetailsViewModel(
    private val topLevelBackStack: TopLevelBackStack<Route>,
    private val details: DetailsUiModel,
    private val interactorImpl: SetsInteractorImpl,
): ViewModel() {
    private val mutableState = MutableStateFlow(DetailsViewState(details))
    val state = mutableState.asStateFlow()

    init {
        loadFavoriteStatus()
    }

    private fun loadFavoriteStatus() {
        viewModelScope.launch {
            try {
                val isFavorite = interactorImpl.isFavorite(
                    SetsEntity(
                        id = details.id,
                        idName = details.idName,
                        type = details.type,
                        countDetails = details.countDetails,
                        imageUrl = details.imageUrl
                    )
                )

                mutableState.update {
                    it.copy(rating = if (isFavorite) 1f else 0f)
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }


    fun onBack() {
        topLevelBackStack.removeLast()
    }

    fun onRatingChange(rating: Float) {
        viewModelScope.launch {
            val setsEntity = SetsEntity(
                id = details.id,
                idName = details.idName,
                type = details.type,
                countDetails = details.countDetails,
                imageUrl = details.imageUrl
            )

            // Используем toggleFavorite вместо сохранения
            interactorImpl.toggleFavorite(setsEntity)

            // Обновляем состояние звездочки
            val newRating = if (rating == state.value.rating) 0f else 1f
            mutableState.update {
                it.copy(rating = newRating)
            }
        }
    }

    fun onSettingsClick() {
        topLevelBackStack.add(DetailsSettings)
    }
}