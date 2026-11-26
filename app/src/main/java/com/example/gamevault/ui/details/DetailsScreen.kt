package com.example.gamevault.ui.details

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.example.gamevault.data.local.AppDatabase
import com.example.gamevault.data.remote.IgdbClient
import com.example.gamevault.data.repostiory.GameRepository
import com.example.gamevault.ui.discover.DiscoverViewModel
import com.example.gamevault.ui.model.GameUiModel
import java.nio.file.WatchEvent

@Composable
fun DetailsScreen(
    modifier: Modifier = Modifier,
    game: GameUiModel,
    onBackClick: () -> Unit = {},
    viewModel: com.example.gamevault.ui.details.DetailsViewModel = run {
        val context = LocalContext.current.applicationContext
        viewModel {
            val database = AppDatabase.getDatabase(context)
            val repository = GameRepository(
                api = IgdbClient.api,
                gameDao = database.gameDao()
            )
            DetailsViewModel(repository)
        }
    }
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    LaunchedEffect(game.id) {
        viewModel.loadGameDetails(game.id)
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Spacer(modifier = Modifier.height(50.dp))
        Button(onClick = onBackClick) {
            Text("Back")
        }

        when {
            uiState.isLoadingDetails -> {
                Text("Loading...")
            }

            uiState.detailsError != null -> {
                Text("Error: ${uiState.detailsError}")
                Button(onClick = { viewModel.loadGameDetails(game.id) }) {
                    Text("Retry")
                }
            }

            uiState.gameDetails != null -> {
                val gameDetails = uiState.gameDetails!!

                AsyncImage(
                    model = gameDetails.coverUrl,
                    contentDescription = gameDetails.title,
                    modifier = Modifier
                        .width(120.dp)
                        .height(170.dp)
                )

                AsyncImage(
                    model = gameDetails.bannerUrl,
                    contentDescription = gameDetails.title,
                    modifier = Modifier
                        .width(280.dp)
                        .height(150.dp)
                )

                Text("Title: ${gameDetails.title}")
                Text("IGDB Rating: ${gameDetails.rating}")
                Text("Year: ${gameDetails.releaseYear}")
                Text("Developer: ${gameDetails.developer}")
                Text("Genres: ${gameDetails.genres.joinToString(", ")}")
                Text("Status: ${gameDetails.status ?: "None"}")
                if(uiState.isInLibrary) {
                    Text("User Rating: ${gameDetails.userRating?.toString() ?: "None"}")
                }
                Text("Summary: ${gameDetails.description}")
            }

            else -> {
                Text("No gameDetails found")
            }
        }
    }
}