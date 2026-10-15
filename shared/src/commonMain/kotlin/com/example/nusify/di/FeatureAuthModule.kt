package com.example.nusify.di

import com.example.nusify.features.auth.data.remote.AuthRemoteDataSource
import com.example.nusify.features.auth.data.repository.AuthRepositoryImpl
import com.example.nusify.features.auth.domain.repository.AuthRepository
import com.example.nusify.features.auth.domain.usecase.GetCurrentSessionUseCase
import com.example.nusify.features.auth.domain.usecase.LoginWithGoogleUseCase
import com.example.nusify.features.auth.domain.usecase.LogoutUseCase
import com.example.nusify.features.auth.presentation.AuthViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val featureAuthModule = module {
    single { AuthRemoteDataSource(get()) }
    single<AuthRepository> { AuthRepositoryImpl(get(), get(), get(), get()) }
    factory { LoginWithGoogleUseCase(get()) }
    factory { LogoutUseCase(get()) }
    factory { GetCurrentSessionUseCase(get()) }
    viewModel { AuthViewModel(get(), get(), get(), get()) }
}
