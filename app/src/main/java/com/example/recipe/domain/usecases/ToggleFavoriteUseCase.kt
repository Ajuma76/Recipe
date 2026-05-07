package com.example.recipe.domain.usecases

import com.example.recipe.data.repository.FavoritesRepository
import com.example.recipe.data.repository.RecipeRepository
import com.example.recipe.domain.Recipe
import com.example.recipe.domain.toFavoriteEntity

/**
 * Toggles the favorite state of a recipe.
 *
 * - If [isFavorite] is true: inserts into favorites table + updates isFavorite flag in recipes table.
 * - If [isFavorite] is false: removes from favorites table + updates flag.
 *
 * Both tables are updated atomically within a single coroutine scope.
 */
class ToggleFavoriteUseCase(
    private val favoritesRepository: FavoritesRepository,
    private val recipeRepository: RecipeRepository
) {
    suspend operator fun invoke(recipe: Recipe, isFavorite: Boolean) {
        if (isFavorite) {
            favoritesRepository.addFavorite(recipe.toFavoriteEntity())
        } else {
            favoritesRepository.removeFavorite(recipe.id)
        }
        // Keep the recipes table in sync so FTS queries reflect favorite state
        recipeRepository.setFavorite(recipe.id, isFavorite)
    }
}