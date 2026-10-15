package com.example.nusify.features.catalog.domain.usecase

import com.example.nusify.core.common.result.NetworkResult
import com.example.nusify.features.catalog.domain.model.Product
import com.example.nusify.features.catalog.domain.repository.CatalogRepository

class GetProductsUseCase(
    private val repository: CatalogRepository
) {
    suspend operator fun invoke(category: String? = null): NetworkResult<List<Product>> {
        return repository.getProducts(category)
    }
}
