package com.example.recipe.domain.usecases

import com.example.recipe.data.repository.FavoritesRepository
import com.example.recipe.domain.Favorite
import com.example.recipe.domain.toDomain
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map


/**
 * Streams all favorited recipes from Room as [Favorite] domain models.
 * Always reads from local DB — no network needed.
 */
class GetFavoritesUseCase(
    private val favoritesRepository: FavoritesRepository
) {
    operator fun invoke(): Flow<List<Favorite>> =
        favoritesRepository.getAllFavorites().map { entities ->
            entities.map { it.toDomain() }
        }
}