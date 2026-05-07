package com.example.recipe.ui.favorites

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.recipe.domain.usecases.GetFavoritesUseCase
import com.example.recipe.ui.common.FavoritesUiState
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

class FavoritesViewModel (
    getFavoritesUseCase: GetFavoritesUseCase
): ViewModel() {

    val uiState : StateFlow<FavoritesUiState> = getFavoritesUseCase()
        .map { favorites ->
            if (favorites.isEmpty()) FavoritesUiState.Empty
            else FavoritesUiState.Success(favorites)
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = FavoritesUiState.Loading
        )
}