package com.example.recipe.domain.usecases

import com.example.recipe.data.repository.RecipeRepository
import com.example.recipe.domain.NetworkMonitor
import com.example.recipe.domain.Recipe
import com.example.recipe.domain.Resource
import com.example.recipe.domain.SearchQuery
import com.example.recipe.domain.toDomain
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map


/**
 * Unified search use case.
 *
 * Routes the query to:
 *   - [RecipeRepository.searchRecipesRemote] when the device is online
 *   - [RecipeRepository.searchRecipesLocal] (Room FTS5) when offline
 *
 * Emits [Resource.Loading] immediately, then [Resource.Success] or [Resource.Error].
 */


class SearchRecipesUseCase(
    private val recipeRepository: RecipeRepository,
    private val networkMonitor: NetworkMonitor
) {
    operator fun invoke(searchQuery: SearchQuery): Flow<Resource<List<Recipe>>> =
        networkMonitor.isOnline.flatMapLatest { isOnline ->
            if (isOnline) {
                searchOnline(searchQuery)
            } else {
                searchOffline(searchQuery.query)
            }
        }

    private fun searchOnline(searchQuery: SearchQuery): Flow<Resource<List<Recipe>>> = flow {
        emit(Resource.Loading)
        recipeRepository.searchRecipesRemote(searchQuery.query).collect { result ->
            result.fold(
                onSuccess = { entities ->
                    emit(Resource.Success(entities.map { it.toDomain() }))
                },
                onFailure = { error ->
                    emit(Resource.Error(error.message ?: "Search failed", error))
                }
            )
        }
    }

    private fun searchOffline(query: String): Flow<Resource<List<Recipe>>> =
        recipeRepository.searchRecipesLocal(query).map { entities ->
            Resource.Success(entities.map { it.toDomain() }) as Resource<List<Recipe>>
        }
}
