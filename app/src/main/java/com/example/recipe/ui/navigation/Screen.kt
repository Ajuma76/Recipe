package com.example.recipe.ui.navigation


/**
 * Sealed class representing every navigation destination in the app.
 * Each object/class holds its route string and any typed arguments.
 */

sealed class Screen(val route: String) {

    // ── Bottom Nav destinations
     object Home: Screen("home")
     object Search: Screen("search")
     object Favorites: Screen("favorites")
     object  MealPlan : Screen("meal_plan")
     object  Settings : Screen("setting")

    // ── Detail screen
     object RecipeDetail : Screen("recipe_detail/{recipeId}") {
        const val ARG_RECIPE_ID = "recipeId"
        fun createRoute(recipeId: Int) = "recipe_detail/$recipeId"
    }
    // ── Bottom nav items (order defines tab order)
    companion object {
        val bottomNavItems = listOf(Home, Search, MealPlan, Favorites, Settings)
    }
}