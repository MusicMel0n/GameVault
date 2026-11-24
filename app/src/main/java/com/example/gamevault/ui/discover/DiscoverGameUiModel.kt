package com.example.gamevault.ui.discover

data class DiscoverGameUiModel(
    val id: Int,
    val title: String,
    val rating: Float,
    val coverUrl: String
)

val sampleTrendingGames = listOf(
    DiscoverGameUiModel(
        id = 1,
        title = "Cyberpunk 2077",
        rating = 4.8f,
        coverUrl = "https://images.igdb.com/igdb/image/upload/t_cover_big/co7497.jpg"
    ),
    DiscoverGameUiModel(
        id = 2,
        title = "The Witcher 3",
        rating = 4.9f,
        coverUrl = "https://images.igdb.com/igdb/image/upload/t_cover_big/co1wyy.jpg"
    ),
    DiscoverGameUiModel(
        id = 3,
        title = "The Legend of Zelda: Breath of the Wild",
        rating = 4.9f,
        coverUrl = "https://images.igdb.com/igdb/image/upload/t_cover_big/co3p2d.jpg"
    )
)

val sampleTopRatedGames = listOf(
    DiscoverGameUiModel(
        id = 4,
        title = "The Witcher 3",
        rating = 4.9f,
        coverUrl = "https://images.igdb.com/igdb/image/upload/t_cover_big/co1wyy.jpg"
    ),
    DiscoverGameUiModel(
        id = 5,
        title = "Cyberpunk 2077",
        rating = 4.8f,
        coverUrl = "https://images.igdb.com/igdb/image/upload/t_cover_big/co7497.jpg"
    ),
    DiscoverGameUiModel(
        id = 6,
        title = "Grand Theft Auto V",
        rating = 5.0f,
        coverUrl = "https://images.igdb.com/igdb/image/upload/t_cover_big/co2lbd.jpg"
    )
)