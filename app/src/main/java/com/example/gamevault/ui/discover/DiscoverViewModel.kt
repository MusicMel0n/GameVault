package com.example.gamevault.ui.discover

import androidx.lifecycle.viewModelScope
import com.example.gamevault.R
import com.example.gamevault.data.repostiory.GameRepository
import com.example.gamevault.ui.common.BaseLibraryViewModel
import com.example.gamevault.ui.model.GameUiModel
import com.example.gamevault.util.UiText
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.coroutines.cancellation.CancellationException

//Reference: GenAI see prompt (07)
data class DiscoverUiState(
    val trendingGames: List<GameUiModel> = emptyList(),
    val isLoadingTrending: Boolean = true,
    val trendingError: UiText? = null,

    val topRatedGames: List<GameUiModel> = emptyList(),
    val isLoadingTopRated: Boolean = true,
    val topRatedError: UiText? = null,

    val searchQuery: String = "",
    val searchResults: List<GameUiModel> = emptyList(),
    val isSearching: Boolean = false,
    val searchError: UiText? = null,

    val userMessage: UiText? = null,

    val savedGameIds: Set<Int> = emptySet(),

    val recommendedGames: List<GameUiModel> = emptyList(),
    val recommendedSeed: String? = null,
    val isLoadingRecommended: Boolean = true,
    val recommendedError: UiText? = null
)

private var currentSeedId: Int? = null

class DiscoverViewModel(
    repository: GameRepository
) : BaseLibraryViewModel(repository) {

    private val _uiState = MutableStateFlow(DiscoverUiState())
    val uiState: StateFlow<DiscoverUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            repository.getSavedGameIds().collect { ids ->
                _uiState.update {
                    it.copy(savedGameIds = ids)
                }

                if (currentSeedId == null || currentSeedId !in ids) {
                    loadRecommendedGames(ids)
                }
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
                        trendingError = (e.message ?: UiText.StringResource(R.string.failed_to_load_trending_games)) as UiText?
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
                        topRatedError = (e.message ?: UiText.StringResource(R.string.failed_to_load_top_rated)) as UiText?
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
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isSearching = false,
                        searchError = (e.message ?: UiText.StringResource(R.string.search_failed)) as UiText?
                    )
                }
            }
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

    //Reference: GenAI see prompt (17)
    fun loadRecommendedGames(savedIds: Set<Int> = _uiState.value.savedGameIds) {

        viewModelScope.launch {
            val id = savedIds.randomOrNull()
            currentSeedId = id
            if (id == null || id !in savedIds) {
                _uiState.update {
                    it.copy(
                        recommendedGames = emptyList(),
                        recommendedSeed = null,
                        recommendedError = null,
                        isLoadingRecommended = false
                    )
                }
                return@launch
            }

            _uiState.update { it.copy(isLoadingRecommended = true, recommendedError = null) }
            try {
                val games = repository.getSimilarGames(id)
                _uiState.update {
                    it.copy(
                        recommendedGames = games,
                        isLoadingRecommended = false,
                        recommendedSeed = repository.getGameFromLibrary(id).firstOrNull()?.title
                    )
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoadingRecommended = false,
                        recommendedError = (e.message ?: UiText.StringResource(R.string.failed_to_load_recommended_games)) as UiText?
                    )
                }
            }
        }
    }
}
