package com.example.legolist.details.domain.interactor

import com.example.legolist.details.domain.model.SetsEntity

interface SetsInteractor {
    suspend fun getSets(): List<SetsEntity>
}