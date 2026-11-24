package com.example.gamevault.ui.discover

data class DiscoverGameUiModel(
    val id: Int,
    val title: String,
    val rating: Double,
    val coverUrl: String
)

val sampleTrendingGames = listOf(
    DiscoverGameUiModel(
        id = 1,
        title = "Cyberpunk 2077",
        rating = 4.8,
        coverUrl = "https://images.igdb.com/igdb/image/upload/t_cover_big/co7497.jpg"
    ),
    DiscoverGameUiModel(
        id = 2,
        title = "The Witcher 3",
        rating = 4.9,
        coverUrl = "https://images.igdb.com/igdb/image/upload/t_cover_big/co1wyy.jpg"
    ),
    DiscoverGameUiModel(
        id = 3,
        title = "The Legend of Zelda: Breath of the Wild",
        rating = 4.9,
        coverUrl = "https://images.igdb.com/igdb/image/upload/t_cover_big/co3p2d.jpg"
    )
)

val sampleTopRatedGames = listOf(
    DiscoverGameUiModel(
        id = 4,
        title = "The Witcher 3",
        rating = 4.9,
        coverUrl = "https://images.igdb.com/igdb/image/upload/t_cover_big/co1wyy.jpg"
    ),
    DiscoverGameUiModel(
        id = 5,
        title = "Cyberpunk 2077",
        rating = 4.8,
        coverUrl = "https://images.igdb.com/igdb/image/upload/t_cover_big/co7497.jpg"
    ),
    DiscoverGameUiModel(
        id = 6,
        title = "Grand Theft Auto V",
        rating = 5.0,
        coverUrl = "https://images.igdb.com/igdb/image/upload/t_cover_big/co2lbd.jpg"
    )
)

val sampleGames = listOf(
    DiscoverGameUiModel(
        id = 1,
        title = "Cyberpunk 2077",
        rating = 4.8,
        coverUrl = "https://images.igdb.com/igdb/image/upload/t_cover_big/co7497.jpg",
    ),
    DiscoverGameUiModel(
        id = 2,
        title = "The Witcher 3: Wild Hunt",
        rating = 4.9,
        coverUrl = "https://images.igdb.com/igdb/image/upload/t_cover_big/co1wyy.jpg",
    ),
    DiscoverGameUiModel(
        id = 3,
        title = "Elden Ring",
        rating = 4.9,
        coverUrl = "https://images.igdb.com/igdb/image/upload/t_cover_big/co4jni.jpg",
    ),
    DiscoverGameUiModel(
        id = 4,
        title = "Baldur's Gate 3",
        rating = 4.9,
        coverUrl = "https://images.igdb.com/igdb/image/upload/t_cover_big/co670h.jpg",
    ),
    DiscoverGameUiModel(
        id = 5,
        title = "Red Dead Redemption 2",
        rating = 4.9,
        coverUrl = "https://images.igdb.com/igdb/image/upload/t_cover_big/co1q1f.jpg",
    ),
    DiscoverGameUiModel(
        id = 6,
        title = "Hades II",
        rating = 4.8,
        coverUrl = "https://images.igdb.com/igdb/image/upload/t_cover_big/co795c.jpg",
    ),
    DiscoverGameUiModel(
        id = 7,
        title = "God of War Ragnarök",
        rating = 4.8,
        coverUrl = "https://images.igdb.com/igdb/image/upload/t_cover_big/co5s5v.jpg",
    ),
    DiscoverGameUiModel(
        id = 8,
        title = "Hollow Knight",
        rating = 4.8,
        coverUrl = "https://images.igdb.com/igdb/image/upload/t_cover_big/co1rgi.jpg",
    ),
    DiscoverGameUiModel(
        id = 9,
        title = "Celeste",
        rating = 4.7,
        coverUrl = "https://images.igdb.com/igdb/image/upload/t_cover_big/co1x7d.jpg",
    ),
    DiscoverGameUiModel(
        id = 10,
        title = "Stardew Valley",
        rating = 4.8,
        coverUrl = "https://images.igdb.com/igdb/image/upload/t_cover_big/xph1c.jpg",
    ),
    DiscoverGameUiModel(
        id = 11,
        title = "Ghost of Tsushima",
        rating = 4.8,
        coverUrl = "https://images.igdb.com/igdb/image/upload/t_cover_big/co2crb.jpg",
    ),
    DiscoverGameUiModel(
        id = 12,
        title = "Dave the Diver",
        rating = 4.6,
        coverUrl = "https://images.igdb.com/igdb/image/upload/t_cover_big/co682f.jpg",
    )
)