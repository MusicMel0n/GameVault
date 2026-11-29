package com.example.gamevault.ui

import android.content.Context
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.gamevault.ui.components.GameVaultBottomBar
import com.example.gamevault.ui.details.DetailsScreen
import com.example.gamevault.ui.discover.DiscoverScreen
import com.example.gamevault.ui.library.LibraryScreen
import com.example.gamevault.ui.library.LibraryViewModel
import com.example.gamevault.ui.model.GameUiModel
import com.example.gamevault.ui.navigation.BottomNavItem
import com.example.gamevault.ui.stats.StatsScreen
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.gamevault.data.local.AppDatabase
import com.example.gamevault.data.remote.IgdbClient
import com.example.gamevault.data.repostiory.GameRepository

//Reference: GenAI see prompt (04)
@Composable
fun MainAppScreen() {
    val context: Context = LocalContext.current.applicationContext
    val libraryViewModel: LibraryViewModel = viewModel(
        factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                val database = AppDatabase.getDatabase(context)
                val repository = GameRepository(
                    api = IgdbClient.api,
                    gameDao = database.gameDao()
                )
                return LibraryViewModel(repository) as T
            }
        }
    )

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
                        onGameClick = { selectedGame = it },
                        viewModel = libraryViewModel
                    )
                    BottomNavItem.Stats -> { StatsScreen() }
                }
            }
        }
    }
}