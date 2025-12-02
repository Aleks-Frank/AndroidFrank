package com.example.legolist.di

import com.example.legolist.details.data.mapper.MinifigsResponseToEntityMapper
import com.example.legolist.details.data.repository.FilterPreferencesRepository
import com.example.legolist.details.data.repository.SetsRepository
import com.example.legolist.details.domain.interactor.SetsInteractor
import com.example.legolist.details.domain.interactor.SetsInteractorImpl
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module

val repositoryModule = module {
    // FilterPreferencesRepository
    single { FilterPreferencesRepository(androidContext()) }

    // Sets Repository
    single { SetsRepository(get(), get()) }
    factory { MinifigsResponseToEntityMapper() }
    single<SetsInteractor> { SetsInteractorImpl(get(), get()) }

//    // Favorites Repository
//    single { FavoritesRepository(get()) }
}