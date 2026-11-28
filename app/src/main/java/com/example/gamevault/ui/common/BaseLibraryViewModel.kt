package com.example.gamevault.ui.common

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.gamevault.data.repostiory.GameRepository
import com.example.gamevault.ui.model.GameUiModel
import kotlinx.coroutines.launch
import kotlin.coroutines.cancellation.CancellationException

abstract class BaseLibraryViewModel(
    protected val repository: GameRepository
) : ViewModel() {

    fun addGameToLibrary(
        game: GameUiModel,
        onSuccess: (message: String) -> Unit,
        onError: (message: String) -> Unit
    ) {
        viewModelScope.launch {
            try {
                repository.addGameToLibrary(game)
                onSuccess("${game.title} added to library")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                onError(e.message ?: "Failed to add ${game.title}")
            }
        }
    }

    fun removeGameFromLibrary(
        game: GameUiModel,
        onSuccess: (message: String) -> Unit,
        onError: (message: String) -> Unit
    ) {
        viewModelScope.launch {
            try {
                repository.removeGameFromLibrary(game.id)
                onSuccess("${game.title} removed from library")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                onError(e.message ?: "Failed to remove ${game.title}")
            }
        }
    }
}
