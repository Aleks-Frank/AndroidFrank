package com.example.legolist.di

import com.example.legolist.DetailsPackage.DetailsViewModel
import com.example.legolist.DetailsPackage.viewModel.SetsListViewModel
import com.example.legolist.details.data.mapper.MinifigsResponseToEntityMapper
import com.example.legolist.details.data.model.SetsApi
import com.example.legolist.details.data.repository.SetsRepository
import com.example.legolist.details.domain.interactor.SetsInteractor
import com.example.legolist.details.domain.interactor.SetsInteractorImpl
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module
import retrofit2.Retrofit

val setsModule = module {
    viewModel { DetailsViewModel(get(), get()) }
    viewModel { SetsListViewModel(get(), get(), get()) }

    single {get<Retrofit>().create(SetsApi::class.java)}

    factory { MinifigsResponseToEntityMapper() }
    single { SetsRepository(get(), get()) }

    single<SetsInteractor> { SetsInteractorImpl(get(), get()) }

}