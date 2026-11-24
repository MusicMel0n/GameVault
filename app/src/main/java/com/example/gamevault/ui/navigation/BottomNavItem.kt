package com.example.gamevault.ui.navigation

import androidx.annotation.StringRes
import com.example.gamevault.R

//Reference: GenAI see prompt (04)
enum class BottomNavItem(
    @StringRes val labelRes: Int,
    val iconRes: Int
) {
    Discover(R.string.discover, R.drawable.ic_search),
    Library(R.string.library, R.drawable.ic_library),
    Stats(R.string.stats, R.drawable.ic_stats)
}