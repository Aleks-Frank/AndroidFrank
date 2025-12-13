package com.example.legolist.DetailsPackage.model

import kotlinx.serialization.Serializable

@Serializable
data class DetailsUiModel(
    val id: String,
    val idName: String,
    val type: String,
    val countDetails: String,
    val imageUrl: String?,
    val isFavorite: Boolean = false,
)