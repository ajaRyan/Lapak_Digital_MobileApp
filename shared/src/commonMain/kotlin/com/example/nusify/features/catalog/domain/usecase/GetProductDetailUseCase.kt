package com.example.nusify.features.catalog.domain.usecase

import com.example.nusify.core.common.result.NetworkResult
import com.example.nusify.features.catalog.domain.model.Product
import com.example.nusify.features.catalog.domain.repository.CatalogRepository

class GetProductDetailUseCase(
    private val repository: CatalogRepository
) {
    suspend operator fun invoke(id: Long): NetworkResult<Product> {
        return repository.getProductDetail(id)
    }
}
