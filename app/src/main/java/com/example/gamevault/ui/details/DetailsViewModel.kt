package com.example.gamevault.ui.details

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.gamevault.data.repostiory.GameRepository
import com.example.gamevault.ui.discover.DiscoverUiState
import com.example.gamevault.ui.model.GameDetailsUiModel
import com.example.gamevault.ui.model.GameUiModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.coroutines.cancellation.CancellationException


data class DetailsUiState(
    val gameDetails: GameDetailsUiModel? = null,
    val isLoadingDetails: Boolean = true,
    val detailsError: String? = null,
    val isInLibrary: Boolean = false,
    val userMessage: String? = null
)
class DetailsViewModel(
    private val repository: GameRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(DetailsUiState())
    val uiState: StateFlow<DetailsUiState> = _uiState.asStateFlow()

    private var detailsJob: Job? = null

    //Reference: GenAI see prompt (13)
    fun loadGameDetails(gameId: Int) {
        detailsJob?.cancel()
        detailsJob = viewModelScope.launch {
            _uiState.update { it.copy(isLoadingDetails = true, detailsError = null) }
            try {
                val details = repository.getGameDetails(gameId)
                if (details == null) {
                    _uiState.update {
                        it.copy(
                            gameDetails = null,
                            isLoadingDetails = false,
                            detailsError = "Game not found"
                        )
                    }
                    return@launch
                }

                repository.getGameFromLibrary(gameId).collect { savedGame ->
                    val isSaved = savedGame != null
                    val mergedDetails = details.copy(
                        status = savedGame?.status,
                        userRating = savedGame?.rating
                    )
                    _uiState.update {
                        it.copy(
                            gameDetails = mergedDetails,
                            isInLibrary = isSaved,
                            isLoadingDetails = false,
                            detailsError = null
                        )
                    }
                }
            } catch (e: Exception) {
                if (e is kotlinx.coroutines.CancellationException) throw e
                _uiState.update {
                    it.copy(
                        isLoadingDetails = false,
                        detailsError = e.message ?: "Failed to load game details"
                    )
                }
            }
        }
    }

    fun onStatusSelected(gameId: Int, newStatus: String) {
        viewModelScope.launch {
            repository.updateGameStatus(gameId, newStatus)
        }
    }

    fun onRatingSelected(igdbId: Int, rating: Double) {
        viewModelScope.launch {
            repository.updateUserRating(igdbId, rating)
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