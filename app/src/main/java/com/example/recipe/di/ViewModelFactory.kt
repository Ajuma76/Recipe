package com.example.recipe.di


import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.recipe.RecipeApplication
import com.example.recipe.ui.detail.RecipeDetailViewModel
import com.example.recipe.ui.favorites.FavoritesViewModel
import com.example.recipe.ui.home.HomeViewModel
import com.example.recipe.ui.mealPlan.MealPlanViewModel
import com.example.recipe.ui.search.SearchViewModel
import com.example.recipe.ui.settings.SettingsViewModel


/**
 * Centralised ViewModel factory for the entire app.
 *
 * Uses the [viewModelFactory] DSL — the modern, official approach
 * recommended by Google for manual dependency injection.
 *
 * Every ViewModel in the app is registered here with an [initializer] block.
 * The system calls the matching block when a ViewModel is first requested.
 *
 * [APPLICATION_KEY] retrieves the Application instance from [CreationExtras],
 * which is then cast to [com.example.recipe.RecipeApplication]
 * via the [com.example.recipe.ui.RecipeAppRoot] extension function to
 * access our [AppContainer].
 */

object AppViewModelProvider {
    val Factory = viewModelFactory {

        //Home
      initializer {

          val container = recipeApp().container
          HomeViewModel(
              getRandomRecipesUseCase = container.getRandomRecipeUseCase,
              toggleFavoriteUseCase = container.toggleFavoriteUseCase,
              observeConnectivityUseCase = container.observeConnectivityUseCase
          )
      }

        //Search
        initializer {

            val container = recipeApp().container
            SearchViewModel(
                searchRecipesUseCase = container.searchRecipesUseCase,
                observeConnectivityUseCase = container.observeConnectivityUseCase
            )
        }

            //Recipe Detail — uses SavedStateHandle for the recipeId nav argument
        initializer {
               val container = recipeApp().container
            RecipeDetailViewModel(
                    savedStateHandle = createSavedStateHandle(),
                    getRecipeDetailUseCase = container.getRecipeDetailUseCase,
                    toggleFavoriteUseCase = container.toggleFavoriteUseCase
            )
        }

        //meal plan
        initializer {
            val container = recipeApp().container
            MealPlanViewModel(
                getMealPlanUseCase = container.getMealPlanUseCase,
                getUserPreferencesUseCase = container.getUserPreferencesUseCase,
                observeConnectivityUseCase = container.observeConnectivityUseCase
            )

        }

        //favorites
        initializer {
            val container = recipeApp().container
            FavoritesViewModel(
                getFavoritesUseCase = container.getFavoriteUseCase
            )
        }

        //settings
        initializer {
            val container = recipeApp().container
            SettingsViewModel(
                getUserPreferencesUseCase = container.getUserPreferencesUseCase,
                updatePreferencesUseCase = container.updatePreferencesUseCase
            )
        }
    }
}

/**
 * Extension function on [CreationExtras] that retrieves the [Application]
 * instance and casts it to [com.example.recipe.ui.RecipeAppRoot] so we can access [AppContainer].
 *
 * APPLICATION_KEY is a special key provided by the ViewModel system that
 * always resolves to the current Application instance.
 */


fun CreationExtras.recipeApp(): RecipeApplication = (this[APPLICATION_KEY] as RecipeApplication)