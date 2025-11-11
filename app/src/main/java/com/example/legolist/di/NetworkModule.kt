package com.example.legolist.di

import com.example.legolist.details.data.mapper.MinifigsResponseToEntityMapper
import com.example.legolist.details.data.model.SetsApi
import com.example.legolist.details.domain.interactor.SetsInteractorImpl
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import org.koin.dsl.module
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory

val networkModule = module {
    single {
        OkHttpClient.Builder()
            .addInterceptor { chain ->
                val original = chain.request()
                val request = original.newBuilder()
                    .header("Content-Type", "application/json")
                    .header("Accept", "application/json")
                    .header("Authorization", "key 7379de87ee31a1b9015e4bf0a4754400")
                    .method(original.method, original.body)
                    .build()
                chain.proceed(request)
            }
            .build()
    }

    single {
        val json = Json {
            explicitNulls = false
            ignoreUnknownKeys = true
            coerceInputValues = true
        }
        Retrofit.Builder()
            .baseUrl("https://rebrickable.com")
            .addConverterFactory(
                json.asConverterFactory(
                    "application/json".toMediaType()
                )
            )
            .client(get())
            .build()
    }

    single<SetsApi> { get<Retrofit>().create(SetsApi::class.java) }
}