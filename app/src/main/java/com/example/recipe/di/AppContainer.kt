package com.example.recipe.di

import android.content.Context
import com.example.recipe.data.local.RecipeDatabase
import com.example.recipe.data.network.api.NetworkClient
import com.example.recipe.data.preferences.UserPreferenceDataStore
import kotlin.getValue
import com.example.recipe.data.repository.FavoriteRepositoryImpl
import com.example.recipe.data.repository.MealPlanRepositoryImpl
import com.example.recipe.data.repository.PreferenceRepositoryImpl
import com.example.recipe.data.repository.RecipeRepositoryImpl
import com.example.recipe.domain.NetworkMonitor
import com.example.recipe.domain.usecases.GetFavoritesUseCase
import com.example.recipe.domain.usecases.GetMealPlanUseCase
import com.example.recipe.domain.usecases.GetRandomRecipesUseCase
import com.example.recipe.domain.usecases.GetRecipeDetailUseCase
import com.example.recipe.domain.usecases.GetUserPreferencesUseCase
import com.example.recipe.domain.usecases.ObserveConnectivityUseCase
import com.example.recipe.domain.usecases.SearchRecipesUseCase
import com.example.recipe.domain.usecases.ToggleFavoriteUseCase
import com.example.recipe.domain.usecases.UpdatePreferencesUseCase


/**
 * Manual dependency injection container.
 *
 * Instantiated once in [com.recipe] and accessed by ViewModelFactories
 * via the Application context. All dependencies are lazy so nothing is created
 * until it is first needed.
 *
 * Dependency graph (bottom-up):
 *
 *   Context
 *     ├── AppDatabase          (Room)
 *     │     ├── RecipeDao
 *     │     ├── MealPlanDao
 *     │     └── FavoriteDao
 *     ├── SpoonacularApiService (Retrofit / OkHttp)
 *     ├── UserPreferencesDataStore (DataStore)
 *     └── NetworkMonitor       (ConnectivityManager)
 *           │
 *     ┌─────┴──────────────────────────┐
 *     │  Repositories (4)              │
 *     └─────┬──────────────────────────┘
 *           │
 *     ┌─────┴──────────────────────────┐
 *     │  UseCases (9)                  │
 *     └─────┬──────────────────────────┘
 *           │
 *     ViewModelFactories (per screen)
 */
class AppContainer(context: Context) {

    // ── Infrastructure ──

    private val appContext = context.applicationContext

    val database: RecipeDatabase by lazy {
        RecipeDatabase.getInstance(appContext)
    }

    private val apiService by lazy {
        NetworkClient.create()
    }

    private val userPreferencesDatastore by lazy {
        UserPreferenceDataStore(appContext)
    }

    val networkMonitor: NetworkMonitor by lazy{
        NetworkMonitor(appContext)
    }

    // ── Repositories
    val recipeRepository by lazy {
        RecipeRepositoryImpl(
            apiService = apiService,
            recipeDao = database.recipeDao()
        )
    }

    val favoriteRepository by lazy {
        FavoriteRepositoryImpl(
            favoriteDao = database.favoriteDao()
        )
    }

    val mealPlanRepository by lazy{
        MealPlanRepositoryImpl(
            mealPlanDao = database.mealPlanDao(),
            apiService = apiService
        )
    }

    val preferencesRepository by lazy {
        PreferenceRepositoryImpl(
            dataStore = userPreferencesDatastore
        )
    }

    // ── Use Cases

    val getRandomRecipeUseCase by lazy {
        GetRandomRecipesUseCase(recipeRepository)
    }

    val searchRecipesUseCase by lazy {
        SearchRecipesUseCase(recipeRepository, networkMonitor)
    }

    val getRecipeDetailUseCase by lazy {
        GetRecipeDetailUseCase(recipeRepository)
    }

    val toggleFavoriteUseCase by lazy {
        ToggleFavoriteUseCase(favoriteRepository, recipeRepository)
    }

    val getFavoriteUseCase by lazy {
        GetFavoritesUseCase(favoriteRepository)
    }

    val getMealPlanUseCase by lazy {
        GetMealPlanUseCase(mealPlanRepository)
    }

    val getUserPreferencesUseCase by lazy {
        GetUserPreferencesUseCase(preferencesRepository)
    }

    val updatePreferencesUseCase by lazy {
        UpdatePreferencesUseCase(preferencesRepository)
    }

    val observeConnectivityUseCase by lazy {
        ObserveConnectivityUseCase(networkMonitor)
    }
}