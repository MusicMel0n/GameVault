package com.example.gamevault.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

//Reference: GenAI see prompt (01)
@Entity(tableName = "games")
data class GameEntity(
    @PrimaryKey(autoGenerate = true)
    val gameID: Long = 0L,
    val igdbID: Int,
    val title: String,
    val status: String,
    val rating: Double,
    val rawgRating: Double = 0.0,
    val coverUrl: String,
    val dateAdded: Long
)