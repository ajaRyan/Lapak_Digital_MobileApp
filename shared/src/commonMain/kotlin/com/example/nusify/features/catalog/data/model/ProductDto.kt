package com.example.nusify.features.catalog.data.model

import com.example.nusify.features.catalog.domain.model.Product
import kotlinx.serialization.Serializable

@Serializable
data class ProductDto(
    val id: Long,
    val title: String,
    val price: Double,
    val description: String,
    val category: String,
    val image: String? = null,
    val rating: RatingDto? = null
) {
    fun toDomain(): Product {
        return Product(
            id = id,
            title = title,
            price = price,
            description = description,
            category = category,
            imageUrl = image ?: "",
            rating = rating?.rate ?: 0.0,
            reviewCount = rating?.count ?: 0
        )
    }
}

@Serializable
data class RatingDto(
    val rate: Double = 0.0,
    val count: Int = 0
)
