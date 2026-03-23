package com.example.recipebook

import androidx.compose.material3.Text
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.recipebook.models.Meal
import com.example.recipebook.ui.screen.SearchScreen
import com.example.recipebook.ui.viewmodel.RecipeBookUiState
import org.junit.Rule
import org.junit.Test

class NavigationIntegrationTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun selectingMealFromSearch_navigatesToDetailScreen() {
        val meals = listOf(
            Meal(id = 1, title = "Test Pasta", image = "")
        )

        composeTestRule.setContent {
            val navController = rememberNavController()

            NavHost(navController = navController, startDestination = "search") {
                composable("search") {
                    SearchScreen(
                        uiState = RecipeBookUiState(searchResults = meals),
                        onSearchChange = {},
                        onSearch = {},
                        onMealClick = { meal ->
                            navController.navigate("detail/${meal.id}")
                        },
                        onNavigateToFavourites = {},
                        onToggleFavourite = {}
                    )
                }
                composable(
                    route = "detail/{mealId}",
                    arguments = listOf(navArgument("mealId") { type = NavType.IntType })
                ) { entry ->
                    val mealId = entry.arguments?.getInt("mealId")
                    Text("Detail screen for meal $mealId")
                }
            }
        }

        composeTestRule.onNodeWithText("Test Pasta").performClick()
        composeTestRule.onNodeWithText("Detail screen for meal 1").assertIsDisplayed()
    }
}
