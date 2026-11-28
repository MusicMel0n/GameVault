package com.example.gamevault.ui.stats

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.gamevault.data.repostiory.GameRepository
import com.example.gamevault.ui.model.GameUiModel
import com.example.gamevault.ui.model.toUiModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.Locale

data class StatsUiState(
    val gamesInLibrary: List<GameUiModel> = emptyList(),
    val totalGames: Int = 0,
    val gamesCompleted: Int = 0,
    val avgRatingText: String = "0.0",
    val currentlyPlaying: Int = 0,
    val completedPercent: Int = 0,
    val playingPercent: Int = 0,
    val backlogPercent: Int = 0
)

class StatsViewModel(
    private val repository: GameRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(StatsUiState())
    val uiState: StateFlow<StatsUiState> = _uiState.asStateFlow()

    //Reference: GenAI see prompt (14)
    init {
        viewModelScope.launch {
            repository.getGamesInLibrary().collect { entities ->
                val uiModels = entities.map { it.toUiModel() }
                val total = uiModels.size
                val completedCount = uiModels.count { it.status.equals("Completed", ignoreCase = true) }
                val playingCount = uiModels.count { it.status.equals("Playing", ignoreCase = true) }
                val backlogCount = uiModels.count { it.status.equals("Backlog", ignoreCase = true) }

                val ratedGames = uiModels.filter { (it.userRating ?: 0.0) > 0.0 }
                val ratings = ratedGames.map { it.userRating?: 0.0 }
                val avgRating = if (ratings.isNotEmpty()) {
                    String.format(Locale.US, "%.1f", ratings.average())
                } else {
                    "0.0"
                }

                val (compPct, playPct, backPct) = if (total > 0) {
                    val c = (completedCount * 100) / total
                    val p = (playingCount * 100) / total
                    val b = (backlogCount * 100) / total
                    Triple(c, p, b)
                } else {
                    Triple(0, 0, 0)
                }

                _uiState.update { current ->
                    current.copy(
                        gamesInLibrary = uiModels,
                        totalGames = total,
                        gamesCompleted = completedCount,
                        avgRatingText = avgRating,
                        currentlyPlaying = playingCount,
                        completedPercent = compPct,
                        playingPercent = playPct,
                        backlogPercent = backPct
                    )
                }
            }
        }
    }
}