package com.example.legolist.details.domain.interactor

import com.example.legolist.details.data.mapper.MinifigsResponseToEntityMapper
import com.example.legolist.details.data.model.SetsApi
import com.example.legolist.details.domain.model.SetsEntity

class SetsInteractorImpl(
    private val setsApi: SetsApi,
    private val mapper: MinifigsResponseToEntityMapper
) : SetsInteractor {

    override suspend fun getSets(): List<SetsEntity> {
        val response = setsApi.getMinifigs()
        return mapper.mapResponse(response)
    }
}