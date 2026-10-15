package com.example.nusify.features.catalog.domain.model

data class Product(
    val id: Long,
    val title: String,
    val price: Double,
    val description: String,
    val category: String,
    val imageUrl: String,
    val rating: Double,
    val reviewCount: Int
)
