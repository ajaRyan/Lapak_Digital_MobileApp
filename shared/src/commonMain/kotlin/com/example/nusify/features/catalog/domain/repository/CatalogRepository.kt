package com.example.nusify.features.catalog.domain.repository

import com.example.nusify.core.common.result.NetworkResult
import com.example.nusify.features.catalog.domain.model.Product

interface CatalogRepository {
    suspend fun getProducts(category: String? = null): NetworkResult<List<Product>>
    suspend fun getProductDetail(id: Long): NetworkResult<Product>
    suspend fun getCategories(): NetworkResult<List<String>>
}
