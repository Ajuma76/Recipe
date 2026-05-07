package com.example.recipe.domain.usecases

import com.example.recipe.data.repository.RecipeRepository
import com.example.recipe.domain.Recipe
import com.example.recipe.domain.Resource
import com.example.recipe.domain.toDomain
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow


/**
 * Fetches random recipes for the Home feed.
 * Emits [Resource.Loading], then [Resource.Success] with cached + fresh data,
 * or [Resource.Error] if the network call fails and no cache exists.
 */
class GetRandomRecipesUseCase(
    private val recipeRepository: RecipeRepository
) {
    operator fun invoke(): Flow<Resource<List<Recipe>>> = flow {
        emit(Resource.Loading)
        recipeRepository.getRandomRecipes().collect { result ->
            result.fold(
                onSuccess = { entities ->
                    emit(Resource.Success(entities.map { it.toDomain() }))
                },
                onFailure = { error ->
                    emit(Resource.Error(error.message ?: "Failed to load recipes", error))
                }
            )
        }
    }
}