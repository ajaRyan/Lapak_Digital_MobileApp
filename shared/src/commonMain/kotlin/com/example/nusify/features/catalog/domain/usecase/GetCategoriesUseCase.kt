package com.example.nusify.features.catalog.domain.usecase

import com.example.nusify.core.common.result.NetworkResult
import com.example.nusify.features.catalog.domain.repository.CatalogRepository

class GetCategoriesUseCase(
    private val repository: CatalogRepository
) {
    suspend operator fun invoke(): NetworkResult<List<String>> {
        return repository.getCategories()
    }
}
