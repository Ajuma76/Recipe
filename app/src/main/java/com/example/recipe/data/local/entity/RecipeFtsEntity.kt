package com.example.recipe.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Fts4


/**
 * Full-text search version 4, which is an extension of the SQLite database engine.
 * It allows you to efficiently search large amounts of text data stored in the SQLite tables
 * FTS5 virtual table that mirrors searchable fields from [RecipeEntity].
 * Room uses this for fast full-text search when the device is offline.
 *
 * Note: Room's @Fts4 annotation maps to FTS4 by default. To use FTS5,
 * the table is created manually via a migration or autoMigration callback.
 * The DAO uses a raw query against this table.
 */


@Fts4(contentEntity = RecipeEntity::class)
@Entity(tableName = "recipes_fts")
data class RecipeFtsEntity(
    val title: String,

    val summary: String,

    val cuisines: String, // Stored as comma-separated for FTS

    val dishTypes: String, // Stored as comma-separated for FTS

    val diets: String // Stored as comma-separated for FTS
)