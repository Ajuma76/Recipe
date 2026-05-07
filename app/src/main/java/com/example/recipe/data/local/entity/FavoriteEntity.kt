package com.example.recipe.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey


@Entity(tableName = "favorites")
data class FavoriteEntity(
    @PrimaryKey
    val recipeId: Int,
    val title: String,
    val image: String,
    val readyInMinutes: Int,
    val serving: Int,
    val savedAt: Long = System.currentTimeMillis()

)
