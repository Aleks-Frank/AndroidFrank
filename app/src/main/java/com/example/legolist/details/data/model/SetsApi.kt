package com.example.legolist.details.data.model

import retrofit2.http.GET

interface SetsApi {
    @GET("/api/v3/lego/minifigs/")
    suspend fun getMinifigs(): MinifigsListResponse
}