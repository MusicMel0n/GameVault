package com.example.gamevault.data.repostiory

import com.example.gamevault.data.local.GameDao
import com.example.gamevault.data.local.GameEntity
import com.example.gamevault.data.remote.IgdbApiService
import com.example.gamevault.data.remote.IgdbClient
import com.example.gamevault.data.remote.IgdbGameDto
import com.example.gamevault.data.remote.IgdbImageDto
import com.example.gamevault.data.remote.toApicalypseBody
import com.example.gamevault.ui.model.GameDetailsUiModel
import com.example.gamevault.ui.model.GameUiModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.Instant
import java.time.ZoneOffset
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

    //Reference: GenAI see prompt (17)
    suspend fun getSimilarGames(gameId: Int): List<GameUiModel> {
        val idQuery = """
            fields similar_games;
            where id = $gameId;
        """.toApicalypseBody()

        val similarIds = api.queryGames(idQuery)
            .firstOrNull()
            ?.similarGames
            .orEmpty()
            .distinct()
            .take(15)

        if (similarIds.isEmpty()) return emptyList()

        val detailsQuery = """
            fields name, rating, aggregated_rating, cover.url;
            where id = (${similarIds.joinToString(",")});
            limit 15;
        """.toApicalypseBody()

        return api.queryGames(detailsQuery)
            .map { it.toUiModel() }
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

    suspend fun getGameDetails(gameId: Int): GameDetailsUiModel? {
        val body = """
        fields name, rating, aggregated_rating,
               summary, first_release_date,
               cover.url, artworks.url, screenshots.url,
               genres.name, involved_companies.company.name, involved_companies.developer;
        where id = $gameId;
        limit 1;
    """.toApicalypseBody()

        return api.queryGames(body).firstOrNull()?.toDetailsUiModel()
    }

    //Reference: GenAI see prompt (13)
    private fun IgdbGameDto.toDetailsUiModel(): GameDetailsUiModel {
        val coverUrl = convertUrl(cover?.url)

        val rawBanner = artworks?.firstOrNull()?.url ?: screenshots?.firstOrNull()?.url
        val bannerUrl = convertUrl(rawBanner, "t_screenshot_big").ifBlank { null }

        val releaseYear = firstReleaseDate?.let { epochSeconds ->
            Instant.ofEpochSecond(epochSeconds)
                .atZone(ZoneOffset.UTC)
                .year
                .toString()
        }.orEmpty()

        val developer = involvedCompanies
            ?.firstOrNull { it.developer == true }
            ?.company
            ?.name
            ?: involvedCompanies
                ?.firstOrNull()
                ?.company
                ?.name
                .orEmpty()

        val genreNames = genres
            ?.mapNotNull { it.name?.takeIf { genre -> genre.isNotBlank() } }
            ?.take(3)
            .orEmpty()

        val rawScore = rating ?: aggregatedRating ?: 0.0
        val fiveStarRating = String.format(Locale.US, "%.1f", rawScore / 20.0).toDouble()

        return GameDetailsUiModel(
            id = id,
            title = name.orEmpty(),
            rating = fiveStarRating,
            status = null,
            userRating = null,
            coverUrl = coverUrl,
            bannerUrl = bannerUrl,
            releaseYear = releaseYear,
            developer = developer,
            genres = genreNames,
            description = summary.orEmpty()
        )
    }

    fun convertUrl(rawUrl: String?, imageSize: String = "t_cover_big"): String {
        if (rawUrl.isNullOrBlank()) return ""

        val withScheme = if (rawUrl.startsWith("//")) {
            "https:$rawUrl"
        } else {
            rawUrl
        }

        return withScheme.replace("t_thumb", imageSize)
    }

    fun getGameFromLibrary(igdbId: Int): Flow<GameEntity?> {
        return gameDao.getGameById(igdbId)
    }

    suspend fun updateGameStatus(gameId: Int, status: String) {
        gameDao.updateGameStatus(gameId, status)
    }

    suspend fun updateUserRating(gameId: Int, rating: Double) {
        gameDao.updateUserRating(gameId, rating)
    }

}