package com.example.legolist.DetailsPackage.database

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity
class DetailsDBEntity (
    @PrimaryKey(autoGenerate = true) val idDetail: Long? = null,
    @ColumnInfo(name = "name") val idName: String?,
    @ColumnInfo(name = "type") val type: String?,
    @ColumnInfo(name = "countDetails") val countDetails: String?,
    @ColumnInfo(name = "imageUrl") val imageUrl: String?,
)