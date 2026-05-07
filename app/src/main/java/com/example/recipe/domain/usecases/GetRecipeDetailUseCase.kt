package com.example.recipe.domain.usecases

import com.example.recipe.data.repository.RecipeRepository
import com.example.recipe.domain.Recipe
import com.example.recipe.domain.Resource
import com.example.recipe.domain.toDomain
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow


/**
 * Fetches full recipe detail for a given [id].
 * Emits cached data immediately (if available), then fresh network data.
 */
class GetRecipeDetailUseCase(
    private val recipeRepository: RecipeRepository
) {
    operator fun invoke(id: Int): Flow<Resource<Recipe>> = flow {
        emit(Resource.Loading)
        recipeRepository.getRecipeById(id).collect { result ->
            result.fold(
                onSuccess = { entity ->
                    emit(Resource.Success(entity.toDomain()))
                },
                onFailure = { error ->
                    emit(Resource.Error(error.message ?: "Failed to load recipe details", error))
                }
            )
        }
    }
}