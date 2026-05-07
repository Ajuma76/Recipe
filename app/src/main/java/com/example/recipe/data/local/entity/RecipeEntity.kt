package com.example.recipe.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import kotlinx.serialization.Serializable


/**
 * Main recipe entity for Room database
 * Stores complete recipe information for offline access
 */

@Entity(tableName = "recipes")
data class RecipeEntity(
    @PrimaryKey val id: Int,
    val title: String,
    val image: String,
    val imageType: String,
    val readyInMinutes: Int,
    val serving: Int,
    val sourceUrl: String,
    val summary: String,
    val instructions: String,
    val vegetarian: Boolean,
    val vegan: Boolean,
    val glutenFree: Boolean,
    val dairyFree: Boolean,
    val aggregateLikes: Int,
    val spoonacularScore: Double,
    val pricePerServing: Double,
    val cuisines: String,       // JSON-serialized List<String>
    val dishTypes: String,      // JSON-serialized List<String>
    val diets: String,          // JSON-serialized List<String>
    val isFavorite: Boolean = false,
    val lastUpdated: Long = System.currentTimeMillis()

)
