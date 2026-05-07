package com.example.recipe.data.repository


import com.example.recipe.data.local.dao.RecipeDao
import com.example.recipe.data.local.entity.RecipeEntity
import com.example.recipe.data.network.api.SpoonacularApiService
import com.example.recipe.data.network.dto.RecipeDetailDto
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json


class RecipeRepositoryImpl(
    private val apiService: SpoonacularApiService,
    private val recipeDao: RecipeDao
) : RecipeRepository {

    private val json = Json { ignoreUnknownKeys = true }

    // ── Random Recipes (Home Feed) ─
    //
    // Offline-first pattern:
    //   1. Emit whatever is in Room immediately — UI renders with no delay.
    //   2. Attempt a network refresh silently in the background.
    //   3. On success → insert into Room → emit fresh data.
    //   4. On failure → only surface an error if the cache was also empty.

    override fun getRandomRecipes(): Flow<Result<List<RecipeEntity>>> = flow {
        val cached = recipeDao.getAllRecipes().first()
        if (cached.isNotEmpty()) emit(Result.success(cached))

        try {
            // Build a set of IDs the user has favorited so we can restore the flag
            // after overwriting with fresh network data
            val favoriteIds = cached.filter { it.isFavorite }.map { it.id }.toSet()
            val fresh = apiService.getRandomRecipes(number = 50).recipes.map { dto ->
                dto.toEntity().copy(isFavorite = dto.id in favoriteIds) }
            recipeDao.insertRecipes(fresh)
            emit(Result.success(fresh))
        } catch (e: Exception) {
            if (cached.isEmpty()) emit(Result.failure(e))
            // Cache existed → swallow network error, UI already has data
        }
    }.catch { e -> emit(Result.failure(e)) }

    // ── Remote Search ──────────────────────────────────────────────────────────
    //
    // Offline-first: emit cached FTS results first, then refresh from network.

    override fun searchRecipesRemote(query: String): Flow<Result<List<RecipeEntity>>> = flow {
        val cachedResults = recipeDao.searchRecipesLocally(query).first()
        if (cachedResults.isNotEmpty()) emit(Result.success(cachedResults))

        try {
            val response = apiService.searchRecipes(query = query, number = 50, addRecipeInformation = true)
            val entities = response.results.map { item ->
                RecipeEntity(
                    id = item.id,
                    title = item.title,
                    image = item.image,
                    imageType = item.imageType,
                    readyInMinutes = item.readyInMinutes,
                    serving = item.serving,
                    sourceUrl = "",
                    summary = "",
                    instructions = "",
                    vegetarian = false,
                    vegan = false,
                    glutenFree = false,
                    dairyFree = false,
                    aggregateLikes = 0,
                    spoonacularScore = 0.0,
                    pricePerServing = 0.0,
                    cuisines = json.encodeToString(emptyList<String>()),
                    dishTypes = json.encodeToString(emptyList<String>()),
                    diets = json.encodeToString(emptyList<String>())
                )
            }
            recipeDao.insertRecipes(entities)
            emit(Result.success(entities))
        } catch (e: Exception) {
            if (cachedResults.isEmpty()) emit(Result.failure(e))
        }
    }.catch { e -> emit(Result.failure(e)) }

    // ── Local FTS5 Search (already offline) ───────────────────────────────────

    override fun searchRecipesLocal(query: String): Flow<List<RecipeEntity>> =
        recipeDao.searchRecipesLocally(query)

    // ── Recipe Detail ──────────────────────────────────────────────────────────
    //
    // Emit cached detail immediately, then refresh silently in the background.

    override fun getRecipeById(id: Int): Flow<Result<RecipeEntity>> = flow {
        val cached = recipeDao.getRecipeById(id).first()
        if (cached != null) emit(Result.success(cached))

        try {
            val fromNetwork = apiService.getRecipeById(id).toEntity()
            // Preserve the user's favorite flag — the network knows nothing about it
            // Without this, every detail screen open would reset isFavorite to false
            val updated = fromNetwork.copy(isFavorite = cached?.isFavorite ?: false)
            recipeDao.insertRecipe(updated)
            emit(Result.success(updated))
        } catch (e: Exception) {
            if (cached == null) emit(Result.failure(e))
        }
    }.catch { e -> emit(Result.failure(e)) }

    // ── Favorites (Room-only, already offline) ─────────────────────────────────

    override fun getFavoriteRecipes(): Flow<List<RecipeEntity>> =
        recipeDao.getFavoriteRecipes()

    override suspend fun setFavorite(id: Int, isFavorite: Boolean) =
        recipeDao.setFavorite(id, isFavorite)

    // ── WorkManager sync entry point ───────────────────────────────────────────

    override suspend fun syncRecipes(): Result<Unit> = try {
        // Read current favorite IDs before clearing so we can restore the flags
        val favoriteIds = recipeDao.getFavoriteRecipes().first().map { it.id }.toSet()
        val entities = apiService.getRandomRecipes(number = 50).recipes.map { dto ->
            dto.toEntity().copy(isFavorite = dto.id in favoriteIds) }
        recipeDao.clearNonFavorites()
        recipeDao.insertRecipes(entities)
        Result.success(Unit)
    } catch (e: Exception) {
        Result.failure(e)
    }

    // ── Mapper ─────────────────────────────────────────────────────────────────

    private fun RecipeDetailDto.toEntity() = RecipeEntity(
        id = id,
        title = title,
        image = image,
        imageType = imageType,
        readyInMinutes = readyInMinutes,
        serving = serving,
        sourceUrl = sourceUrl,
        summary = summary,
        instructions = instructions ?: "",
        vegetarian = vegetarian,
        vegan = vegan,
        glutenFree = glutenFree,
        dairyFree = dairyFree,
        aggregateLikes = aggregateLikes,
        spoonacularScore = spoonacularScore,
        pricePerServing = pricePerServing,
        cuisines = json.encodeToString(cuisines),
        dishTypes = json.encodeToString(dishTypes),
        diets = json.encodeToString(diets)
    )
}
