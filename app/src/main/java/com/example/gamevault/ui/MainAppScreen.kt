package com.example.gamevault.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import com.example.gamevault.ui.components.GameVaultBottomBar
import com.example.gamevault.ui.discover.DiscoverScreen
import com.example.gamevault.ui.library.LibraryScreen
import com.example.gamevault.ui.navigation.BottomNavItem

//Reference: GenAI see prompt (04)
@Composable
fun MainAppScreen() {
    var selectedTab by remember { mutableStateOf(BottomNavItem.Discover) }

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
                BottomNavItem.Discover -> DiscoverScreen()
                BottomNavItem.Library -> LibraryScreen()
                BottomNavItem.Stats -> { /* ProfileScreen() */ }
            }
        }
    }
}