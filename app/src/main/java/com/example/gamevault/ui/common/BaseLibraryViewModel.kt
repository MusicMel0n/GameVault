package com.example.gamevault.ui.common

import android.annotation.SuppressLint
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.gamevault.R
import com.example.gamevault.data.repostiory.GameRepository
import com.example.gamevault.ui.model.GameUiModel
import com.example.gamevault.util.UiText
import kotlinx.coroutines.launch
import kotlin.coroutines.cancellation.CancellationException

abstract class BaseLibraryViewModel(
    protected val repository: GameRepository
) : ViewModel() {

    fun addGameToLibrary(
        game: GameUiModel,
        onSuccess: (message: UiText) -> Unit,
        onError: (message: UiText) -> Unit
    ) {
        viewModelScope.launch {
            try {
                repository.addGameToLibrary(game)
                onSuccess(UiText.StringResource(R.string.added_to_library, game.title))
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                onError((e.message ?: UiText.StringResource(R.string.failed_to_add, game.title)) as UiText)
            }
        }
    }

    fun removeGameFromLibrary(
        game: GameUiModel,
        onSuccess: (message: UiText) -> Unit,
        onError: (message: UiText) -> Unit
    ) {
        viewModelScope.launch {
            try {
                repository.removeGameFromLibrary(game.id)
                onSuccess(UiText.StringResource(R.string.removed_from_library, game.title))
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                onError((e.message ?: UiText.StringResource(R.string.failed_to_remove, game.title)) as UiText)
            }
        }
    }
}
