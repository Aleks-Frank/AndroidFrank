package com.example.legolist.di

import com.example.legolist.DetailsPackage.DetailsViewModel
//import com.example.legolist.DetailsPackage.model.FilterViewModel
import com.example.legolist.DetailsPackage.viewModel.DetailsSettingsViewModel
import com.example.legolist.DetailsPackage.viewModel.SetsListViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val viewModelModule = module {
    viewModel { SetsListViewModel(get(), get()) }
    viewModel { DetailsViewModel(get(), get(), get()) }
    viewModel { DetailsSettingsViewModel(get(), get()) }
}