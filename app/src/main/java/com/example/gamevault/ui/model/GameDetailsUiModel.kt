package com.example.gamevault.ui.model

data class GameDetailsUiModel (
    val id: Int,
    val title: String,
    val rating: Double,
    val status: String? = null,
    val userRating: Double? = null,
    val coverUrl: String,
    val bannerUrl: String?,
    val releaseYear: String,
    val developer: String,
    val genres: List<String> = emptyList(),
    val description: String? = "",
)