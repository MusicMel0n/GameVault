package com.example.gamevault.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface GameDao {
    @Query("SELECT * FROM games ORDER BY dateAdded DESC")
    fun getAllGames(): Flow<List<GameEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGame(game: GameEntity)

    @Query("SELECT igdbID FROM games")
    fun getSavedGameIds(): Flow<List<Int>>

    @Query("DELETE FROM games WHERE igdbID = :igdbId")
    suspend fun deleteGameById(igdbId: Int)

    @Query("SELECT * FROM games WHERE igdbID = :igdbId")
    fun getGameById(igdbId: Int): Flow<GameEntity?>

    @Query("UPDATE games SET status = :status WHERE igdbID = :gameId")
    suspend fun updateGameStatus(gameId: Int, status: String)

    @Query("UPDATE games SET rating = :rating WHERE igdbId = :igdbId")
    suspend fun updateUserRating(igdbId: Int, rating: Double)
}
