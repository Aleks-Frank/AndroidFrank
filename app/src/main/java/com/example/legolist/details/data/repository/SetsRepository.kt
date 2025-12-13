package com.example.legolist.details.data.repository

import android.util.Log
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

//Репозиторий для бизнес-логики
class SetsRepository(
    private val api: SetsApi, //API для сетевых запросов
    private val mapper: MinifigsResponseToEntityMapper, //Маппер для преобразования данных (JSON и Entity)
    private val dataStore: DataStore<Preferences>, //Хранение настроек
    private val detailsDatabase: DetailsDatabase, // Локальная БД
) {

    private var cachedSets: List<SetsEntity>? = null //Переменная для хранения кэшированных данных
    private var cacheTimestamp: Long = 0 // Время последнего обновления кэша (мс)
    private val CACHE_VALIDITY_MS = 5 * 60 * 1000L // Срок годности кэша: 5 минут

    private val sortByNameKey = booleanPreferencesKey(SORT_BY_NAME_KEY) // Ключ для хранения настройки сортировки

    // Метод для получения минифигурок
    suspend fun getSets(): List<SetsEntity> = withContext(Dispatchers.IO) { // Запускаем в потоке IO
        val startTime = System.currentTimeMillis() // Фиксируем время начала
        val TAG = "SetsRepository" // Тег для логирования

        // Проверяем, есть ли свежие данные в кэше
        val currentTime = System.currentTimeMillis() // Текущее время
        cachedSets?.let { cached -> // Если cachedSets не null, выполняем блок
            if (currentTime - cacheTimestamp < CACHE_VALIDITY_MS) { // Проверяем, не устарел ли кэш
                val elapsed = System.currentTimeMillis() - startTime // Время выполнения
                Log.d(TAG, "✅ [CACHE] Loaded ${cached.size} items from memory cache in ${elapsed}ms") // Лог
                return@withContext cached // Возвращает данные из кеша
            }
        }

        try {
            Log.d(TAG, "⏱️ [API] Start fetching sets...") // Лог начала загрузки
            val response = api.getMinifigs() // Вызов API
            val apiTime = System.currentTimeMillis() - startTime // Время API запроса
            Log.d(TAG, "📡 [API] Response received in ${apiTime}ms") // Лог получения ответа

            // Маппинг данных
            val mappingStart = System.currentTimeMillis() // Начало маппинга
            val sets = mapper.mapResponse(response) // Преобразование JSON в Entity
            val mappingTime = System.currentTimeMillis() - mappingStart // Время маппинга

            // Сохраняем в кэш
            cachedSets = sets
            cacheTimestamp = System.currentTimeMillis() // Обновляем время кэша

            val totalTime = System.currentTimeMillis() - startTime // Общее время
            Log.d(TAG, "[CACHE] Stored ${sets.size} items in memory cache") // Лог сохранени

            sets // Возвращаем данные
        } catch (e: Exception) { // Обработка ошибок
            val elapsed = System.currentTimeMillis() - startTime // Время до ошибки

            // Если есть устаревшие данные в кэше, возвращаем их при ошибке сети
            cachedSets?.let { cached ->
                Log.w(TAG, "⚠️ [CACHE] Network error after ${elapsed}ms, returning stale cache (${cached.size} items)")
                return@withContext cached
            }

            Log.e(TAG, "❌ [API] Error after ${elapsed}ms: ${e.message}", e) // Лог ошибки
            throw e // Исключение
        }
    }

    suspend fun getSetsSorted(): List<SetsEntity> = withContext(Dispatchers.IO) {
        // Сначала пробуем получить данные из кэша
        val currentTime = System.currentTimeMillis()
        if (cachedSets != null && currentTime - cacheTimestamp < CACHE_VALIDITY_MS) { // Проверка свежести кэша
            val sets = cachedSets!! // Берем данные из кэша (!! - уверены, что не null)
            val shouldSort = getSortByNameSetting() // Применяем сортировку
            return@withContext if (shouldSort) sets.sortedBy { it.idName } else sets // Сортируем
        }

        // Если кэш устарел, загружаем с API
        val response = api.getMinifigs() // API запрос
        val sets = mapper.mapResponse(response) // маппер

        cachedSets = sets // Сохраняем в кэш
        cacheTimestamp = System.currentTimeMillis()

        val shouldSort = getSortByNameSetting()
        if (shouldSort) {
            sets.sortedBy { it.idName } // Сортировка по названию
        } else {
            sets
        }
    }

    // Метод для принудительного обновления
    suspend fun refreshSets(): List<SetsEntity> {
        cachedSets = null // Очищаем кэш
        cacheTimestamp = 0 // Сбрасываем время
        return getSets() // Загружаем свежие данные
    }

    // Очистка кэша
    fun clearCache() {
        cachedSets = null
        cacheTimestamp = 0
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

    companion object {
        private const val SORT_BY_NAME_KEY = "SORT_BY_NAME_KEY"
    }


}