package com.example.gamevault.ui.library

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.gamevault.data.local.GameEntity
import com.example.gamevault.data.repostiory.GameRepository
import com.example.gamevault.ui.model.GameUiModel
import com.example.gamevault.ui.discover.DiscoverUiState
import com.example.gamevault.ui.model.toUiModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.coroutines.cancellation.CancellationException
import android.util.Log

data class LibraryUiState(
    val searchQuery: String = "",
    val gamesInLibrary: List<GameUiModel> = emptyList(),
    val displayedGames: List<GameUiModel> = emptyList(),
    val selectedFilter: String = "All",
    val userMessage: String? = null
)

class LibraryViewModel(
    private val repository: GameRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(LibraryUiState())
    val uiState: StateFlow<LibraryUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            repository.getGamesInLibrary().collect { entities ->
                val uiModels = entities.map { it.toUiModel() }
                _uiState.update { current ->
                    current.copy(
                        gamesInLibrary = uiModels,
                        displayedGames = filterGames(uiModels, current.selectedFilter, current.searchQuery)
                    )
                }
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

    //Reference: GenAI see prompt (10)
    fun onLibrarySearch(query: String) {
        _uiState.update { current ->
            current.copy(
                searchQuery = query,
                displayedGames = filterGames(
                    games = current.gamesInLibrary,
                    statusFilter = current.selectedFilter,
                    searchQuery = query
                )
            )
        }
    }

    fun onStatusChipSelected(status: String) {
        _uiState.update { current ->
            current.copy(
                selectedFilter = status,
                displayedGames = filterGames(
                    games = current.gamesInLibrary,
                    statusFilter = status,
                    searchQuery = current.searchQuery
                )
            )
        }
    }

    private fun filterGames(
        games: List<GameUiModel>,
        statusFilter: String,
        searchQuery: String
    ): List<GameUiModel> {
        // Iterates through all games and returns matching games
        return games.filter { game ->
            // If current filter is 'all' assign true to all games otherwise check if the game matches the current filter
            val matchesStatus = statusFilter == "All" ||
                    game.status.equals(statusFilter, ignoreCase = true)
            // If current search query is blank assign true to all games otherwise check if the query is in the games title
            val matchesQuery = searchQuery.isBlank() ||
                    game.title.contains(searchQuery, ignoreCase = true)

            // Only add game to list if it matches both status and query
            matchesStatus && matchesQuery
        }
    }
}