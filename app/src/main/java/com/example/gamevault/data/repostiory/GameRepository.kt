package com.example.gamevault.data.repostiory

import com.example.gamevault.data.local.GameDao
import com.example.gamevault.data.local.GameEntity
import com.example.gamevault.data.remote.IgdbApiService
import com.example.gamevault.data.remote.IgdbClient
import com.example.gamevault.data.remote.IgdbGameDto
import com.example.gamevault.data.remote.toApicalypseBody
import com.example.gamevault.ui.model.GameUiModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.Locale

//Reference: GenAI see prompt (06)

class GameRepository (
    private val api: IgdbApiService = IgdbClient.api,
    private val gameDao: GameDao
) {
    suspend fun getTrendingGames(): List<GameUiModel> {
        val body = """
            fields name, rating, aggregated_rating, cover.url;
            where rating != null & rating_count > 100 & cover != null;
            sort rating_count desc;
            limit 15;
        """.toApicalypseBody()
        return api.queryGames(body).map { it.toUiModel() }
    }

    suspend fun getTopRatedGames(): List<GameUiModel> {
        val body = """
            fields name, rating, aggregated_rating, total_rating, cover.url;
            where total_rating != null & total_rating_count >= 50 & cover != null;
            sort total_rating desc;
            limit 15;
        """.toApicalypseBody()
        return api.queryGames(body).map { it.toUiModel() }
    }

    suspend fun searchGames(query: String): List<GameUiModel> {
        val sanitized = query.trim().replace("\"", "")
        if (sanitized.isBlank()) return emptyList()

        val body = """
            search "$sanitized";
            fields name, rating, aggregated_rating, cover.url;
            where cover != null;
            limit 20;
        """.toApicalypseBody()

        return api.queryGames(body).map { it.toUiModel() }
    }

    //Converts igdb api response to ui model mappings
    private fun IgdbGameDto.toUiModel(): GameUiModel {
        //Convert IGDB url response to format we need and changes it to high res cover
        val rawUrl = cover?.url.orEmpty()
        val fullUrl = when {
            rawUrl.startsWith("//") -> "https:$rawUrl"
            else -> rawUrl
        }.replace("t_thumb", "t_cover_big")

        // Convert IGDB 0-100 score to 0.0-5.0 scale
        val rawScore = rating ?: aggregatedRating ?: 0.0
        val fiveStarRating = String.format(Locale.US, "%.1f", rawScore / 20.0).toDouble()

        return GameUiModel(
            id = id,
            title = name ?: "Unknown Title",
            rating = fiveStarRating,
            coverUrl = fullUrl
        )
    }

    suspend fun addGameToLibrary(game: GameUiModel) {
        val entity = GameEntity(
            igdbID = game.id,
            title = game.title,
            status = "Backlog",
            rating = 0.0,
            rawgRating = game.rating,
            coverUrl = game.coverUrl ?: "",
            dateAdded = System.currentTimeMillis()
        )
        gameDao.insertGame(entity)
    }

    //Return a set to ensure no duplicates and faster search speeds
    fun getSavedGameIds(): Flow<Set<Int>> {
        return gameDao.getSavedGameIds().map { it.toSet() }
    }

    suspend fun removeGameFromLibrary(igdbId: Int) {
        gameDao.deleteGameById(igdbId)
    }

    fun getGamesInLibrary(): Flow<List<GameEntity>> {
        return gameDao.getAllGames()
    }
}