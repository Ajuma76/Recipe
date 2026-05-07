package com.example.recipe.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.recipe.data.local.dao.FavoriteDao
import com.example.recipe.data.local.dao.MealPlanDao
import com.example.recipe.data.local.dao.RecipeDao
import com.example.recipe.data.local.entity.FavoriteEntity
import com.example.recipe.data.local.entity.MealPlanEntity
import com.example.recipe.data.local.entity.RecipeEntity
import com.example.recipe.data.local.entity.RecipeFtsEntity


/**
 * Room database for RecipeApp
 *
 * Database version: 1
 * Entities: RecipeEntity, RecipeFtsEntity
 */
@Database(
    entities = [
        RecipeEntity::class,
        RecipeFtsEntity::class,
        MealPlanEntity::class,
        FavoriteEntity::class
    ],
    version = 3,
    exportSchema = true // Set to true in production for migrations
)

abstract class RecipeDatabase : RoomDatabase() {

    abstract fun recipeDao(): RecipeDao
    abstract fun mealPlanDao(): MealPlanDao
    abstract fun favoriteDao(): FavoriteDao

    companion object {
        private const val DATABASE_NAME = "recipe_database.db"

        @Volatile
        private var INSTANCE: RecipeDatabase? = null

        fun getInstance(context: Context): RecipeDatabase {
            return INSTANCE ?: synchronized(this) {
                Room.databaseBuilder(
                    context.applicationContext,
                    RecipeDatabase::class.java,
                    DATABASE_NAME
                )
                    .fallbackToDestructiveMigration()
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}