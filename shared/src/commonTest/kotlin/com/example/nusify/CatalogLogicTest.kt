package com.example.nusify

import com.example.nusify.core.common.dispatcher.AppDispatchers
import com.example.nusify.core.common.result.NetworkResult
import com.example.nusify.features.catalog.data.local.StaticSubscriptionDataSource
import com.example.nusify.features.catalog.data.remote.CatalogRemoteDataSource
import com.example.nusify.features.catalog.data.repository.CatalogRepositoryImpl
import com.example.nusify.features.catalog.domain.model.Product
import com.example.nusify.features.catalog.presentation.CatalogUiEffect
import com.example.nusify.features.catalog.presentation.CatalogUiIntent
import com.example.nusify.features.catalog.presentation.CatalogUiState
import com.example.nusify.features.catalog.presentation.CatalogViewModel
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.engine.mock.respondError
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import io.ktor.serialization.kotlinx.json.json
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlinx.serialization.json.Json
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class CatalogLogicTest {

    @Test
    fun calculatePriceFor_appliesTieredDurationDiscountsCorrectly() {
        val basicPlan = StaticSubscriptionDataSource.subscriptionPlans.first()

        val oneMonth = CatalogUiState(selectedDurationMonths = 1).calculatePriceFor(basicPlan)
        assertEquals(500_000.0, oneMonth.basePrice)
        assertEquals(0.0, oneMonth.discountPercent)
        assertEquals(500_000.0, oneMonth.finalPrice)

        val threeMonths = CatalogUiState(selectedDurationMonths = 3).calculatePriceFor(basicPlan)
        assertEquals(1_500_000.0, threeMonths.basePrice)
        assertEquals(5.0, threeMonths.discountPercent)
        assertEquals(75_000.0, threeMonths.discountAmount)
        assertEquals(1_425_000.0, threeMonths.finalPrice)

        val twelveMonths = CatalogUiState(selectedDurationMonths = 12).calculatePriceFor(basicPlan)
        assertEquals(6_000_000.0, twelveMonths.basePrice)
        assertEquals(20.0, twelveMonths.discountPercent)
        assertEquals(4_800_000.0, twelveMonths.finalPrice)
    }

    @Test
    fun catalogRepository_fetchesRemoteAndUsesCacheForDetail() = runTest {
        val testDispatcher = UnconfinedTestDispatcher(testScheduler)
        Dispatchers.setMain(testDispatcher)
        try {
            var httpCalls = 0
            val client = HttpClient(MockEngine { request ->
                httpCalls++
                val url = request.url.encodedPath
                when {
                    url.endsWith("products/categories") -> respond(
                        content = """["electronics","books"]""",
                        status = HttpStatusCode.OK,
                        headers = headersOf(HttpHeaders.ContentType, ContentType.Application.Json.toString())
                    )
                    url.endsWith("products") -> respond(
                        content = """[{"id":99,"title":"Cloud Hosting","price":49.5,"description":"SSD Cloud","category":"electronics","rating":{"rate":4.8,"count":15}}]""",
                        status = HttpStatusCode.OK,
                        headers = headersOf(HttpHeaders.ContentType, ContentType.Application.Json.toString())
                    )
                    else -> respondError(HttpStatusCode.NotFound)
                }
            }) {
                install(ContentNegotiation) {
                    json(Json { ignoreUnknownKeys = true })
                }
            }

            val repo = CatalogRepositoryImpl(
                remoteDataSource = CatalogRemoteDataSource(client),
                dispatchers = AppDispatchers(io = testDispatcher, default = testDispatcher, main = testDispatcher)
            )

            val productsResult = repo.getProducts()
            val products = assertIs<NetworkResult.Success<List<Product>>>(productsResult).data
            assertEquals(1, products.size)
            assertEquals("Cloud Hosting", products.first().title)
            assertEquals(4.8, products.first().rating)

            // Second detail lookup should hit in-memory cache without another HTTP call
            val callsBeforeDetail = httpCalls
            val detail = assertIs<NetworkResult.Success<*>>(repo.getProductDetail(99L))
            assertEquals(callsBeforeDetail, httpCalls)
            assertNotNull(detail.getOrNull())

            val categories = repo.getCategories().getOrNull().orEmpty()
            assertEquals(listOf("All", "electronics", "books"), categories)
        } finally {
            Dispatchers.resetMain()
        }
    }

    @Test
    fun catalogViewModel_loadsStaticPlansUpdatesDurationAndEmitsCheckoutEffect() = runTest {
        val testDispatcher = UnconfinedTestDispatcher(testScheduler)
        Dispatchers.setMain(testDispatcher)
        try {
            val viewModel = CatalogViewModel()
            val initialState = viewModel.uiState.value
            assertTrue(initialState.subscriptionPlans.isNotEmpty())
            assertTrue(initialState.platformFeatures.isNotEmpty())
            assertEquals(1, initialState.selectedDurationMonths)

            viewModel.handleIntent(CatalogUiIntent.SelectDuration(6))
            assertEquals(6, viewModel.uiState.value.selectedDurationMonths)

            viewModel.handleIntent(CatalogUiIntent.OrderPlan("plan-ecom-uuid", 6))
            val effect = viewModel.effects.first()
            assertEquals(CatalogUiEffect.NavigateToCheckout("plan-ecom-uuid", 6), effect)
        } finally {
            Dispatchers.resetMain()
        }
    }
}
