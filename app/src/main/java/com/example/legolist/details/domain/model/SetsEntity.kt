package com.example.legolist.details.domain.model

data class SetsEntity (
    val id: String,
    val idName: String,
    val type: String,
    val countDetails: String,
    val imageUrl: String?,
    val isFavorite: Boolean = false
) {

}