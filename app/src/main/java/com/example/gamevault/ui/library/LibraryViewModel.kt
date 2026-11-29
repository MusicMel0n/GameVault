package com.example.gamevault.ui.library

import androidx.lifecycle.viewModelScope
import com.example.gamevault.R
import com.example.gamevault.data.local.GameEntity
import com.example.gamevault.data.repostiory.GameRepository
import com.example.gamevault.ui.common.BaseLibraryViewModel
import com.example.gamevault.ui.discover.DiscoverUiState
import com.example.gamevault.ui.model.GameUiModel
import com.example.gamevault.ui.model.toUiModel
import com.example.gamevault.util.UiText
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.coroutines.cancellation.CancellationException

data class LibraryUiState(
    val searchQuery: String = "",
    val gamesInLibrary: List<GameUiModel> = emptyList(),
    val displayedGames: List<GameUiModel> = emptyList(),
    val selectedFilter: String = "All",
    val isGridView: Boolean = true,
    val userMessage: UiText? = null,
    val randomBacklogGame: GameUiModel? = null
)

class LibraryViewModel(
    repository: GameRepository
) : BaseLibraryViewModel(repository) {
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
        removeGameFromLibrary(
            game = game,
            onSuccess = { msg -> _uiState.update { it.copy(userMessage = msg) } },
            onError = { msg -> _uiState.update { it.copy(userMessage = msg) } }
        )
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

    fun pickRandomBacklogGame() {
        val backlogGames = _uiState.value.gamesInLibrary.filter { it.status == "Backlog" }

        if (backlogGames.isEmpty()) {
            _uiState.update {
                it.copy(
                    randomBacklogGame = null,
                    userMessage = UiText.StringResource(R.string.no_games_in_your_backlog_to_pick_from)
                )
            }
            return
        }

        val currentId = _uiState.value.randomBacklogGame?.id
        val candidates = if (backlogGames.size > 1 && currentId != null) {
            backlogGames.filterNot { it.id == currentId }
        } else {
            backlogGames
        }

        _uiState.update {
            it.copy(
                randomBacklogGame = candidates.random(),
                userMessage = null
            )
        }
    }

    fun dismissRandomBacklogGame() {
        _uiState.update {
            it.copy(
                randomBacklogGame = null
            )
        }
    }

    fun toggleViewMode() {
        _uiState.update { current ->
            current.copy(isGridView = !current.isGridView)
        }
    }
}