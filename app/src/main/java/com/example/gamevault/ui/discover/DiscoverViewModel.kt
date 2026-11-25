package com.example.gamevault.ui.discover

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.gamevault.data.repostiory.GameRepository
import com.example.gamevault.ui.model.GameUiModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.coroutines.cancellation.CancellationException


//Reference: GenAI see prompt (07)
data class DiscoverUiState(
    val trendingGames: List<GameUiModel> = emptyList(),
    val isLoadingTrending: Boolean = true,
    val trendingError: String? = null,

    val topRatedGames: List<GameUiModel> = emptyList(),
    val isLoadingTopRated: Boolean = true,
    val topRatedError: String? = null,

    val searchQuery: String = "",
    val searchResults: List<GameUiModel> = emptyList(),
    val isSearching: Boolean = false,
    val searchError: String? = null,

    val userMessage: String? = null,

    val savedGameIds: Set<Int> = emptySet(),
)

class DiscoverViewModel(
    private val repository: GameRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(DiscoverUiState())
    val uiState: StateFlow<DiscoverUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            repository.getSavedGameIds().collect { ids ->
                _uiState.update { it.copy(savedGameIds = ids) }
            }
        }
        loadTrendingGames()
        loadTopRatedGames()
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

    fun loadTopRatedGames() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingTopRated = true, topRatedError = null) }
            try {
                val games = repository.getTopRatedGames()
                _uiState.update {
                    it.copy(
                        topRatedGames = games,
                        isLoadingTopRated = false
                    )
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoadingTopRated = false,
                        topRatedError = e.message ?: "Failed to load trending games"
                    )
                }
            }
        }
    }

    //Reference: GenAI see prompt (08)
    private var searchJob: Job? = null

    fun onSearch(query: String) {
        _uiState.update { it.copy(searchQuery = query, searchError = null) }

        searchJob?.cancel()

        if (query.isBlank()) {
            _uiState.update {
                it.copy(searchResults = emptyList(), isSearching = false, searchError = null)
            }
            return
        }

        searchJob = viewModelScope.launch {
            delay(350L) // Wait until user pauses typing
            _uiState.update { it.copy(isSearching = true) }
            try {
                val results = repository.searchGames(query)
                _uiState.update {
                    it.copy(searchResults = results, isSearching = false)
                }
            // Ensure cancelling a search job isnt treated as a real search error
            } catch(e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isSearching = false,
                        searchError = e.message ?: "Search failed"
                    )
                }
            }
        }
    }

    fun onAddGameClick(game: GameUiModel) {
        viewModelScope.launch {
            try {
                repository.addGameToLibrary(game)
                _uiState.update { it.copy(userMessage = "${game.title} added to library") }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update { it.copy(userMessage = e.message ?: "Failed to add ${game.title}") }
            }
        }
    }

    fun onRemoveGameClick(game: GameUiModel) {
        viewModelScope.launch {
            try {
                repository.removeGameFromLibrary(game.id)
                _uiState.update { it.copy(userMessage = "${game.title} removed from library") }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(userMessage = e.message ?: "Failed to remove ${game.title}")
                }
            }
        }
    }

    fun onMessageShown() {
        _uiState.update { it.copy(userMessage = null) }
    }
}