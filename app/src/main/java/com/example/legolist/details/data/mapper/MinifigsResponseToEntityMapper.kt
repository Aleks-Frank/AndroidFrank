package com.example.legolist.details.data.mapper

import com.example.legolist.details.data.model.MinifigsListResponse
import com.example.legolist.details.domain.model.SetsEntity

class MinifigsResponseToEntityMapper {
    fun mapResponse(response: MinifigsListResponse): List<SetsEntity> {
        return response.results.map { minifig ->
            SetsEntity(
                id = minifig.setNum,
                idName = minifig.name,
                type = "Minifig",
                countDetails = minifig.numParts.toString(),
                imageUrl = minifig.setImgUrl
            )
        }
    }
}