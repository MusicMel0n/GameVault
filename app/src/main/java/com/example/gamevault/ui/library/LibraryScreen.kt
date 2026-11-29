package com.example.gamevault.ui.library

import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.example.gamevault.R
import com.example.gamevault.data.local.AppDatabase
import com.example.gamevault.data.remote.IgdbClient
import com.example.gamevault.data.repostiory.GameRepository
import com.example.gamevault.ui.components.GameCard
import com.example.gamevault.ui.components.GameSearchBar
import com.example.gamevault.ui.model.GameUiModel
import com.example.gamevault.ui.sensor.ShakeDetector
import com.example.gamevault.ui.theme.StarGold

private val LibraryFilters = listOf("All", "Playing", "Backlog", "Completed")

private fun getFilterLabelRes(filter: String): Int = when (filter) {
    "All" -> R.string.filter_all
    "Playing" -> R.string.filter_playing
    "Backlog" -> R.string.filter_backlog
    "Completed" -> R.string.filter_completed
    else -> R.string.filter_all
}

@Composable
fun LibraryScreen(
    modifier: Modifier = Modifier,
    onGameClick: (GameUiModel) -> Unit = {},
    viewModel: LibraryViewModel = run {
        val context = LocalContext.current.applicationContext
        viewModel {
            val database = AppDatabase.getDatabase(context)
            val repository = GameRepository(
                api = IgdbClient.api,
                gameDao = database.gameDao()
            )
            LibraryViewModel(repository)
        }
    }
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    var selectedFilter by rememberSaveable { mutableStateOf(uiState.selectedFilter) }

    ShakeDetector(
        enabled = uiState.randomBacklogGame == null,
        onShake = {
            viewModel.pickRandomBacklogGame()
        }
    )

    uiState.randomBacklogGame?.let { pickedGame ->
        RandomBacklogDialog(
            game = pickedGame,
            onOpenDetails = { game ->
                onGameClick(game)
            },
            onShakeAgain = {
                viewModel.pickRandomBacklogGame()
            },
            onDismiss = {
                viewModel.dismissRandomBacklogGame()
            }
        )
    }

    LaunchedEffect(uiState.userMessage) {
        uiState.userMessage?.let { message ->
            Toast.makeText(context, message.asString(context), Toast.LENGTH_SHORT).show()
            viewModel.onMessageShown()
        }
    }

    // Ensures all games displayed when u leave and go back to library screen
    LaunchedEffect(Unit) {
        viewModel.onStatusChipSelected(selectedFilter)
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp)
    ) {
        Text(
            text = stringResource(R.string.my_library),
            color = MaterialTheme.colorScheme.onBackground,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )

        Text(
            text = stringResource(R.string.games_count, uiState.gamesInLibrary.size),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.bodySmall,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(14.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            GameSearchBar(
                query = uiState.searchQuery,
                onQueryChange = { viewModel.onLibrarySearch(it) },
                modifier = Modifier.weight(1f),
            )

            IconButton(onClick = { viewModel.toggleViewMode() }) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_grid_view),
                    contentDescription = stringResource(R.string.grid_view),
                    tint = if (uiState.isGridView) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(30.dp)
                )
            }

            IconButton(onClick = { viewModel.toggleViewMode() }) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_list_view),
                    contentDescription = stringResource(R.string.list_view),
                    tint = if (uiState.isGridView) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(35.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(25.dp))

        //Reference: GenAI see prompt (09)
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            items(LibraryFilters) { filter ->
                val isSelected = selectedFilter == filter
                Surface(
                    shape = CircleShape,
                    color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainer,
                    modifier = Modifier
                        .clip(CircleShape)
                        .clickable {
                            selectedFilter = filter
                            viewModel.onStatusChipSelected(selectedFilter)
                        }
                ) {
                    Text(
                        text = stringResource(getFilterLabelRes(filter)),
                        color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 14.sp,
                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 9.dp)
                    )
                }
            }
        }

        if (uiState.isGridView) {
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 150.dp),
                contentPadding = PaddingValues(16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(15.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(uiState.displayedGames, key = { it.id }) { game ->
                    GameCard(
                        game = game,
                        modifier = Modifier.fillMaxWidth(),
                        isInLibrary = true,
                        onRemoveClick = { game -> viewModel.onRemoveGameClick(game) },
                        onGameClick = onGameClick
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(uiState.displayedGames, key = { it.id }) { game ->
                    //Reference: GenAI see prompt (11)

                    //Keeps track of the cards position
                    val dismissState = rememberSwipeToDismissBoxState(
                        // Only change state when the card has been swiped 40% of its width to the left
                        positionalThreshold = { totalDistance -> totalDistance * 0.4f }
                    )

                    SwipeToDismissBox(
                        state = dismissState,
                        enableDismissFromStartToEnd = false,
                        enableDismissFromEndToStart = true,
                        //When the card is swiped from the end to the start we remove game
                        onDismiss = { direction ->
                            if (direction == SwipeToDismissBoxValue.EndToStart) {
                                viewModel.onRemoveGameClick(game)
                            }
                        },
                        backgroundContent = {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(MaterialTheme.colorScheme.errorContainer)
                                    .padding(horizontal = 20.dp),
                                contentAlignment = Alignment.CenterEnd
                            ) {
                                Icon(
                                    painter = painterResource(R.drawable.ic_delete),
                                    contentDescription = stringResource(R.string.remove_game),
                                    tint = MaterialTheme.colorScheme.onErrorContainer
                                )
                            }
                        }
                    ) {
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(100.dp),
                            onClick = { onGameClick(game) }
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp)
                            ) {
                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxHeight()
                                ) {
                                    Text(
                                        text = game.title,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )

                                    Spacer(Modifier.weight(1f))

                                    Row(
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            painter = painterResource(id = R.drawable.ic_star_outline),
                                            contentDescription = stringResource(R.string.star),
                                            tint = StarGold,
                                            modifier = Modifier.size(18.dp)
                                        )

                                        val yoursText = stringResource(R.string.yours)
                                        val ratingAnnotatedString = buildAnnotatedString {
                                            withStyle(SpanStyle(fontSize = 15.sp)) {
                                                append(" ${game.rating}")
                                            }
                                            withStyle(SpanStyle(fontSize = 12.sp)) {
                                                append(" ")
                                                append("${game.userRating}")
                                                append(" ")
                                                append(yoursText)
                                            }
                                        }

                                        Text(
                                            text = ratingAnnotatedString,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            fontSize = 15.sp,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.width(10.dp))

                                AsyncImage(
                                    model = game.coverUrl,
                                    contentDescription = game.title,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .size(width = 60.dp, height = 80.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RandomBacklogDialog(
    game: GameUiModel,
    onOpenDetails: (GameUiModel) -> Unit,
    onShakeAgain: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        title = {
            Text(
                text = stringResource(R.string.random_backlog_pick),
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = game.title,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onDismiss()
                    onOpenDetails(game)
                }
            ) {
                Text(stringResource(R.string.open_details))
            }
        },
        dismissButton = {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TextButton(onClick = onShakeAgain) {
                    Text(stringResource(R.string.roll_again))
                }
                TextButton(onClick = onDismiss) {
                    Text(stringResource(R.string.close))
                }
            }
        }
    )
}

