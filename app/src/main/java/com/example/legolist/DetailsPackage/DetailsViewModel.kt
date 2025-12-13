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
                // Проверяем, есть ли этот элемент в избранных
                val favorites = interactorImpl.getFavorites()
                val isFavorite = favorites.any { it.id == details.id }

                // Если есть в избранных, устанавливаем рейтинг 1 (или любой другой > 0)
                if (isFavorite) {
                    mutableState.update {
                        it.copy(rating = 1f) // Или другое значение по умолчанию
                    }
                }
            } catch (e: Exception) {
                // Обработка ошибки
                e.printStackTrace()
            }
        }
    }

    fun onBack() {
        topLevelBackStack.removeLast()
    }

    fun onRatingChange(rating: Float) {
        val newRating = if (rating == state.value.rating) 0f else rating

        mutableState.update {
            it.copy(rating = newRating)
        }

        viewModelScope.launch {
            if (newRating > 0) {
                interactorImpl.saveFavorite(
                    SetsEntity(
                        id = details.id,
                        idName = details.idName,
                        type = details.type,
                        countDetails = details.countDetails,
                        imageUrl = details.imageUrl
                    )
                )
            }
        }
    }

    fun onSettingsClick() {
        topLevelBackStack.add(DetailsSettings)
    }
}