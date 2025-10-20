package com.example.legolist.di

import com.example.legolist.Details
import com.example.legolist.DetailsPackage.DetailsViewModel
import com.example.legolist.navigation.Route
import com.example.legolist.navigation.TopLevelBackStack
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val mainModule = module {
    single { TopLevelBackStack<Route>(Details) }

    viewModel { DetailsViewModel(get(), get()) }
}