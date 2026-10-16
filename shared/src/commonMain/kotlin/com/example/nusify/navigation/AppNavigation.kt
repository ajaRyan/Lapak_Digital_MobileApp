package com.example.nusify.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.nusify.features.auth.presentation.AuthUiIntent
import com.example.nusify.features.auth.presentation.AuthViewModel
import com.example.nusify.features.auth.presentation.LoginScreen
import com.example.nusify.features.catalog.domain.usecase.GetProductDetailUseCase
import com.example.nusify.features.catalog.presentation.CatalogDetailScreen
import com.example.nusify.features.catalog.presentation.CatalogViewModel
import com.example.nusify.features.catalog.presentation.MainScreen
import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinViewModel

object AppRoutes {
    const val LOGIN = "login"
    const val MAIN = "main"
    const val DETAIL = "detail/{productId}"

    fun detail(id: Long): String = "detail/$id"
}

@Composable
fun AppNavigation(
    modifier: Modifier = Modifier
) {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = AppRoutes.LOGIN,
        modifier = modifier
    ) {
        composable(AppRoutes.LOGIN) {
            val authViewModel = koinViewModel<AuthViewModel>()
            LoginScreen(
                viewModel = authViewModel,
                onNavigateToMain = {
                    navController.navigate(AppRoutes.MAIN) {
                        popUpTo(AppRoutes.LOGIN) { inclusive = true }
                    }
                }
            )
        }

        composable(AppRoutes.MAIN) {
            val catalogViewModel = koinViewModel<CatalogViewModel>()
            val authViewModel = koinViewModel<AuthViewModel>()
            MainScreen(
                viewModel = catalogViewModel,
                onNavigateToCheckout = { planId, durationMonths ->
                    // Akan dinavigasikan ke Checkout / Domain Setup
                },
                onLogoutClick = {
                    authViewModel.handleIntent(AuthUiIntent.SignOut)
                    navController.navigate(AppRoutes.LOGIN) {
                        popUpTo(AppRoutes.MAIN) { inclusive = true }
                    }
                }
            )
        }

        composable(
            route = AppRoutes.DETAIL,
            arguments = listOf(navArgument("productId") { type = NavType.LongType })
        ) { backStackEntry ->
            val productId = backStackEntry.arguments?.getLong("productId") ?: 0L
            val getProductDetailUseCase = koinInject<GetProductDetailUseCase>()
            CatalogDetailScreen(
                productId = productId,
                getProductDetailUseCase = getProductDetailUseCase,
                onBackClick = { navController.popBackStack() }
            )
        }
    }
}
