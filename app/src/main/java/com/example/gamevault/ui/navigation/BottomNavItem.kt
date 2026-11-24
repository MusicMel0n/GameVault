package com.example.gamevault.ui.navigation

import com.example.gamevault.R

//Reference: GenAI see prompt (04)
enum class BottomNavItem(
    val label: String,
    val iconRes: Int
) {
    Discover("Discover", R.drawable.ic_search),
    Library("Library", R.drawable.ic_library),
    Stats("Stats", R.drawable.ic_stats)
}