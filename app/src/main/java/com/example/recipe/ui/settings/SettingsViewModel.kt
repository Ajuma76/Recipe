package com.example.recipe.ui.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.recipe.domain.AppPreferences
import com.example.recipe.domain.Diet
import com.example.recipe.domain.usecases.GetUserPreferencesUseCase
import com.example.recipe.domain.usecases.UpdatePreferencesUseCase
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SettingsViewModel (
    getUserPreferencesUseCase: GetUserPreferencesUseCase,
    private val updatePreferencesUseCase: UpdatePreferencesUseCase
) : ViewModel() {

    val preferences : StateFlow<AppPreferences?> = getUserPreferencesUseCase()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = null
        )

    fun setDarkMode(enabled: Boolean) = viewModelScope.launch {
        updatePreferencesUseCase.setDarkModeEnabled(enabled)
    }

    fun setNotifications(enabled: Boolean) = viewModelScope.launch {
        updatePreferencesUseCase.setNotificationsEnabled(enabled)
    }

    fun setDiet(diet: Diet) = viewModelScope.launch {
        updatePreferencesUseCase.setPreferredDiet(diet)
    }

    fun setCalorieTarget(calories: Int) = viewModelScope.launch {
        updatePreferencesUseCase.setDailyCalorieTarget(calories)
    }
}