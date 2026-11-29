package com.example.gamevault.ui.details

import androidx.lifecycle.viewModelScope
import com.example.gamevault.R
import com.example.gamevault.data.repostiory.GameRepository
import com.example.gamevault.ui.common.BaseLibraryViewModel
import com.example.gamevault.ui.model.GameDetailsUiModel
import com.example.gamevault.ui.model.GameUiModel
import com.example.gamevault.util.UiText
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class DetailsUiState(
    val gameDetails: GameDetailsUiModel? = null,
    val isLoadingDetails: Boolean = true,
    val detailsError: UiText? = null,
    val isInLibrary: Boolean = false,
    val userMessage: UiText? = null
)

class DetailsViewModel(
    repository: GameRepository
) : BaseLibraryViewModel(repository) {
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
                            detailsError = UiText.StringResource(R.string.game_not_found)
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
                        detailsError = (e.message ?: UiText.StringResource(R.string.failed_to_load_game_details)) as UiText?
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
        addGameToLibrary(
            game = game,
            onSuccess = { msg -> _uiState.update { it.copy(userMessage = msg) } },
            onError = { msg -> _uiState.update { it.copy(userMessage = msg) } }
        )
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
}