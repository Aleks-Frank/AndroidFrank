package com.example.legolist.details.data.model

import androidx.annotation.Keep
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class MinifigsListResponse(
    @SerialName("count") val count: Int,
    @SerialName("next") val next: String?,
    @SerialName("previous") val previous: String?,
    @SerialName("results") val results: List<MinifigResponse>
)

@Serializable
data class MinifigResponse(
    @SerialName("set_num") val setNum: String,
    @SerialName("name") val name: String,
    @SerialName("num_parts") val numParts: Int,
    @SerialName("set_img_url") val setImgUrl: String?,
    @SerialName("set_url") val setUrl: String,
    @SerialName("last_modified_dt") val lastModified: String
)