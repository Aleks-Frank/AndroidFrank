package com.example.legolist.di

import org.koin.dsl.module

val appModule = module {
    includes(
        mainModule,
        setsModule,
        networkModule,
//        databaseModule,
        repositoryModule,
//        dataStoreModule,
        viewModelModule
    )
}