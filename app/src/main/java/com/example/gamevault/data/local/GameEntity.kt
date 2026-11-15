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
    val platform: String,
    val status: String,
    val rating: Float,
    val coverUrl: String,
    val dateAdded: Long
)