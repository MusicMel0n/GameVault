package com.example.gamevault.ui.model

import com.example.gamevault.data.local.GameEntity
data class GameUiModel(
    val id: Int,
    val title: String,
    val rating: Double,
    val status: String? = "Backlog",
    val userRating: Double? = null,
    val coverUrl: String
)

fun GameEntity.toUiModel(): GameUiModel = GameUiModel(
    id = igdbID,
    title = title,
    rating = rawgRating,
    status = status,
    userRating = rating,
    coverUrl = coverUrl
)