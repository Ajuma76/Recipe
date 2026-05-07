package com.example.recipe.data.repository

import com.example.recipe.data.local.dao.FavoriteDao
import com.example.recipe.data.local.dao.MealPlanDao
import com.example.recipe.data.local.entity.FavoriteEntity
import com.example.recipe.data.local.entity.MealPlanEntity
import com.example.recipe.data.network.api.SpoonacularApiService
import com.example.recipe.data.preferences.UserPreferenceDataStore
import com.example.recipe.data.preferences.UserPreferences
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow


class FavoriteRepositoryImpl(
    private val favoriteDao : FavoriteDao
): FavoritesRepository {

    override fun getAllFavorites(): Flow<List<FavoriteEntity>> =
        favoriteDao.getAllFavorites()

    override fun isFavorite(recipeId: Int): Flow<Boolean> =
        favoriteDao.isFavorite(recipeId)

    override fun getFavoritesCount(): Flow<Int> =
        favoriteDao.getFavoriteCount()

    override suspend fun addFavorite(favorite: FavoriteEntity) {
        favoriteDao.addFavorite(favorite)
    }

    override suspend fun removeFavorite(recipeId: Int) {
        favoriteDao.removeFromFavorite(recipeId)
    }
}


class MealPlanRepositoryImpl(
    private val mealPlanDao: MealPlanDao,
    private val apiService: SpoonacularApiService
) : MealPlanRepository {

    override fun getMealPlanForDay(date: Long): Flow<Result<List<MealPlanEntity>>> = flow {
        // Offline-first: always emit cache immediately.
        // Emit empty list if nothing cached so the UseCase knows to trigger generation.
        val cached = mealPlanDao.getMealPlanForDay(date).first()
        emit(Result.success(cached))
    }.catch { e -> emit(Result.failure(e)) }

    override fun getMealPlanForRange(startDate: Long, endDate: Long): Flow<List<MealPlanEntity>> =
        mealPlanDao.getMealPlanForRange(startDate, endDate)


    override suspend fun generateAndSaveMealPlan(
        date: Long,
        targetCalories: Int,
        diet: String?
    ): Result<Unit> = try {
        val response = apiService.generateMealPlan(
            timeFrame = "day",
            targetCalories = targetCalories,
            diet = diet
        )
        val entities = response.meals.mapIndexed { index, item ->
            MealPlanEntity(
                date = date,
                slot = index + 1,
                recipeId = item.id,
                recipeTitle = item.title,
                recipeImage = "https://spoonacular.com/recipeImages/${item.id}-312x231.${item.imageType}",
                serving = item.serving,
                readyInMinutes = item.readyInMinutes,
                sourceUrl = item.sourceUrl
            )
        }
        mealPlanDao.clearMealPlanForDay(date)
        mealPlanDao.insertMealPlan(entities)
        Result.success(Unit)
    } catch (e: Exception) {
        Result.failure(e)
    }


    override suspend fun deleteMealPlanForDay(date: Long) {
        mealPlanDao.clearMealPlanForDay(date)
    }
}

class PreferenceRepositoryImpl(
    private val dataStore: UserPreferenceDataStore
) : PreferencesRepository {
    override val userPreferencesFlow: Flow<UserPreferences> =
        dataStore.userPreferencesFlow

    override suspend fun setDailyCalorieTarget(calories: Int) =
        dataStore.setDailyCalorieTarget(calories)

    override suspend fun setPreferredDiet(diet: String) =
        dataStore.setPreferredDiet(diet)

    override suspend fun setPreferredCuisine(cuisine: String) =
        dataStore.setPreferredCuisine(cuisine)

    override suspend fun setExcludedIngredients(ingredients: String) =
        dataStore.setExcludedIngredients(ingredients)

    override suspend fun setDarkModeEnabled(enabled: Boolean) =
        dataStore.setDarkModeEnabled(enabled)

    override suspend fun setNotificationsEnabled(enabled: Boolean) =
        dataStore.setNotificationsEnabled(enabled)

    override suspend fun updateLastSyncTimestamp(timestamp: Long) =
        dataStore.updateLastSyncTimestamp(timestamp)
}