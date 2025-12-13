package com.example.legolist

import android.app.Application
import com.example.legolist.di.DBModule
import com.example.legolist.di.appModule
import com.example.legolist.di.mainModule
import com.example.legolist.di.networkModule
import com.example.legolist.di.setsModule
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger
import org.koin.core.context.startKoin

class App: Application() {
    override fun onCreate() {
        super.onCreate()
        startKoin {
            androidLogger()
            androidContext(this@App)
            modules(appModule, DBModule)
        }
    }
}