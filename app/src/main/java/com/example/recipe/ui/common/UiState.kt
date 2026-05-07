package com.example.recipe.ui.common

import com.example.recipe.domain.Favorite
import com.example.recipe.domain.MealPlan
import com.example.recipe.domain.Recipe

sealed class HomeUiState {
    data object Loading : HomeUiState()
    data class Success(val recipes: List<Recipe>) : HomeUiState()
    data class Error(val message: String) : HomeUiState()
}

sealed class SearchUiState {
    data object Idle : SearchUiState()
    data object Loading : SearchUiState()
    data class Success(val recipes: List<Recipe>) : SearchUiState()
    data class Error(val message: String) : SearchUiState()
    data object Empty : SearchUiState()
}

sealed class RecipeDetailUiState {
    data object Loading : RecipeDetailUiState()
    data class Success(val recipe: Recipe) : RecipeDetailUiState()
    data class Error(val message: String) : RecipeDetailUiState()
}

sealed class FavoritesUiState {
    data object Loading : FavoritesUiState()
    data class Success(val favorites: List<Favorite>) : FavoritesUiState()
    data object Empty : FavoritesUiState()
}

sealed class MealPlanUiState {
    data object Loading : MealPlanUiState()
    data class Success(val meals: List<MealPlan>) : MealPlanUiState()
    data class Error(val message: String) : MealPlanUiState()
}
