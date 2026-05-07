package com.example.recipe.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.recipe.data.local.entity.RecipeEntity
import kotlinx.coroutines.flow.Flow


/**
 * DAO for recipe operations
 */
@Dao
interface RecipeDao {
// ── Writes

@Insert(onConflict = OnConflictStrategy.REPLACE)
suspend fun insertRecipes(recipes: List<RecipeEntity>)

@Insert(onConflict = OnConflictStrategy.REPLACE)
suspend fun insertRecipe(recipe: RecipeEntity)

@Update
suspend fun updateRecipe(recipe: RecipeEntity)

@Query("DELETE FROM recipes WHERE id = :id")
suspend fun deleteRecipeById(id: Int)

@Query("DELETE FROM recipes WHERE isFavorite = 0")
suspend fun clearNonFavorites()

// ── Reads ─────────────────────

@Query("SELECT * FROM recipes WHERE id = :id")
fun getRecipeById(id: Int): Flow<RecipeEntity?>

@Query("SELECT * FROM recipes ORDER BY lastUpdated DESC")
fun getAllRecipes(): Flow<List<RecipeEntity>>

@Query("SELECT * FROM recipes WHERE isFavorite = 1 ORDER BY lastUpdated DESC")
fun getFavoriteRecipes(): Flow<List<RecipeEntity>>

/**
 * FTS full-text search via the recipes_fts virtual table.
 * The MATCH query is routed to the FTS index for sub-millisecond results.
 * The '*' wildcard allows prefix matching (e.g. "chick*" matches "chicken").
 */
@Query(
    """
        SELECT recipes.* FROM recipes
        INNER JOIN recipes_fts ON recipes.rowid = recipes_fts.rowid
        WHERE recipes_fts MATCH :query || '*'
        ORDER BY aggregateLikes
        """
)
fun searchRecipesLocally(query: String): Flow<List<RecipeEntity>>

@Query("SELECT * FROM recipes ORDER BY aggregateLikes DESC LIMIT :limit")
fun getTopRatedRecipes(limit: Int = 50): Flow<List<RecipeEntity>>

// ── Favorites toggle ──────────────────────────────────────────────────────

@Query("UPDATE recipes SET isFavorite = :isFavorite WHERE id = :id")
suspend fun setFavorite(id: Int, isFavorite: Boolean)
}
