package com.example.recipe.domain

import com.example.recipe.data.local.entity.FavoriteEntity
import com.example.recipe.data.local.entity.MealPlanEntity
import com.example.recipe.data.local.entity.RecipeEntity
import com.example.recipe.data.preferences.UserPreferences
import kotlinx.serialization.json.Json


private val json = Json { ignoreUnknownKeys = true }

// ── RecipeEntity ↔ Recipe

fun RecipeEntity.toDomain(): Recipe = Recipe(
    id = id,
    title = title,
    image = image,
    imageType = imageType,
    readyInMinutes = readyInMinutes,
    serving = serving,
    sourceUrl = sourceUrl,
    summary = summary,
    instructions = instructions,
    vegetarian = vegetarian,
    vegan = vegan,
    glutenFree = glutenFree,
    dairyFree = dairyFree,
    aggregateLikes = aggregateLikes,
    spoonacularScore = spoonacularScore,
    pricePerServing = pricePerServing,
    cuisines = json.decodeFromString(cuisines),
    dishTypes = json.decodeFromString(dishTypes),
    diets = json.decodeFromString(diets),
    isFavorite = isFavorite,
    lastUpdated = lastUpdated
)

//fun Recipe.toEntity(): RecipeEntity = RecipeEntity(
//    id = id,
//    title = title,
//    image = image,
//    imageType = imageType,
//    readyInMinutes = readyInMinutes,
//    serving = serving,
//    sourceUrl = sourceUrl,
//    summary = summary,
//    instructions = instructions,
//    vegetarian = vegetarian,
//    vegan = vegan,
//    glutenFree = glutenFree,
//    dairyFree = dairyFree,
//    aggregateLikes = aggregateLikes,
//    spoonacularScore = spoonacularScore,
//    pricePerServing = pricePerServing,
//    cuisines = json.encodeToString(cuisines),
//    dishTypes = json.encodeToString(dishTypes),
//    diets = json.encodeToString(diets),
//    isFavorite = isFavorite,
//    lastUpdated = lastUpdated
//)

// ── MealPlanEntity ↔ MealPlan
fun MealPlanEntity.toDomain(): MealPlan = MealPlan(
    id = id,
    date = date,
    slot = MealSlot.fromInt(slot),
    recipeId = recipeId,
    recipeTitle = recipeTitle,
    recipeImage = recipeImage,
    serving = serving,
    readyInMinutes = readyInMinutes,
    sourceUrl = sourceUrl
)

//fun MealPlan.toEntity(): MealPlanEntity = MealPlanEntity(
//    id = id,
//    date = date,
//    slot = slot.ordinal + 1,
//    recipeId = recipeId,
//    recipeTitle = recipeTitle,
//    recipeImage = recipeImage,
//    serving = serving,
//    readyInMinutes = readyInMinutes,
//    sourceUrl = sourceUrl
//)

// ── FavoriteEntity ↔ Favorite
fun FavoriteEntity.toDomain(): Favorite = Favorite(
    recipeId = recipeId,
    title = title,
    image = image,
    readyInMinutes = readyInMinutes,
    serving = serving,
    savedAt = savedAt
)

fun Recipe.toFavoriteEntity(): FavoriteEntity = FavoriteEntity(
    recipeId = id,
    title = title,
    image = image,
    readyInMinutes = readyInMinutes,
    serving = serving
)

// ── UserPreferences ↔ AppPreferences
fun UserPreferences.toDomain(): AppPreferences = AppPreferences(
    dailyCalorieTarget = dailyCalorieTarget,
    preferredDiet = Diet.fromApiValue(preferredDiet),
    preferredCuisine = preferredCuisine,
    excludedIngredients = excludedIngredients
        .split(",")
        .map { it.trim() }
        .filter { it.isNotBlank() },
    darkModeEnabled = darkModeEnabled,
    notificationsEnabled = notificationsEnabled,
    lastSyncTimestamp = lastSyncTimestamp
)
