package com.example.recipebook

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.example.recipebook.models.Recipe
import com.example.recipebook.ui.screen.RecipeDetailScreen
import com.example.recipebook.ui.viewmodel.RecipeBookUiState
import org.junit.Rule
import org.junit.Test

class RecipeDetailRetryIntegrationTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun retryFromError_showsRecipeContent() {
        var state by mutableStateOf(
            RecipeBookUiState(
                recipeError = "Не удалось загрузить рецепт. Повторите попытку позже.",
                isRecipeLoading = false
            )
        )

        composeTestRule.setContent {
            RecipeDetailScreen(
                uiState = state,
                onBackClick = {},
                onRetry = {
                    state = state.copy(
                        recipeError = null,
                        selectedRecipe = Recipe(
                            id = 1,
                            title = "Loaded Recipe",
                            image = "",
                            readyInMinutes = 30,
                            summary = "Tasty dish",
                            cuisines = emptyList(),
                            ingredients = emptyList(),
                            instructions = emptyList()
                        )
                    )
                },
                onToggleFavourite = {}
            )
        }

        composeTestRule
            .onNodeWithText("Не удалось загрузить рецепт. Повторите попытку позже.")
            .assertIsDisplayed()

        composeTestRule
            .onNodeWithText("Повторить")
            .performClick()

        composeTestRule
            .onNodeWithText("Loaded Recipe")
            .assertIsDisplayed()
    }
}
