package com.example.legolist.di

import com.example.legolist.details.data.mapper.MinifigsResponseToEntityMapper
//import com.example.legolist.details.data.repository.FilterPreferencesRepository
import com.example.legolist.details.data.repository.SetsRepository
import com.example.legolist.details.domain.interactor.SetsInteractorImpl
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module

val repositoryModule = module {
    single { SetsRepository(get(), get(), get(), get()) }
    factory { MinifigsResponseToEntityMapper() }
    single<SetsInteractorImpl> { SetsInteractorImpl(get()) }
}