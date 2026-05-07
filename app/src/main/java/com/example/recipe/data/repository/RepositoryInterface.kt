package com.example.recipe.data.repository

import com.example.recipe.data.local.entity.FavoriteEntity
import com.example.recipe.data.local.entity.MealPlanEntity
import com.example.recipe.data.local.entity.RecipeEntity
import com.example.recipe.data.preferences.UserPreferences
import kotlinx.coroutines.flow.Flow


// ── Recipe Repository ─────
interface RecipeRepository {

    /** Online-first: fetch from network and cache; falls back to Room on error. */
    fun getRandomRecipes(): Flow<Result<List<RecipeEntity>>>

    /** Online-first: fetches from Spoonacular and caches results in Room. */
    fun searchRecipesRemote(query: String): Flow<Result<List<RecipeEntity>>>

    /** Offline: searches Room FTS5 index. */
    fun searchRecipesLocal(query: String): Flow<List<RecipeEntity>>

    /** Online-first: fetches detail and caches in Room. */
    fun getRecipeById(id: Int): Flow<Result<RecipeEntity>>

    fun getFavoriteRecipes(): Flow<List<RecipeEntity>>
    suspend fun setFavorite(id: Int, isFavorite: Boolean)
    suspend fun syncRecipes(): Result<Unit>
}

// ── Favorites Repository ────────
interface FavoritesRepository {
    fun getAllFavorites(): Flow<List<FavoriteEntity>>
    fun isFavorite(recipeId: Int): Flow<Boolean>
    fun getFavoritesCount(): Flow<Int>
    suspend fun addFavorite(favorite: FavoriteEntity)
    suspend fun removeFavorite(recipeId: Int)
}

// ── Meal Plan Repository ───────────────────────────────────────────────────────

interface MealPlanRepository {
    /** Online-first: fetches a meal plan from Spoonacular and stores it. */
    fun getMealPlanForDay(date: Long): Flow<Result<List<MealPlanEntity>>>
    fun getMealPlanForRange(startDate: Long, endDate: Long): Flow<List<MealPlanEntity>>
    suspend fun generateAndSaveMealPlan(date: Long, targetCalories: Int, diet: String?): Result<Unit>
    suspend fun deleteMealPlanForDay(date: Long)
}

// Preferences Repository

interface PreferencesRepository {
    val userPreferencesFlow: Flow<UserPreferences>
    suspend fun setDailyCalorieTarget(calories: Int)
    suspend fun setPreferredDiet(diet: String)
    suspend fun setPreferredCuisine(cuisine: String)
    suspend fun setExcludedIngredients(ingredients: String)
    suspend fun setDarkModeEnabled(enabled: Boolean)
    suspend fun setNotificationsEnabled(enabled: Boolean)
    suspend fun updateLastSyncTimestamp(timestamp: Long)
}