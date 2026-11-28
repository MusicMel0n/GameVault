package com.example.gamevault.ui.discover

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.gamevault.ui.theme.GameVaultTheme
import com.example.gamevault.R
import com.example.gamevault.data.local.AppDatabase
import com.example.gamevault.data.local.GameDao
import com.example.gamevault.data.remote.IgdbClient
import com.example.gamevault.data.repostiory.GameRepository
import com.example.gamevault.ui.components.GameCard
import java.util.Collections.emptyList
import androidx.compose.ui.platform.LocalContext
import com.example.gamevault.ui.details.DetailsScreen
import com.example.gamevault.ui.model.GameUiModel

@Composable
fun DiscoverScreen(
    modifier: Modifier = Modifier,
    onGameClick: (GameUiModel) -> Unit = {},
    viewModel: DiscoverViewModel = run {
        val context = LocalContext.current.applicationContext
        viewModel {
            val database = AppDatabase.getDatabase(context)
            val repository = GameRepository(
                api = IgdbClient.api,
                gameDao = database.gameDao()
            )
            DiscoverViewModel(repository)
        }
    }
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    LaunchedEffect(uiState.userMessage) {
        uiState.userMessage?.let { message ->
            Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
            viewModel.onMessageShown()
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp)
    ) {
        DiscoverSearchBar(
            query = uiState.searchQuery,
            onQueryChange = { viewModel.onSearch(it) },
            onFilterClick = { /* We will hook up filters later */ }
        )

        Spacer(modifier = Modifier.height(40.dp))

        //Reference: GenAI see prompt (05)
        if(uiState.searchQuery.isNotBlank()) {
            when {
                uiState.isSearching -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(200.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }
                uiState.searchError != null -> {
                    Text(
                        text = stringResource(R.string.error_prefix, uiState.searchError ?: ""),
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                }
                uiState.searchResults.isEmpty() -> {
                    Text(
                        text = stringResource(R.string.no_games_found, uiState.searchQuery),
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                }
                else -> {
                    LazyVerticalGrid(
                        columns = GridCells.Adaptive(minSize = 150.dp),
                        contentPadding = PaddingValues(16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(uiState.searchResults, key = { it.id }) { game ->
                            GameCard(
                                game = game,
                                modifier = Modifier.fillMaxWidth(),
                                isInLibrary = game.id in uiState.savedGameIds,
                                onAddClick = { game -> viewModel.onAddGameClick(game) },
                                onRemoveClick = { game -> viewModel.onRemoveGameClick(game) },
                                onGameClick = onGameClick
                            )
                        }
                    }
                }
            }
        } else {
            when {
                uiState.isLoadingTrending -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(200.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }
                uiState.trendingError != null -> {
                    Text(
                        text = stringResource(R.string.error_prefix, uiState.trendingError ?: ""),
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                }
                else -> {
                    GameCarousel(
                        sectionTitle = stringResource(R.string.trending_games),
                        games = uiState.trendingGames,
                        savedGameIds = uiState.savedGameIds,
                        onAddClick = { game -> viewModel.onAddGameClick(game) },
                        onGameClick = onGameClick,
                        onRemoveClick = { game -> viewModel.onRemoveGameClick(game) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(40.dp))

            when {
                uiState.isLoadingTopRated -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(200.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }
                uiState.topRatedError != null -> {
                    Text(
                        text = stringResource(R.string.error_prefix, uiState.topRatedError ?: ""),
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                }
                else -> {
                    GameCarousel(
                        sectionTitle = stringResource(R.string.top_rated),
                        games = uiState.topRatedGames,
                        savedGameIds = uiState.savedGameIds,
                        onAddClick = { game -> viewModel.onAddGameClick(game) },
                        onGameClick = onGameClick,
                        onRemoveClick = { game -> viewModel.onRemoveGameClick(game) }
                    )
                }
            }
        }
    }
}

//Reference: GenAI see prompt (02)
@Composable
fun DiscoverSearchBar (
    query: String,
    onQueryChange: (String) -> Unit,
    onFilterClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    TextField(
        value = query,
        onValueChange = onQueryChange,
        singleLine = true,
        placeholder = {
            Text(
                text = stringResource(R.string.search_games),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 15.sp
            )
        },
        leadingIcon = {
            IconButton(onClick = onFilterClick) {
                Icon (
                    painter = painterResource(id = R.drawable.ic_filter),
                    contentDescription = stringResource(R.string.filter_games),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        trailingIcon = {
            Icon(
                painter = painterResource(id = R.drawable.ic_search),
                contentDescription = stringResource(R.string.search),
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        },
        shape = CircleShape,
        colors = TextFieldDefaults.colors(
            focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            focusedIndicatorColor = Color.Transparent,
            unfocusedIndicatorColor = Color.Transparent,
            focusedTextColor = MaterialTheme.colorScheme.onSurface,
            unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
            cursorColor = MaterialTheme.colorScheme.primary
        ),
        modifier = modifier
            .fillMaxWidth()
            .height(54.dp)
    )
}

//Reference: GenAI see prompt (03)
@Composable
fun GameCarousel(
    sectionTitle: String,
    games: List<GameUiModel>,
    savedGameIds: Set<Int>,
    onAddClick: (GameUiModel) -> Unit,
    onRemoveClick: (GameUiModel) -> Unit,
    onGameClick: (GameUiModel) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        Text(
            text = sectionTitle,
            color = MaterialTheme.colorScheme.onBackground,
            fontSize = 18.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(horizontal = 16.dp)
        )

        Spacer(modifier = Modifier.height(20.dp))

        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(games) {
                game -> GameCard(
                        game = game,
                        isInLibrary = game.id in savedGameIds,
                        onAddClick = onAddClick,
                        onRemoveClick = onRemoveClick,
                        onGameClick = onGameClick
                    )
            }
        }
    }
}