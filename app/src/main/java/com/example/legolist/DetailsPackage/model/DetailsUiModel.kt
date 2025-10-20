package com.example.legolist.DetailsPackage.model

import kotlinx.serialization.Serializable

@Serializable
data class DetailsUiModel(
    val id: String,
    val idName: String,
    val type: String,
    val color: String,
    val imageUrl: String?,
)