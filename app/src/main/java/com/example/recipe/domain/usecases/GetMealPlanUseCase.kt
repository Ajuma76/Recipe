package com.example.recipe.domain.usecases

import com.example.recipe.data.repository.MealPlanRepository
import com.example.recipe.domain.MealPlan
import com.example.recipe.domain.Resource
import com.example.recipe.domain.toDomain
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow


/**
 * Fetches the meal plan for a given [date] (epoch millis, midnight-truncated).
 *
 * If no cached plan exists for that day, generates a new one via Spoonacular
 * using the user's calorie target and diet preference.
 */
class GetMealPlanUseCase(
    private val mealPlanRepository: MealPlanRepository
) {
    operator fun invoke(
        date: Long,
        targetCalories: Int = 2000,
        diet: String? = null
    ): Flow<Resource<List<MealPlan>>> = flow {
        emit(Resource.Loading)
        mealPlanRepository.getMealPlanForDay(date).collect { result ->
            result.fold(
                onSuccess = { entities ->
                    if (entities.isEmpty()) {
                        // No cache — generate from network
                        val genResult = mealPlanRepository.generateAndSaveMealPlan(
                            date, targetCalories, diet
                        )
                        genResult.fold(
                            onSuccess = {
                                // Re-collect from Room after saving
                                mealPlanRepository.getMealPlanForDay(date).collect { fresh ->
                                    fresh.fold(
                                        onSuccess = { freshEntities ->
                                            emit(Resource.Success(freshEntities.map { it.toDomain() }))
                                        },
                                        onFailure = { error ->
                                            emit(Resource.Error(error.message ?: "Failed to load plan"))
                                        }
                                    )
                                }
                            },
                            onFailure = { error ->
                                emit(Resource.Error(error.message ?: "Failed to generate meal plan", error))
                            }
                        )
                    } else {
                        emit(Resource.Success(entities.map { it.toDomain() }))
                    }
                },
                onFailure = { error ->
                    emit(Resource.Error(error.message ?: "Failed to load meal plan", error))
                }
            )
        }
    }
}