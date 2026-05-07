package com.example.recipe.domain


//recipe
data class Recipe(
    val id: Int,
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
    val cuisines: List<String>,
    val dishTypes: List<String>,
    val diets: List<String>,
    val isFavorite: Boolean = false,
    val lastUpdated: Long = 0L
)

//mealPlan

data class MealPlan(
    val id: Int,
    val date: Long,
    val slot: MealSlot,
    val recipeId: Int,
    val recipeTitle: String,
    val recipeImage: String,
    val serving: Int,
    val readyInMinutes: Int,
    val sourceUrl: String
)

enum class MealSlot(val label: String) {
    BREAKFAST("Breakfast"),
    LUNCH("Lunch"),
    DINNER("Dinner");

    companion object {
        fun fromInt(slot: Int) = when (slot) {
            1 -> BREAKFAST
            2 -> LUNCH
            else -> DINNER
        }
    }
}

//Favorite
data class Favorite(
    val recipeId: Int,
    val title: String,
    val image: String,
    val readyInMinutes: Int,
    val serving: Int,
    val savedAt: Long
)

//User preferences

data class AppPreferences(
    val dailyCalorieTarget: Int,
    val preferredDiet: Diet,
    val preferredCuisine: String,
    val excludedIngredients: List<String>,
    val darkModeEnabled: Boolean,
    val notificationsEnabled: Boolean,
    val lastSyncTimestamp: Long
)

enum class Diet(val apiValue: String, val displayName: String) {
    NONE("", "No Preference"),
    VEGETARIAN("vegetarian", "Vegetarian"),
    VEGAN("vegan", "Vegan"),
    GLUTEN_FREE("gluten free", "Gluten Free"),
    KETOGENIC("ketogenic", "Ketogenic"),
    PALEO("paleo", "Paleo"),
    PESCETARIAN("pescetarian", "Pescetarian"),
    LACTO_VEGETARIAN("lacto-vegetarian", "Lacto-Vegetarian"),
    OVO_VEGETARIAN("ovo-vegetarian", "Ovo-Vegetarian"),
    WHOLE30("whole30", "Whole30");

    companion object {
        fun fromApiValue(value: String) =
            entries.firstOrNull { it.apiValue == value } ?: NONE
    }
}

//search
data class SearchQuery(
    val query: String,
    val cuisine: String? = null,
    val diet: Diet? = null,
    val mealType: String? = null,
    val maxReadyTime: Int? = null
)

//resource wrapper
sealed class Resource<out T> {
    data class Success<T>(val data: T) : Resource<T>()
    data class Error(val message: String, val cause: Throwable? = null) : Resource<Nothing>()
    data object Loading : Resource<Nothing>()
}
