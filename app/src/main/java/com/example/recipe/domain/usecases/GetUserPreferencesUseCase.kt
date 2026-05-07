package com.example.recipe.domain.usecases

import com.example.recipe.data.repository.PreferencesRepository
import com.example.recipe.domain.AppPreferences
import com.example.recipe.domain.Diet
import com.example.recipe.domain.toDomain
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map


/**
 * Streams the current [AppPreferences] from DataStore as a domain model.
 */
class GetUserPreferencesUseCase(
    private val preferencesRepository: PreferencesRepository
) {
    operator fun invoke(): Flow<AppPreferences> =
        preferencesRepository.userPreferencesFlow.map { it.toDomain() }
}

/**
 * Exposes individual preference update operations as a single, injectable use case.
 * Each function is a suspend fun that writes to DataStore via the repository.
 */
class UpdatePreferencesUseCase(
    private val preferencesRepository: PreferencesRepository
) {
    suspend fun setDailyCalorieTarget(calories: Int) =
        preferencesRepository.setDailyCalorieTarget(calories)

    suspend fun setPreferredDiet(diet: Diet) =
        preferencesRepository.setPreferredDiet(diet.apiValue)

    suspend fun setPreferredCuisine(cuisine: String) =
        preferencesRepository.setPreferredCuisine(cuisine)

    suspend fun setExcludedIngredients(ingredients: List<String>) =
        preferencesRepository.setExcludedIngredients(ingredients.joinToString(","))

    suspend fun setDarkModeEnabled(enabled: Boolean) =
        preferencesRepository.setDarkModeEnabled(enabled)

    suspend fun setNotificationsEnabled(enabled: Boolean) =
        preferencesRepository.setNotificationsEnabled(enabled)
}