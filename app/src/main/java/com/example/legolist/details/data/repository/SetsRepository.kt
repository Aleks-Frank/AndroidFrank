package com.example.legolist.details.data.repository

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import com.example.legolist.DetailsPackage.database.DetailsDBEntity
import com.example.legolist.DetailsPackage.database.db.DetailsDatabase
import com.example.legolist.details.data.mapper.MinifigsResponseToEntityMapper
import com.example.legolist.details.data.model.SetsApi
import com.example.legolist.details.domain.model.SetsEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

class SetsRepository(
    private val api: SetsApi,
    private val mapper: MinifigsResponseToEntityMapper,
    private val dataStore: DataStore<Preferences>,
    private val detailsDatabase: DetailsDatabase,
) {

    private val sortByNameKey = booleanPreferencesKey(SORT_BY_NAME_KEY)

    suspend fun getSets() = withContext(Dispatchers.IO) {
        val response = api.getMinifigs()
        mapper.mapResponse(response)
    }

    suspend fun getSetsSorted(): List<SetsEntity> = withContext(Dispatchers.IO) {
        val response = api.getMinifigs()
        val sets = mapper.mapResponse(response)

        val shouldSort = getSortByNameSetting()
        if (shouldSort) {
            sets.sortedBy { it.idName }
        } else {
            sets
        }
    }

    // Метод для получения настройки сортировки
    private suspend fun getSortByNameSetting(): Boolean {
        return dataStore.data
            .map { it[sortByNameKey] ?: false }
            .first()
    }

    // Сохраняем Boolean значение
    suspend fun setSortByNameSetting(shouldSort: Boolean) = withContext(Dispatchers.IO) {
        dataStore.edit {
            it[sortByNameKey] = shouldSort
        }
    }

    // Flow для наблюдения за изменением настройки
    fun observeSortByNameSetting(): Flow<Boolean> =
        dataStore.data.map { it[sortByNameKey] ?: false }

    suspend fun getFavorites() =
        withContext(Dispatchers.IO){
            detailsDatabase.detailsDao().getAll().map {
                SetsEntity(
                    id = it.idDetail.toString(),
                    idName = it.idName.toString(),
                    type = it.type.orEmpty(),
                    countDetails = it.countDetails.toString(),
                    imageUrl = it.imageUrl.toString(),
                )
            }
        }

    suspend fun saveFavorites(details: SetsEntity) =
        withContext(Dispatchers.IO){
            detailsDatabase.detailsDao().insert(
                DetailsDBEntity(
                    idName = details.idName,
                    type = details.type,
                    countDetails = details.countDetails,
                    imageUrl = details.imageUrl,
                )
            )
        }

    suspend fun deleteFromFavorites(details: SetsEntity) =
        withContext(Dispatchers.IO) {
            detailsDatabase.detailsDao().deleteByIdName(details.idName)
        }

    suspend fun isFavorite(idName: String): Boolean =
        withContext(Dispatchers.IO) {
            detailsDatabase.detailsDao().getByIdName(idName) != null
        }

    // Обновленный метод для проверки избранного по всем полям
    suspend fun isFavorite(details: SetsEntity): Boolean =
        withContext(Dispatchers.IO) {
            detailsDatabase.detailsDao().getByIdName(details.idName) != null
        }

    companion object {
        private const val SORT_BY_NAME_KEY = "SORT_BY_NAME_KEY"
    }

}