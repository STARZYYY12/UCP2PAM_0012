package com.example.ternakku.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ternakku.di.LocalAppContainer
import com.example.ternakku.presentation.auth.LoginScreen
import com.example.ternakku.presentation.dashboard.DashboardScreen
import com.example.ternakku.presentation.detail.DetailScreen
import com.example.ternakku.presentation.form.AddKatalogScreen
import com.example.ternakku.presentation.form.EditKatalogScreen
import com.example.ternakku.presentation.katalog.KatalogScreen
import com.example.ternakku.presentation.profile.ProfileScreen

@Composable
fun AppNavHost(
    navController: NavHostController = rememberNavController()
) {
    val container = LocalAppContainer.current

    LaunchedEffect(Unit) {
        container.sessionManager.sessionExpired.collect {
            navController.navigate(Routes.LOGIN) {
                popUpTo(0) { inclusive = true }
            }
        }
    }

    NavHost(navController = navController, startDestination = Routes.SPLASH) {
        composable(Routes.SPLASH) {
            SplashScreen { loggedIn ->
                navController.navigate(if (loggedIn) Routes.DASHBOARD else Routes.LOGIN) {
                    popUpTo(Routes.SPLASH) { inclusive = true }
                }
            }
        }

        composable(Routes.LOGIN) {
            LoginScreen(
                onLoginSuccess = {
                    navController.navigate(Routes.DASHBOARD) {
                        popUpTo(Routes.LOGIN) { inclusive = true }
                    }
                }
            )
        }

        composable(Routes.DASHBOARD) {
            DashboardScreen(
                onManageCatalog = { navController.navigate(Routes.KATALOG) },
                onProfile = { navController.navigate(Routes.PROFILE) },
                onItemClick = { id -> navController.navigate(Routes.detail(id)) }
            )
        }

        composable(Routes.KATALOG) {
            KatalogScreen(
                onItemClick = { id -> navController.navigate(Routes.detail(id)) },
                onAdd = { navController.navigate(Routes.TAMBAH) },
                onProfile = { navController.navigate(Routes.PROFILE) }
            )
        }

        composable(
            route = Routes.DETAIL,
            arguments = listOf(navArgument(Routes.DETAIL_ARG) { type = NavType.IntType })
        ) { backStackEntry ->
            val id = backStackEntry.arguments?.getInt(Routes.DETAIL_ARG) ?: 0
            DetailScreen(
                id = id,
                onBack = { navController.popBackStack() },
                onEdit = { navController.navigate(Routes.edit(id)) }
            )
        }

        composable(Routes.TAMBAH) {
            AddKatalogScreen(onBack = { navController.popBackStack() })
        }

        composable(
            route = Routes.EDIT,
            arguments = listOf(navArgument(Routes.EDIT_ARG) { type = NavType.IntType })
        ) { backStackEntry ->
            val id = backStackEntry.arguments?.getInt(Routes.EDIT_ARG) ?: 0
            EditKatalogScreen(
                id = id,
                onBack = { navController.popBackStack() }
            )
        }

        composable(Routes.PROFILE) {
            ProfileScreen(
                onBack = { navController.popBackStack() },
                onLoggedOut = {
                    navController.navigate(Routes.LOGIN) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }
    }
}
