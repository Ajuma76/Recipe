package com.example.recipe.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import com.example.recipe.RecipeApplication
import com.example.recipe.ui.navigation.RecipeNavHost
import com.example.recipe.ui.theme.RecipeTheme


/**
 * Root composable set in MainActivity.
 *
 * Responsibilities:
 *  1. Resolves [AppContainer] from the Application context.
 *  2. Provides it via [LocalAppContainer] so every screen can access it.
 *  3. Collects the dark-mode preference and applies [RecipeTheme].
 *  4. Renders [RecipeNavHost].
 */

@Composable
fun RecipeAppRoot() {
    val context = LocalContext.current
    val container = (context.applicationContext as RecipeApplication).container

    val prefs by container.getUserPreferencesUseCase().collectAsState(initial = null)
    val darkMode = prefs?.darkModeEnabled ?: false

    RecipeTheme(darkTheme = darkMode) {
        RecipeNavHost()
    }

}
