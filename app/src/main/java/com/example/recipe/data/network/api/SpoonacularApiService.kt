package com.example.recipe.data.network.api


import com.example.recipe.data.network.dto.MealPlanResponseDto
import com.example.recipe.data.network.dto.RandomRecipesResponseDto
import com.example.recipe.data.network.dto.RecipeDetailDto
import com.example.recipe.data.network.dto.RecipeSearchResponseDto
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface SpoonacularApiService {

    /**
     * Search recipes with optional filters.
     * Docs: https://spoonacular.com/food-api/docs#Search-Recipes-Complex
     */

    @GET("recipes/complexSearch")
    suspend fun searchRecipes(
        @Query("query") query : String,
        @Query("number") number : Int = 50,
        @Query("offset") offset : Int = 0,
        @Query("addRecipeInformation") addRecipeInformation : Boolean = true,
        @Query("fillIngredients") fillIngredients: Boolean = true,
        @Query("cuisine") cuisine : String? = null,
        @Query("diet") diet : String? = null,
        @Query("type") mealType: String? = null,
        @Query("maxReadyTime") maxReadyTime : Int? = null,
        @Query("sort") sort : String = "popularity",
    ) : RecipeSearchResponseDto

    /**
     * Get full recipe information by ID.
     * Docs: https://spoonacular.com/food-api/docs#Get-Recipe-Information
     */
    @GET("recipes/{id}/information")
    suspend fun getRecipeById(
        @Path("id") id : Int,
        @Query("includeNutrition") includeNutrition: Boolean = false
    ): RecipeDetailDto


    /**
     * Fetch a list of random recipes for the Home feed.
     * Docs: https://spoonacular.com/food-api/docs#Get-Random-Recipes
     */

    @GET("recipes/random")
    suspend fun getRandomRecipes(
        @Query("number") number: Int = 50,
        @Query("tags") tags : String? = null,
    ) : RandomRecipesResponseDto

    /**
     * Generate a meal plan for a day.
     * Docs: https://spoonacular.com/food-api/docs#Generate-Meal-Plan
     */
    @GET("mealplanner/generate")
    suspend fun generateMealPlan(
        @Query("timeFrame") timeFrame: String = "day", // "day" or "week"
        @Query("targetCalories") targetCalories: Int = 2000,
        @Query("diet") diet: String? = null,
        @Query("exclude") exclude: String? = null,
    ) : MealPlanResponseDto
}