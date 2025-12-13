package com.example.legolist.details.domain.interactor

import com.example.legolist.details.data.mapper.MinifigsResponseToEntityMapper
import com.example.legolist.details.data.model.SetsApi
import com.example.legolist.details.data.repository.SetsRepository
import com.example.legolist.details.domain.model.SetsEntity

class SetsInteractorImpl(
    private val repository: SetsRepository
) {
    suspend fun getSets() = repository.getSets()

    suspend fun getSetsSorted() = repository.getSetsSorted()

    fun observeSortByNameSetting() = repository.observeSortByNameSetting()

    suspend fun setSortByNameSetting(shouldSort: Boolean) =
        repository.setSortByNameSetting(shouldSort)

    suspend fun saveFavorite(details: SetsEntity) = repository.saveFavorites(details)

    suspend fun getFavorites() = repository.getFavorites()

    suspend fun toggleFavorite(details: SetsEntity) {
        if (repository.isFavorite(details)) {
            repository.deleteFromFavorites(details)
        } else {
            repository.saveFavorites(details)
        }
    }

    suspend fun isFavorite(details: SetsEntity): Boolean {
        return repository.isFavorite(details)
    }

    suspend fun deleteFavorite(details: SetsEntity) {
        repository.deleteFromFavorites(details)
    }

}