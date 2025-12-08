package com.example.legolist.DetailsPackage.database.db

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.legolist.DetailsPackage.Dao.DetailsDao
import com.example.legolist.DetailsPackage.database.DetailsDBEntity

@Database(entities = [DetailsDBEntity::class], version = 1)
abstract class DetailsDatabase : RoomDatabase(){
    abstract fun detailsDao(): DetailsDao
}