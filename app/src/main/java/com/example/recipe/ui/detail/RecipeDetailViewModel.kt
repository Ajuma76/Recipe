package com.example.recipe.ui.detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.recipe.domain.Resource
import com.example.recipe.domain.usecases.GetRecipeDetailUseCase
import com.example.recipe.domain.usecases.ToggleFavoriteUseCase
import com.example.recipe.ui.common.RecipeDetailUiState
import com.example.recipe.ui.navigation.Screen
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class RecipeDetailViewModel(
    savedStateHandle: SavedStateHandle,
    private val getRecipeDetailUseCase: GetRecipeDetailUseCase,
    private val toggleFavoriteUseCase: ToggleFavoriteUseCase
) : ViewModel() {

    // SavedStateHandle reads the {recipeId} argument directly from the nav back stack
    // This is the modern replacement for reading arguments from backStackEntry manually

    private val recipeId: Int = checkNotNull(savedStateHandle[Screen.RecipeDetail.ARG_RECIPE_ID]) {
        "recipeId argument is missing from SavedStateHandle"
    }

    private val _uiState = MutableStateFlow<RecipeDetailUiState>(RecipeDetailUiState.Loading)
    val uiState : StateFlow<RecipeDetailUiState> = _uiState.asStateFlow()

    init {
        loadDetails()
    }

    fun loadDetails(){
        viewModelScope.launch {
            _uiState.value = RecipeDetailUiState.Loading
            getRecipeDetailUseCase(recipeId).collect { resource ->
                _uiState.value = when (resource) {
                    is Resource.Loading -> RecipeDetailUiState.Loading
                    is Resource.Success -> RecipeDetailUiState.Success(resource.data)
                    is Resource.Error -> RecipeDetailUiState.Error(resource.message)
                }
            }
        }
    }

    fun toggleFavorite(){
        val current = (_uiState.value as? RecipeDetailUiState.Success)?.recipe ?: return
        viewModelScope.launch {
            toggleFavoriteUseCase(current, !current.isFavorite)
            _uiState.value = RecipeDetailUiState.Success(current.copy(isFavorite = !current.isFavorite))
        }
    }
}









