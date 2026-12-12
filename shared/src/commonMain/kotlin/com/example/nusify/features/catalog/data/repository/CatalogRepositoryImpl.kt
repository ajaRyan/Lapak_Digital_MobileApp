package com.example.nusify.features.catalog.data.repository

import com.example.nusify.core.common.dispatcher.AppDispatchers
import com.example.nusify.core.common.result.NetworkResult
import com.example.nusify.features.catalog.data.remote.CatalogRemoteDataSource
import com.example.nusify.features.catalog.domain.model.Product
import com.example.nusify.features.catalog.domain.repository.CatalogRepository
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

class CatalogRepositoryImpl(
    private val remoteDataSource: CatalogRemoteDataSource,
    private val dispatchers: AppDispatchers
) : CatalogRepository {

    private val cacheMutex = Mutex()
    private val inMemoryCache = mutableMapOf<Long, Product>()

    override suspend fun getProducts(category: String?): NetworkResult<List<Product>> = withContext(dispatchers.io) {
        when (val result = remoteDataSource.fetchProducts(category)) {
            is NetworkResult.Success -> {
                val domainList = result.data.map { it.toDomain() }
                cacheMutex.withLock {
                    domainList.forEach { inMemoryCache[it.id] = it }
                }
                NetworkResult.Success(domainList)
            }
            is NetworkResult.Error -> result
            is NetworkResult.Loading -> NetworkResult.Loading
        }
    }

    override suspend fun getProductDetail(id: Long): NetworkResult<Product> = withContext(dispatchers.io) {
        val cached = cacheMutex.withLock { inMemoryCache[id] }
        if (cached != null) {
            return@withContext NetworkResult.Success(cached)
        }
        when (val result = remoteDataSource.fetchProductDetail(id)) {
            is NetworkResult.Success -> {
                val domain = result.data.toDomain()
                cacheMutex.withLock { inMemoryCache[domain.id] = domain }
                NetworkResult.Success(domain)
            }
            is NetworkResult.Error -> result
            is NetworkResult.Loading -> NetworkResult.Loading
        }
    }

    override suspend fun getCategories(): NetworkResult<List<String>> = withContext(dispatchers.io) {
        remoteDataSource.fetchCategories()
    }
}
