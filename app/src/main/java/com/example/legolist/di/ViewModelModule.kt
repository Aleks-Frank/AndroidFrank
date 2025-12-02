package com.example.legolist.di

import com.example.legolist.DetailsPackage.DetailsViewModel
import com.example.legolist.DetailsPackage.model.FilterViewModel
import com.example.legolist.DetailsPackage.viewModel.SetsListViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val viewModelModule = module {
    viewModel { FilterViewModel(get()) }
    viewModel { SetsListViewModel(get(), get(), get()) }
    viewModel { DetailsViewModel(get(), get()) }
//    viewModel { FavoritesViewModel(get()) }
//    viewModel { BadgeCache(get()) }
}