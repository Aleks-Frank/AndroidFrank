package com.example.legolist.di

import android.content.Context
import android.net.ConnectivityManager
import com.example.legolist.details.data.mapper.MinifigsResponseToEntityMapper
import com.example.legolist.details.data.model.SetsApi
import com.example.legolist.details.domain.interactor.SetsInteractorImpl
import kotlinx.serialization.json.Json
import okhttp3.Cache
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import org.koin.dsl.module
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import java.io.File

val networkModule = module { // Модуль Koin для сети
    single { // Singleton зависимость
        // Создаем кэш для HTTP ответов
        val cacheSize = 10 * 1024 * 1024 // Размер 10 MB
        val cacheDirectory = File(get<Context>().cacheDir, "http_cache") // Файл для кеша
        val cache = Cache(cacheDirectory, cacheSize.toLong()) // Создаем кеш

        OkHttpClient.Builder()
            .cache(cache) // Включаем кэширование
            .addInterceptor { chain ->
                val original = chain.request()
                val request = original.newBuilder()
                    .header("Content-Type", "application/json")
                    .header("Accept", "application/json")
                    .header("Authorization", "key 0aefd6922f81d54c972e4115d3ef2b4c")
                    .method(original.method, original.body)
                    .build()
                chain.proceed(request)
            }
            // Добавляем интерцептор для управления кэшем
            .addNetworkInterceptor { chain ->
                val response = chain.proceed(chain.request())
                // Устанавливаем заголовки кэширования для всех ответов
                response.newBuilder()
                    .header("Cache-Control", "public, max-age=300") // Кэшируем на 5 минут
                    .build()
            }
            // Добавляем offline интерцептор
            .addInterceptor { chain ->
                var request = chain.request()
                val connectivityManager = get<Context>().getSystemService(Context.CONNECTIVITY_SERVICE)
                        as ConnectivityManager

                val isNetworkAvailable = connectivityManager.activeNetworkInfo?.isConnected == true

                // Если нет сети, используем кэшированные данные
                if (!isNetworkAvailable) {
                    request = request.newBuilder()
                        .header("Cache-Control", "public, only-if-cached, max-stale=" + 60 * 60 * 24 * 7) // 7 дней
                        .build()
                }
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