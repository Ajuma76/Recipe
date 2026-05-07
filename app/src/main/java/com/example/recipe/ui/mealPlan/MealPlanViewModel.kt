package com.example.recipe.ui.mealPlan

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.recipe.domain.Resource
import com.example.recipe.domain.usecases.GetMealPlanUseCase
import com.example.recipe.domain.usecases.GetUserPreferencesUseCase
import com.example.recipe.domain.usecases.ObserveConnectivityUseCase
import com.example.recipe.ui.common.MealPlanUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.Calendar

class MealPlanViewModel(
    private val getMealPlanUseCase: GetMealPlanUseCase,
    private val getUserPreferencesUseCase: GetUserPreferencesUseCase,
    observeConnectivityUseCase: ObserveConnectivityUseCase
): ViewModel() {

    private val _uiState = MutableStateFlow<MealPlanUiState>(MealPlanUiState.Loading)
    val uiState : StateFlow<MealPlanUiState> = _uiState.asStateFlow()

    val isOnline: StateFlow<Boolean> = observeConnectivityUseCase()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = true,
        )

    private val _selectedDate = MutableStateFlow(todayMidnight())
    val selectedDate : StateFlow<Long> = _selectedDate.asStateFlow()

    init {
        loadMealPlan()
    }

    fun loadMealPlan(){
        viewModelScope.launch {
            _uiState.value = MealPlanUiState.Loading
            val prefs = getUserPreferencesUseCase().first()
            getMealPlanUseCase(
                date = _selectedDate.value,
                targetCalories = prefs.dailyCalorieTarget,
                diet = prefs.preferredDiet.apiValue.ifBlank { null }
            ).collect { resource ->
                _uiState.value = when(resource) {
                    is Resource.Loading -> MealPlanUiState.Loading
                    is Resource.Success -> MealPlanUiState.Success(resource.data)
                    is Resource.Error -> MealPlanUiState.Error(resource.message)
                }
            }
        }
    }

    fun selectDate(date: Long){
        _selectedDate.value = date
        loadMealPlan()
    }

    private fun todayMidnight() : Long {
        val cal = Calendar.getInstance()
        cal.set(Calendar.HOUR_OF_DAY, 0)
        cal.set(Calendar.MINUTE, 0)
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)
        return cal.timeInMillis
    }
}