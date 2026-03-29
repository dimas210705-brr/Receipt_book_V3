package com.example.recipebook.vm

import com.example.recipebook.api.AnalyzedInstructionResponse
import com.example.recipebook.api.ExtendedIngredient
import com.example.recipebook.api.MealApi
import com.example.recipebook.api.MealRepository
import com.example.recipebook.api.MealSearchResponse
import com.example.recipebook.api.MealSearchResult
import com.example.recipebook.api.RecipeInformationResponse
import com.example.recipebook.api.StepResponse
import com.example.recipebook.data.local.FavouriteDao
import com.example.recipebook.data.local.FavouriteMealEntity
import com.example.recipebook.data.local.FavouriteRepository
import com.example.recipebook.testutil.MainDispatcherRule
import com.example.recipebook.ui.viewmodel.RecipeBookViewModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.advanceUntilIdle
import org.junit.Assert.assertFalse
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class RecipeBookViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val fakeApi = FakeMealApi()
    private val fakeFavouriteDao = FakeFavouriteDao()

    private fun createViewModel(): RecipeBookViewModel =
        RecipeBookViewModel(
            mealRepository = MealRepository(fakeApi),
            favouriteRepository = FavouriteRepository(fakeFavouriteDao)
        )

    private fun advanceWork() {
        mainDispatcherRule.dispatcher.scheduler.advanceUntilIdle()
    }

    @Test
    fun initialState_hasCorrectDefaults() {
        val vm = createViewModel()
        with(vm.uiState) {
            assertEquals("", query)
            assertTrue(searchResults.isEmpty())
            assertFalse(isSearchLoading)
            assertNull(searchError)
            assertNull(selectedRecipe)
            assertFalse(isRecipeLoading)
            assertNull(recipeError)
            assertTrue(favourites.isEmpty())
        }
    }

    @Test
    fun searchMeals_withBlankQuery_setsSearchError() {
        val vm = createViewModel()
        vm.searchMeals()
        assertNotNull(vm.uiState.searchError)
        assertFalse(vm.uiState.isSearchLoading)
    }

    @Test
    fun searchMeals_success_updatesSearchResults() {
        fakeApi.searchResponse = MealSearchResponse(
            listOf(
                MealSearchResult(id = 1, image = "img1.jpg", title = "Pasta Carbonara"),
                MealSearchResult(id = 2, image = "img2.jpg", title = "Pasta Bolognese")
            )
        )
        val vm = createViewModel()
        vm.updateSearchQuery("pasta")
        vm.searchMeals()
        advanceWork()

        assertFalse(vm.uiState.isSearchLoading)
        assertNull(vm.uiState.searchError)
        assertTrue(vm.uiState.hasCompletedSearch)
        assertEquals(2, vm.uiState.searchResults.size)
        assertEquals("Pasta Carbonara", vm.uiState.searchResults[0].title)
    }

    @Test
    fun searchMeals_failure_setsSearchError() {
        fakeApi.shouldThrow = true
        val vm = createViewModel()
        vm.updateSearchQuery("pasta")
        vm.searchMeals()
        advanceWork()

        assertFalse(vm.uiState.isSearchLoading)
        assertNotNull(vm.uiState.searchError)
        assertFalse(vm.uiState.hasCompletedSearch)
        assertTrue(vm.uiState.searchResults.isEmpty())
    }

    @Test
    fun searchMeals_withEmptyApiResponse_marksCompletedSearchWithoutResults() {
        fakeApi.searchResponse = MealSearchResponse(emptyList())
        val vm = createViewModel()

        vm.updateSearchQuery("unknown")
        vm.searchMeals()
        advanceWork()

        assertFalse(vm.uiState.isSearchLoading)
        assertNull(vm.uiState.searchError)
        assertTrue(vm.uiState.hasCompletedSearch)
        assertTrue(vm.uiState.searchResults.isEmpty())
    }

    @Test
    fun loadRecipe_success_updatesSelectedRecipe() {
        fakeApi.recipeInfoResponse = sampleRecipeInfoResponse(id = 42)
        fakeApi.instructionsResponse = sampleInstructionsResponse()
        val vm = createViewModel()

        vm.loadRecipe(42)
        advanceWork()

        assertFalse(vm.uiState.isRecipeLoading)
        assertNull(vm.uiState.recipeError)
        assertNotNull(vm.uiState.selectedRecipe)
        assertEquals(42, vm.uiState.selectedRecipe!!.id)
        assertEquals("Test Recipe", vm.uiState.selectedRecipe!!.title)
    }

    @Test
    fun loadRecipe_failure_setsRecipeError() {
        fakeApi.shouldThrow = true
        val vm = createViewModel()

        vm.loadRecipe(1)
        advanceWork()

        assertFalse(vm.uiState.isRecipeLoading)
        assertNotNull(vm.uiState.recipeError)
        assertNull(vm.uiState.selectedRecipe)
    }

    @Test
    fun retryLoadRecipe_afterFailure_loadsSuccessfully() {
        fakeApi.shouldThrow = true
        val vm = createViewModel()

        vm.loadRecipe(42)
        advanceWork()

        assertNotNull(vm.uiState.recipeError)
        assertNull(vm.uiState.selectedRecipe)
        assertFalse(vm.uiState.isRecipeLoading)
        val callsAfterError = fakeApi.getRecipeInfoCallCount
        assertTrue("loadRecipe must have called API", callsAfterError > 0)

        fakeApi.shouldThrow = false
        fakeApi.recipeInfoResponse = sampleRecipeInfoResponse(id = 42)
        fakeApi.instructionsResponse = sampleInstructionsResponse()

        vm.retryLoadRecipe()

        assertTrue("retry must set isRecipeLoading", vm.uiState.isRecipeLoading)
        assertNull("retry must clear recipeError", vm.uiState.recipeError)
        assertNull("recipe must be null while loading", vm.uiState.selectedRecipe)

        advanceWork()

        assertTrue(
            "retry must trigger a new API call",
            fakeApi.getRecipeInfoCallCount > callsAfterError
        )
        assertFalse(vm.uiState.isRecipeLoading)
        assertNull(vm.uiState.recipeError)
        assertNotNull(vm.uiState.selectedRecipe)
        assertEquals(42, vm.uiState.selectedRecipe!!.id)
    }

    @Test
    fun clearSelection_resetsRecipeState() {
        fakeApi.recipeInfoResponse = sampleRecipeInfoResponse(id = 1)
        fakeApi.instructionsResponse = sampleInstructionsResponse()
        val vm = createViewModel()

        vm.loadRecipe(1)
        advanceWork()
        assertNotNull(vm.uiState.selectedRecipe)

        vm.clearSelection()

        assertNull(vm.uiState.selectedRecipe)
        assertNull(vm.uiState.recipeError)
    }

    @Test
    fun toggleFavourite_addsAndRemovesMeal() {
        fakeApi.searchResponse = MealSearchResponse(
            listOf(MealSearchResult(id = 10, image = "img.jpg", title = "Salad"))
        )
        val vm = createViewModel()
        vm.updateSearchQuery("salad")
        vm.searchMeals()
        advanceWork()

        vm.toggleFavourite(10)
        advanceWork()
        assertEquals(1, vm.uiState.favourites.size)
        assertEquals("Salad", vm.uiState.favourites[0].title)

        vm.toggleFavourite(10)
        advanceWork()
        assertTrue(vm.uiState.favourites.isEmpty())
    }

    private fun sampleRecipeInfoResponse(id: Int) = RecipeInformationResponse(
        id = id,
        title = "Test Recipe",
        image = "test.jpg",
        readyInMinutes = 30,
        summary = "A delicious test recipe.",
        cuisines = listOf("Italian"),
        extendedIngredients = listOf(
            ExtendedIngredient(name = "Flour", amount = 2.0, unit = "cups")
        )
    )

    private fun sampleInstructionsResponse() = listOf(
        AnalyzedInstructionResponse(
            name = "",
            steps = listOf(StepResponse(number = 1, step = "Mix ingredients"))
        )
    )
}

