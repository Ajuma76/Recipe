package com.example.recipe.data.network.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable


// ── Search Response ────────────────────────────────────────────────────────────
@Serializable
data class RecipeSearchResponseDto(
    @SerialName("results") val results: List<RecipeSearchItemDto> = emptyList(),
    @SerialName("offset") val offset: Int = 0,
    @SerialName("number") val number: Int = 0,
    @SerialName("totalResults") val totalResults: Int = 0,
    @SerialName("totalNumber") val totalNumber: Int = 0
)

@Serializable
data class RecipeSearchItemDto(
    @SerialName("id") val id: Int,
    @SerialName("title") val title: String,
    @SerialName("image") val image: String = "",
    @SerialName("imageType") val imageType: String = "jpg",
    @SerialName("readyInMinutes") val readyInMinutes: Int = 0,
    @SerialName("serving") val serving: Int = 1
)

// ── Recipe Detail Response ─────────────────────────────────────────────────────
@Serializable
data class RecipeDetailDto(
    @SerialName("id") val id: Int,
    @SerialName("title") val title: String,
    @SerialName("image") val image: String = "",
    @SerialName("imageType") val imageType: String = "jpg",
    @SerialName("readyInMinutes") val readyInMinutes: Int = 0,
    @SerialName("serving") val serving: Int = 1,
    @SerialName("sourceUrl") val sourceUrl: String = "",
    @SerialName("summary") val summary: String = "",
    @SerialName("instructions") val instructions: String? = null,
    @SerialName("vegetarian") val vegetarian: Boolean = false,
    @SerialName("vegan") val vegan: Boolean = false,
    @SerialName("glutenFree") val glutenFree: Boolean = false,
    @SerialName("dairyFree") val dairyFree: Boolean = false,
    @SerialName("aggregateLikes") val aggregateLikes: Int = 0,
    @SerialName("spoonacularScore") val spoonacularScore: Double = 0.0,
    @SerialName("pricePerServing") val pricePerServing: Double = 0.0,
    @SerialName("cuisines") val cuisines: List<String> = emptyList(),
    @SerialName("dishTypes") val dishTypes: List<String> = emptyList(),
    @SerialName("diets") val diets: List<String> = emptyList(),
    @SerialName("extendedIngredients") val extendedIngredients: List<IngredientDto> = emptyList()

)

@Serializable
data class IngredientDto(
    @SerialName("id") val id: Int = 0,
    @SerialName("name") val name: String = "",
    @SerialName("original") val original: String = "",
    @SerialName("amount") val amount: Double = 0.0,
    @SerialName("unit") val unit: String = "",
    @SerialName("image") val image: String? = null

)



// ── Random Recipes Response ────────────────────────────────────────────────────

@Serializable
data class RandomRecipesResponseDto(
    @SerialName("recipes") val recipes: List<RecipeDetailDto> = emptyList()
)

// ── Meal Plan Response ─────────────────────────────────────────────────────────

@Serializable
data class MealPlanResponseDto(
    @SerialName("meals") val meals: List<MealPlanItemDto> = emptyList(),
    @SerialName("nutrients") val nutrients: MealPlanNutrientsDto? = null
)

@Serializable
data class MealPlanItemDto(
    @SerialName("id") val id: Int,
    @SerialName("title") val title: String,
    @SerialName("readyInMinutes") val readyInMinutes: Int = 0,
    @SerialName("serving") val serving: Int = 1,
    @SerialName("sourceUrl") val sourceUrl: String = "",
    @SerialName("imageType") val imageType: String = "jpg"
)

@Serializable
data class MealPlanNutrientsDto(
    @SerialName("calories") val calories: Double,
    @SerialName("protein") val protein: Double,
    @SerialName("fat") val fat: Double,
    @SerialName("carbohydrates") val carbohydrates: Double
)
