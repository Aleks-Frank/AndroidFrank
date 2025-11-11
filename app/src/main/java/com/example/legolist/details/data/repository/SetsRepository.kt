package com.example.legolist.details.data.repository

import com.example.legolist.details.data.mapper.MinifigsResponseToEntityMapper
import com.example.legolist.details.data.model.SetsApi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class SetsRepository(
    private val api: SetsApi,
    private val mapper: MinifigsResponseToEntityMapper
) {
    suspend fun getSets() = withContext(Dispatchers.IO){
        val response = api.getMinifigs()
        mapper.mapResponse(response)
    }
}