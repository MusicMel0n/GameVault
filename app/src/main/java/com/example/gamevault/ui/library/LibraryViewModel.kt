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

data class LibraryUiState(
    val gamesInLibrary: List<GameUiModel> = emptyList(),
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
                _uiState.update { it.copy(gamesInLibrary = uiModels) }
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