package com.example.legolist.di

import android.content.Context
import androidx.room.Room
import com.example.legolist.DetailsPackage.database.db.DetailsDatabase
import org.koin.dsl.module

val DBModule = module {
    single { DatabaseBuilder.getInstance(get()) }
}

object DatabaseBuilder{
    fun getInstance(context: Context) =
        buildRoomDB(context)

    private fun buildRoomDB(context: Context) =
        Room.databaseBuilder(
            context.applicationContext,
            DetailsDatabase::class.java,
            "details"
        ).build()

}