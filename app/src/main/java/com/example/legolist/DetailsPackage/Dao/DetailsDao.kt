package com.example.legolist.DetailsPackage.Dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.example.legolist.DetailsPackage.database.DetailsDBEntity

@Dao
interface DetailsDao {

    @Query("SELECT * FROM Detailsdbentity")
    suspend fun getAll(): List<DetailsDBEntity>

    @Insert
    suspend fun insert(driverDBEntity: DetailsDBEntity)

    @Query("DELETE FROM Detailsdbentity WHERE name = :idName")
    suspend fun deleteByIdName(idName: String)

    @Query("SELECT * FROM Detailsdbentity WHERE name = :idName")
    suspend fun getByIdName(idName: String): DetailsDBEntity?

}