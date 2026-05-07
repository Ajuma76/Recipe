package com.example.recipe.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey


@Entity(tableName = "meal_plans")
data class MealPlanEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val date: Long,                  // epoch millis for the plan day
    val slot: Int,                   // 1=Breakfast, 2=Lunch, 3=Dinner
    val recipeId: Int,
    val recipeTitle: String,
    val recipeImage: String,
    val serving: Int,
    val readyInMinutes: Int,
    val sourceUrl: String,
    val lastUpdated: Long = System.currentTimeMillis()
)
