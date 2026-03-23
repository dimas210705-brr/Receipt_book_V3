package com.example.recipebook.ui.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.recipebook.api.MealRepository
import com.example.recipebook.data.local.FavouriteRepository
import com.example.recipebook.models.Meal
import com.example.recipebook.models.Recipe
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import javax.inject.Inject

private const val SEARCH_DEBOUNCE_MS = 500L

data class RecipeBookUiState(
    val query: String = "",
    val searchResults: List<Meal> = emptyList(),
    val isSearchLoading: Boolean = false,
    val searchError: String? = null,
    val hasCompletedSearch: Boolean = false,

    val selectedRecipe: Recipe? = null,
    val isRecipeLoading: Boolean = false,
    val recipeError: String? = null,

    val favourites: List<Meal> = emptyList()
)

@HiltViewModel
class RecipeBookViewModel @Inject constructor(
    private val mealRepository: MealRepository,
    private val favouriteRepository: FavouriteRepository
) : ViewModel() {

    var uiState by mutableStateOf(RecipeBookUiState())
        private set

    private var searchJob: Job? = null
    private var recipeJob: Job? = null
    private var currentRecipeId: Int? = null

    init {
        observeFavourites()
    }

    private fun observeFavourites() {
        viewModelScope.launch {
            favouriteRepository.observeFavourites().collect { meals ->
                uiState = uiState.copy(favourites = meals)
            }
        }
    }

    fun updateSearchQuery(query: String) {
        searchJob?.cancel()
        if (query.isBlank()) {
            uiState = uiState.copy(
                query = query,
                searchResults = emptyList(),
                isSearchLoading = false,
                searchError = null,
                hasCompletedSearch = false
            )
            return
        }

        uiState = uiState.copy(query = query)
        searchJob = viewModelScope.launch {
            delay(SEARCH_DEBOUNCE_MS)
            executeSearch()
        }
    }

    fun searchMeals() {
        searchJob?.cancel()
        executeSearch()
    }

    private fun executeSearch() {
        val query = uiState.query.trim()
        if (query.isBlank()) {
            uiState = uiState.copy(
                searchError = "Введите поисковый запрос",
                hasCompletedSearch = false
            )
            return
        }

        uiState = uiState.copy(
            isSearchLoading = true,
            searchError = null,
            searchResults = emptyList(),
            hasCompletedSearch = false
        )

        searchJob = viewModelScope.launch {
            try {
                val results = mealRepository.searchMeals(query)
                uiState = uiState.copy(
                    isSearchLoading = false,
                    searchResults = results,
                    hasCompletedSearch = true
                )
            } catch (_: CancellationException) {
            } catch (e: Exception) {
                uiState = uiState.copy(
                    isSearchLoading = false,
                    searchError = "Не удалось выполнить поиск. Проверьте подключение и повторите попытку.",
                    hasCompletedSearch = false
                )
            }
        }
    }

    fun loadRecipe(mealId: Int) {
        currentRecipeId = mealId
        recipeJob?.cancel()
        uiState = uiState.copy(
            selectedRecipe = null,
            isRecipeLoading = true,
            recipeError = null
        )

        recipeJob = viewModelScope.launch {
            try {
                val recipe = mealRepository.getRecipe(mealId)
                if (mealId != currentRecipeId) return@launch
                uiState = uiState.copy(
                    selectedRecipe = recipe,
                    isRecipeLoading = false
                )
            } catch (_: CancellationException) {
            } catch (e: Exception) {
                if (mealId != currentRecipeId) return@launch
                uiState = uiState.copy(
                    isRecipeLoading = false,
                    recipeError = "Не удалось загрузить рецепт. Повторите попытку позже."
                )
            }
        }
    }

    fun retryLoadRecipe() {
        currentRecipeId?.let(::loadRecipe)
    }

    fun toggleFavourite(mealId: Int) {
        viewModelScope.launch {
            val isCurrentlyFavourite = uiState.favourites.any { it.id == mealId }
            if (isCurrentlyFavourite) {
                favouriteRepository.removeFromFavourites(mealId)
            } else {
                val meal = findMealById(mealId) ?: return@launch
                favouriteRepository.addToFavourites(meal)
            }
        }
    }

    fun clearSelection() {
        currentRecipeId = null
        recipeJob?.cancel()
        uiState = uiState.copy(
            selectedRecipe = null,
            recipeError = null
        )
    }

    private fun findMealById(mealId: Int): Meal? {
        uiState.searchResults.find { it.id == mealId }?.let { return it }

        val recipe = uiState.selectedRecipe
        if (recipe != null && recipe.id == mealId) {
            return Meal(id = recipe.id, title = recipe.title, image = recipe.image)
        }

        return null
    }
}
