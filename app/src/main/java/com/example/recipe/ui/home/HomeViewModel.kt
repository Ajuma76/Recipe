package com.example.recipe.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.recipe.domain.Recipe
import com.example.recipe.domain.Resource
import com.example.recipe.domain.usecases.GetRandomRecipesUseCase
import com.example.recipe.domain.usecases.ObserveConnectivityUseCase
import com.example.recipe.domain.usecases.ToggleFavoriteUseCase
import com.example.recipe.ui.common.HomeUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class HomeViewModel (
    private val getRandomRecipesUseCase: GetRandomRecipesUseCase,
    private val toggleFavoriteUseCase: ToggleFavoriteUseCase,
    observeConnectivityUseCase: ObserveConnectivityUseCase
) : ViewModel(){
    private val _uiState = MutableStateFlow<HomeUiState>(HomeUiState.Loading)
    val uiState : StateFlow<HomeUiState> = _uiState.asStateFlow()

    val isOnline : StateFlow<Boolean> = observeConnectivityUseCase()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = true
        )

    init {
        loadRecipes()
    }

    fun loadRecipes() {
        viewModelScope.launch {
            _uiState.value = HomeUiState.Loading
            getRandomRecipesUseCase().collect { resource ->
                _uiState.value = when(resource) {
                    is Resource.Loading -> HomeUiState.Loading
                    is Resource.Success -> HomeUiState.Success(resource.data)
                    is Resource.Error   -> HomeUiState.Error(resource.message)
                }
            }
        }
    }

    fun toggleFavorite(recipe: Recipe) {
        viewModelScope.launch {
            toggleFavoriteUseCase(recipe, !recipe.isFavorite)
            // Optimistically update list in place
            val current = (_uiState.value as? HomeUiState.Success)?.recipes ?: return@launch
            _uiState.value = HomeUiState.Success(
                current.map { if (it.id == recipe.id) it.copy(isFavorite = !it.isFavorite) else it }
            )
        }
    }

}