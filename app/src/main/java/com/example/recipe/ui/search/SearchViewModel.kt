package com.example.recipe.ui.search


import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.recipe.domain.Resource
import com.example.recipe.domain.SearchQuery
import com.example.recipe.domain.usecases.ObserveConnectivityUseCase
import com.example.recipe.domain.usecases.SearchRecipesUseCase
import com.example.recipe.ui.common.SearchUiState
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

class SearchViewModel(
    private val searchRecipesUseCase: SearchRecipesUseCase,
    observeConnectivityUseCase: ObserveConnectivityUseCase
) : ViewModel() {

    private val _query = MutableStateFlow("")
    val query : StateFlow<String> = _query.asStateFlow()

    val isOnline : StateFlow<Boolean> = observeConnectivityUseCase()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = true
        )

    /**
     * Debounced unified search flow.
     * - 400ms debounce prevents spamming the API on each keystroke.
     * - Routes to network (online) or Room FTS5 (offline) inside [SearchRecipesUseCase].
     * - flatMapLatest cancels any in-flight search when the query changes.
     */

    @OptIn(ExperimentalCoroutinesApi::class, FlowPreview::class)
    val uiState: StateFlow<SearchUiState> = _query
        .debounce(400L)
        .distinctUntilChanged()
        .flatMapLatest { query ->
            if (query.isBlank()) {
                flow { emit(SearchUiState.Idle) }
            } else {
                searchRecipesUseCase(SearchQuery(query)).map { resource ->
                    when (resource) {
                        is Resource.Loading -> SearchUiState.Loading
                        is Resource.Success -> {
                            if (resource.data.isEmpty()) SearchUiState.Empty
                            else SearchUiState.Success(resource.data)
                        }
                        is Resource.Error -> SearchUiState.Error(resource.message)
                    }
                }
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = SearchUiState.Idle
        )

    fun onQueryChange(newQuery: String) {
        _query.value = newQuery
    }

    fun clearQuery(){
        _query.value = ""
    }
}