package com.example.nusify.di

import com.example.nusify.features.catalog.data.remote.CatalogRemoteDataSource
import com.example.nusify.features.catalog.data.repository.CatalogRepositoryImpl
import com.example.nusify.features.catalog.domain.repository.CatalogRepository
import com.example.nusify.features.catalog.domain.usecase.GetCategoriesUseCase
import com.example.nusify.features.catalog.domain.usecase.GetProductDetailUseCase
import com.example.nusify.features.catalog.domain.usecase.GetProductsUseCase
import com.example.nusify.features.catalog.presentation.CatalogViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val featureCatalogModule = module {
    single { CatalogRemoteDataSource(get()) }
    single<CatalogRepository> { CatalogRepositoryImpl(get(), get()) }
    factory { GetProductsUseCase(get()) }
    factory { GetProductDetailUseCase(get()) }
    factory { GetCategoriesUseCase(get()) }
    viewModel { CatalogViewModel(get(), get()) }
}
