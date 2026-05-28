package com.example.inspirationrecorder.ui.navigation

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.inspirationrecorder.ui.screens.*
import com.example.inspirationrecorder.viewmodel.InspirationViewModel

object Routes {
    const val HOME = "home"
    const val ADD = "add"
    const val DETAIL = "detail/{id}"
    const val REVIEW = "review"
    const val STATS = "stats"

    fun detail(id: Long) = "detail/$id"
}

@Composable
fun NavGraph(
    navController: NavHostController,
    viewModel: InspirationViewModel = viewModel()
) {
    NavHost(
        navController = navController,
        startDestination = Routes.HOME
    ) {
        composable(Routes.HOME) {
            HomeScreen(
                viewModel = viewModel,
                onNavigateToAdd = { navController.navigate(Routes.ADD) },
                onNavigateToDetail = { id -> navController.navigate(Routes.detail(id)) },
                onNavigateToReview = { navController.navigate(Routes.REVIEW) },
                onNavigateToStats = { navController.navigate(Routes.STATS) }
            )
        }

        composable(Routes.ADD) {
            AddInspirationScreen(
                viewModel = viewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(
            route = Routes.DETAIL,
            arguments = listOf(navArgument("id") { type = NavType.LongType })
        ) { backStackEntry ->
            val id = backStackEntry.arguments?.getLong("id") ?: 0L
            DetailScreen(
                inspirationId = id,
                viewModel = viewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(Routes.REVIEW) {
            ReviewScreen(
                viewModel = viewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(Routes.STATS) {
            StatsScreen(
                viewModel = viewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }
    }
}
