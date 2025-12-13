package com.example.legolist.DetailsPackage

import com.example.legolist.DetailsPackage.model.DetailsUiModel

object MockDate {
    fun getDetailsInfo(): List<DetailsUiModel> = listOf(
        DetailsUiModel(
            id = "1",
            idName = "3001",
            type = "Brick 2 x 4",
            countDetails = "Желтый",
            imageUrl = "https://kuboteka.shop/image/cache/catalog/picture/6046/300124-650x500.jpg"
        ),
        DetailsUiModel(
            id = "2",
            idName = "3460",
            type = "Plate 1 x 8",
            countDetails = "Серый",
            imageUrl = "https://kuboteka.shop/image/cache/catalog/picture/24364/4211425-650x500.jpg"
        ),
        DetailsUiModel(
            id = "3",
            idName = "14769",
            type = "Tile, Round 2 x 2 with Bottom Stud Holder",
            countDetails = "Лаймовый",
            imageUrl = "https://kuboteka.shop/image/cache/catalog/picture/16624/6092766-650x500.jpg"
        ),
        DetailsUiModel(
            id = "4",
            idName = "6091",
            type = "Slope, Curved 2 x 1 x 1 1/3 with Recessed Stud",
            countDetails = "Темно-бирюзовый",
            imageUrl = "https://kuboteka.shop/image/cache/catalog/picture/17453/6213785-650x500.jpg"
        ),
        DetailsUiModel(
            id = "5",
            idName = "78594",
            type = "Panel 2 x 2 x 5 Corner Wall",
            countDetails = "Темно-зеленый",
            imageUrl = "https://kuboteka.shop/image/cache/catalog/picture/122963/78594-650x500.png"
        ),
    )
}