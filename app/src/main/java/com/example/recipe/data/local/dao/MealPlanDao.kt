package com.example.recipe.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.recipe.data.local.entity.MealPlanEntity
import kotlinx.coroutines.flow.Flow


@Dao
interface MealPlanDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMealPlan(meals: List<MealPlanEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMeal(meal: MealPlanEntity)

    @Delete
    suspend fun deleteMeal(meal: MealPlanEntity)

    @Query("DELETE FROM meal_plans WHERE date = :date")
    suspend fun clearMealPlanForDay(date: Long)

    @Query("DELETE FROM meal_plans")
    suspend fun clearAll()

    //READ
    /** Returns all meals for a given day (epoch millis, truncated to midnight). */
    @Query("SELECT * FROM meal_plans WHERE date = :date ORDER BY slot ASC")
    fun getMealPlanForDay(date: Long) : Flow<List<MealPlanEntity>>

    /** Returns the full week plan from [startDate] to [endDate]. */
    @Query("SELECT * FROM meal_plans WHERE date BETWEEN :startDate AND :endDate ORDER By date ASC, slot ASC")
    fun getMealPlanForRange(startDate: Long, endDate: Long) : Flow<List<MealPlanEntity>>

}