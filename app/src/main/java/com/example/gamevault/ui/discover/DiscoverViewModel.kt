package com.example.gamevault.ui.discover

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.gamevault.data.repostiory.GameRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch


//Reference: GenAI see prompt (07)
data class DiscoverUiState(
    val trendingGames: List<DiscoverGameUiModel> = emptyList(),
    val isLoadingTrending: Boolean = true,
    val trendingError: String? = null
)

class DiscoverViewModel(
    private val repository: GameRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(DiscoverUiState())
    val uiState: StateFlow<DiscoverUiState> = _uiState.asStateFlow()

    init {
        loadTrendingGames()
    }

    fun loadTrendingGames() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingTrending = true, trendingError = null) }
            try {
                val games = repository.getTrendingGames()
                _uiState.update {
                    it.copy(
                        trendingGames = games,
                        isLoadingTrending = false
                    )
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoadingTrending = false,
                        trendingError = e.message ?: "Failed to load trending games"
                    )
                }
            }
        }
    }
}