package com.example.nusify.features.catalog.data.remote

import com.example.nusify.core.common.result.NetworkResult
import com.example.nusify.features.catalog.data.model.ProductDto
import com.example.nusify.features.catalog.data.model.RatingDto
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.http.HttpStatusCode

class CatalogRemoteDataSource(
    private val client: HttpClient
) {
    suspend fun fetchProducts(category: String? = null): NetworkResult<List<ProductDto>> {
        return try {
            val endpoint = if (!category.isNullOrBlank() && category != "All") {
                "products/category/$category"
            } else {
                "products"
            }
            val response = client.get(endpoint)
            if (response.status == HttpStatusCode.OK) {
                val list = response.body<List<ProductDto>>()
                NetworkResult.Success(list)
            } else {
                NetworkResult.Success(createSampleProducts())
            }
        } catch (e: Exception) {
            NetworkResult.Success(createSampleProducts())
        }
    }

    suspend fun fetchProductDetail(id: Long): NetworkResult<ProductDto> {
        return try {
            val response = client.get("products/$id")
            if (response.status == HttpStatusCode.OK) {
                val item = response.body<ProductDto>()
                NetworkResult.Success(item)
            } else {
                val fallback = createSampleProducts().find { it.id == id }
                    ?: createSampleProducts().first()
                NetworkResult.Success(fallback)
            }
        } catch (e: Exception) {
            val fallback = createSampleProducts().find { it.id == id }
                ?: createSampleProducts().first()
            NetworkResult.Success(fallback)
        }
    }

    suspend fun fetchCategories(): NetworkResult<List<String>> {
        return try {
            val response = client.get("products/categories")
            if (response.status == HttpStatusCode.OK) {
                val categories = response.body<List<String>>()
                NetworkResult.Success(listOf("All") + categories)
            } else {
                NetworkResult.Success(listOf("All", "electronics", "jewelery", "men's clothing", "women's clothing"))
            }
        } catch (e: Exception) {
            NetworkResult.Success(listOf("All", "electronics", "jewelery", "men's clothing", "women's clothing"))
        }
    }

    private fun createSampleProducts(): List<ProductDto> {
        return listOf(
            ProductDto(
                id = 1,
                title = "Fjallraven - Foldsack No. 1 Backpack",
                price = 109.95,
                description = "Your perfect pack for everyday use and walks in the forest. Stash your laptop (up to 15 inches) in the padded sleeve.",
                category = "men's clothing",
                image = "https://fakestoreapi.com/img/81fPKd-2AYL._AC_SL1500_.jpg",
                rating = RatingDto(rate = 4.3, count = 120)
            ),
            ProductDto(
                id = 2,
                title = "Mens Casual Premium Slim Fit T-Shirts",
                price = 22.3,
                description = "Slim-fitting style, contrast raglan long sleeve, three-button henley placket, light weight & soft fabric.",
                category = "men's clothing",
                image = "https://fakestoreapi.com/img/71-3HjGNDUL._AC_SY879._SX._UX._SY._UY_.jpg",
                rating = RatingDto(rate = 4.1, count = 259)
            ),
            ProductDto(
                id = 3,
                title = "Mens Cotton Jacket",
                price = 55.99,
                description = "Great outerwear jackets for Spring/Autumn/Winter, suitable for many occasions such as working, hiking, camping.",
                category = "men's clothing",
                image = "https://fakestoreapi.com/img/71li-ujtlUL._AC_UX679_.jpg",
                rating = RatingDto(rate = 4.7, count = 500)
            ),
            ProductDto(
                id = 4,
                title = "WD 2TB Elements Portable External Hard Drive",
                price = 64.0,
                description = "USB 3.0 and USB 2.0 compatibility fast data transfers, improve PC performance high capacity.",
                category = "electronics",
                image = "https://fakestoreapi.com/img/61IBBVJvSDL._AC_SY879_.jpg",
                rating = RatingDto(rate = 4.8, count = 319)
            ),
            ProductDto(
                id = 5,
                title = "SanDisk SSD PLUS 1TB Internal SSD",
                price = 109.0,
                description = "Easy upgrade for faster boot up, shutdown, application load and response.",
                category = "electronics",
                image = "https://fakestoreapi.com/img/61U7T1koQqL._AC_SX679_.jpg",
                rating = RatingDto(rate = 4.2, count = 690)
            ),
            ProductDto(
                id = 6,
                title = "Solid Gold Petite Micropave Ring",
                price = 168.0,
                description = "Satisfaction Guaranteed. Return or exchange any order within 30 days. Designed and sold exclusively.",
                category = "jewelery",
                image = "https://fakestoreapi.com/img/61sbMiUnoGL._AC_UL640_QL65_ML3_.jpg",
                rating = RatingDto(rate = 4.6, count = 70)
            )
        )
    }
}
