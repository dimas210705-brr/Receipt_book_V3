package com.example.recipebook

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.recipebook.ui.screen.FavouritesScreen
import com.example.recipebook.ui.screen.RecipeDetailScreen
import com.example.recipebook.ui.screen.SearchScreen
import com.example.recipebook.ui.viewmodel.RecipeBookViewModel

sealed class Screen(val route: String) {
    data object Search : Screen("search")
    data object Favourites : Screen("favourites")
    data object Detail : Screen("detail/{mealId}") {
        fun createRoute(mealId: Int): String = "detail/$mealId"
    }
}

@Composable
fun RecipeBookApp() {
    val viewModel: RecipeBookViewModel = hiltViewModel()
    val navController: NavHostController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = Screen.Search.route
    ) {
        composable(route = Screen.Search.route) {
            SearchScreen(
                uiState = viewModel.uiState,
                onSearchChange = viewModel::updateSearchQuery,
                onSearch = viewModel::searchMeals,
                onMealClick = { meal ->
                    navController.navigate(Screen.Detail.createRoute(meal.id))
                },
                onNavigateToFavourites = { navController.navigate(Screen.Favourites.route) },
                onToggleFavourite = viewModel::toggleFavourite
            )
        }

        composable(
            route = Screen.Detail.route,
            arguments = listOf(
                navArgument("mealId") { type = NavType.IntType }
            )
        ) { backStackEntry ->
            val mealId = backStackEntry.arguments?.getInt("mealId")

            if (mealId != null) {
                LaunchedEffect(mealId) {
                    viewModel.loadRecipe(mealId)
                }
            }

            RecipeDetailScreen(
                uiState = viewModel.uiState,
                onBackClick = {
                    viewModel.clearSelection()
                    navController.popBackStack()
                },
                onRetry = viewModel::retryLoadRecipe,
                onToggleFavourite = {
                    mealId?.let { viewModel.toggleFavourite(it) }
                }
            )
        }

        composable(route = Screen.Favourites.route) {
            FavouritesScreen(
                uiState = viewModel.uiState,
                onMealClick = { meal ->
                    navController.navigate(Screen.Detail.createRoute(meal.id))
                },
                onToggleFavourite = viewModel::toggleFavourite,
                onNavigateBack = { navController.popBackStack() }
            )
        }
    }
}
