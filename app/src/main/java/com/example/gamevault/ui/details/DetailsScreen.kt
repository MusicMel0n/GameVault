package com.example.gamevault.ui.details

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButtonDefaults.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.example.gamevault.R
import com.example.gamevault.data.local.AppDatabase
import com.example.gamevault.data.remote.IgdbClient
import com.example.gamevault.data.repostiory.GameRepository
import com.example.gamevault.ui.discover.DiscoverViewModel
import com.example.gamevault.ui.model.GameUiModel
import java.nio.file.WatchEvent

private val LibraryFilters = listOf("Playing", "Backlog", "Completed")
@Composable
fun DetailsScreen(
    modifier: Modifier = Modifier,
    game: GameUiModel,
    onBackClick: () -> Unit = {},
    viewModel: DetailsViewModel = run {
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
    val backgroundColor = MaterialTheme.colorScheme.background
    var selectedFilter by remember(game.id) { mutableStateOf(game.status) }
    var selectedRating by remember(game.id) {
        mutableDoubleStateOf(uiState.gameDetails?.userRating ?: 0.0)
    }


    LaunchedEffect(uiState.gameDetails?.userRating) {
        uiState.gameDetails?.userRating?.let {
            selectedRating = it
        }
    }

    LaunchedEffect(uiState.gameDetails?.status) {
        uiState.gameDetails?.status?.let {
            selectedFilter = it
        }
    }

    LaunchedEffect(game.id) {
        viewModel.loadGameDetails(game.id)
    }

    val context = LocalContext.current
    LaunchedEffect(uiState.userMessage) {
        uiState.userMessage?.let { message ->
            Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
            viewModel.onMessageShown()
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(backgroundColor)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
        ) {
            when {
                uiState.isLoadingDetails -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(200.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }

                uiState.detailsError != null -> {
                    Text(
                        text = "Error: ${uiState.detailsError}",
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.padding(16.dp)
                    )
                }

                uiState.gameDetails != null -> {
                    val gameDetails = uiState.gameDetails!!

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(260.dp)
                    ) {
                        AsyncImage(
                            model = gameDetails.bannerUrl,
                            contentDescription = "${gameDetails.title} banner",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )

                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(
                                            Color.Black.copy(alpha = 0.25f),
                                            backgroundColor.copy(alpha = 0.65f),
                                            backgroundColor
                                        )
                                    )
                                )
                        )
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                            .offset(y = (-36).dp),
                        verticalAlignment = Alignment.Bottom
                    ) {
                        AsyncImage(
                            model = gameDetails.coverUrl,
                            contentDescription = gameDetails.title,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .width(110.dp)
                                .height(155.dp)
                                .clip(RoundedCornerShape(10.dp))
                        )

                        Spacer(modifier = Modifier.width(14.dp))

                        Column(
                            modifier = Modifier.padding(bottom = 4.dp)
                        ) {
                            Text(
                                text = gameDetails.title,
                                style = MaterialTheme.typography.headlineSmall,
                                color = Color.White
                            )
                            Text(
                                text = "Release Year: ${gameDetails.releaseYear}",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.LightGray
                            )
                            Text(
                                text = "Developer: ${gameDetails.developer}",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.LightGray
                            )
                            Text(
                                text = gameDetails.genres.joinToString(" • "),
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.LightGray
                            )
                            Text(
                                text = "★ ${gameDetails.rating}",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.LightGray
                            )
                        }
                    }

                    if (uiState.isInLibrary) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            LibraryFilters.forEach { filter ->
                                val isSelected = selectedFilter == filter
                                Surface(
                                    shape = CircleShape,
                                    color = if (isSelected) Color(0xFF6348F8) else Color(0xFF1C1C22),
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(CircleShape)
                                        .clickable {
                                            selectedFilter = filter
                                            viewModel.onStatusSelected(gameDetails.id, filter)
                                        }
                                ) {
                                    Text(
                                        text = filter,
                                        color = if (isSelected) Color.White else Color(0xFFB0B0B8),
                                        fontSize = 14.sp,
                                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 9.dp)
                                    )
                                }
                            }
                        }

                        UserRatingCard(
                            rating = selectedRating,
                            onRatingSelected = { newRating ->
                                selectedRating = newRating
                                viewModel.onRatingSelected(gameDetails.id, newRating)
                            }
                        )
                    }
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp)
                    ) {
                        Text(
                            text = "About",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        Text(
                            text = gameDetails.description.orEmpty().ifBlank { "No description available." },
                            style = MaterialTheme.typography.bodyMedium.copy(
                                lineHeight = 22.sp
                            ),
                            color = Color.LightGray
                        )
                    }

                    Row(
                        modifier = modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.End
                    ) {
                        Button(
                            onClick = { if (uiState.isInLibrary) viewModel.onRemoveGameClick(game) else viewModel.onAddGameClick(game) },
                            modifier = Modifier
                                .width(210.dp)
                                .height(48.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (uiState.isInLibrary) Color(0xFFE53935) else Color(0xFF6348F8),
                                contentColor = Color.White
                            )
                        ) {
                            Text(
                                text = if (uiState.isInLibrary) "Remove from Library" else "Add to Library",
                            )
                        }
                    }
                }
                else -> {
                    Text(
                        text = "No game details found",
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
        }

        IconButton(
            onClick = onBackClick,
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(start = 12.dp, top = 36.dp)
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_arrow_back),
                contentDescription = "Back",
                tint = Color.White
            )
        }
    }
}

@Composable
fun UserRatingCard(
    rating: Double,
    onRatingSelected: (Double) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = Color(0xFF1C1C22),
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        Column(
            modifier = Modifier.padding(vertical = 14.dp, horizontal = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "YOUR RATING",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.2.sp,
                color = Color(0xFFB0B0B8)
            )

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                (1..5).forEach { starIndex ->
                    val starValue = starIndex.toDouble()
                    val isFilled = rating >= starValue
                    Icon(
                        imageVector = if (isFilled) Icons.Rounded.Star else Icons.Rounded.StarOutline,
                        contentDescription = "Rate $starIndex stars",
                        tint = if (isFilled) Color(0xFFFFC107) else Color(0xFF4A4A55),
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .clickable {
                                val newRating = if (rating == starValue) 0.0 else starValue
                                onRatingSelected(newRating)
                            }
                    )
                }
            }
        }
    }
}