class FakeMealApi : MealApi {
    var searchResponse = MealSearchResponse(emptyList())
    var recipeInfoResponse: RecipeInformationResponse? = null
    var instructionsResponse: List<AnalyzedInstructionResponse> = emptyList()
    var shouldThrow = false
    var getRecipeInfoCallCount = 0
    var getInstructionsCallCount = 0

    override suspend fun searchMeals(query: String): MealSearchResponse {
        if (shouldThrow) throw RuntimeException("Network error")
        return searchResponse
    }

    override suspend fun getRecipeInformation(id: Int): RecipeInformationResponse {
        getRecipeInfoCallCount++
        if (shouldThrow) throw RuntimeException("Network error")
        return recipeInfoResponse ?: throw RuntimeException("Not found")
    }

    override suspend fun getAnalyzedInstructions(id: Int): List<AnalyzedInstructionResponse> {
        getInstructionsCallCount++
        if (shouldThrow) throw RuntimeException("Network error")
        return instructionsResponse
    }
}

class FakeFavouriteDao : FavouriteDao {
    private val items = MutableStateFlow<List<FavouriteMealEntity>>(emptyList())

    override fun observeAll(): Flow<List<FavouriteMealEntity>> = items

    override suspend fun insert(meal: FavouriteMealEntity) {
        items.value = items.value.filter { it.id != meal.id } + meal
    }

    override suspend fun deleteById(mealId: Int) {
        items.value = items.value.filter { it.id != mealId }
    }
}
