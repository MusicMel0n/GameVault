package com.example.gamevault.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import com.example.gamevault.ui.components.GameVaultBottomBar
import com.example.gamevault.ui.details.DetailsScreen
import com.example.gamevault.ui.discover.DiscoverScreen
import com.example.gamevault.ui.library.LibraryScreen
import com.example.gamevault.ui.model.GameUiModel
import com.example.gamevault.ui.navigation.BottomNavItem
import com.example.gamevault.ui.stats.StatsScreen

//Reference: GenAI see prompt (04)
@Composable
fun MainAppScreen() {
    //Reference: GenAI see prompt (12)
    var selectedTab by rememberSaveable { mutableStateOf(BottomNavItem.Discover) }
    var selectedGame by remember { mutableStateOf<GameUiModel?>(null) }

    if (selectedGame != null) {
        DetailsScreen(
            game = selectedGame!!,
            onBackClick = { selectedGame = null }
        )
    } else {
        Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
            bottomBar = {
                GameVaultBottomBar(
                    selectedTab = selectedTab,
                    onTabSelected = { selectedTab = it }
                )
            }
        ) { innerPadding ->
            Box(modifier = Modifier.padding(innerPadding)) {
                when (selectedTab) {
                    BottomNavItem.Discover -> DiscoverScreen(
                        onGameClick = { selectedGame = it }
                    )
                    BottomNavItem.Library -> LibraryScreen(
                        onGameClick = { selectedGame = it }
                    )
                    BottomNavItem.Stats -> { StatsScreen() }
                }
            }
        }
    }
}