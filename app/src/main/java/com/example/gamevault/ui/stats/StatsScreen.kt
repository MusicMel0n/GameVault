package com.example.gamevault.ui.stats

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.gamevault.R
import com.example.gamevault.data.local.AppDatabase
import com.example.gamevault.data.remote.IgdbClient
import com.example.gamevault.data.repostiory.GameRepository
import com.example.gamevault.ui.model.GameUiModel
import com.example.gamevault.ui.theme.BacklogGray
import com.example.gamevault.ui.theme.CompletedGreen

@Composable
fun StatsScreen(
    modifier: Modifier = Modifier,
    onGameClick: (GameUiModel) -> Unit = {},
    viewModel: StatsViewModel = run {
        val context = LocalContext.current.applicationContext
        viewModel {
            val database = AppDatabase.getDatabase(context)
            val repository = GameRepository(
                api = IgdbClient.api,
                gameDao = database.gameDao()
            )
            StatsViewModel(repository)
        }
    }
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 16.dp, vertical = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = stringResource(R.string.your_stats),
            color = MaterialTheme.colorScheme.onBackground,
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = stringResource(R.string.all_time),
            color = MaterialTheme.colorScheme.outline,
            fontSize = 14.sp,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(22.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            StatMetricCard(
                icon = R.drawable.ic_grid_view,
                iconTint = MaterialTheme.colorScheme.primary,
                label = stringResource(R.string.total_games),
                value = formatGameCount(uiState.totalGames),
                modifier = Modifier.weight(1f)
            )
            StatMetricCard(
                icon = R.drawable.ic_check,
                iconTint = MaterialTheme.colorScheme.primary,
                label = stringResource(R.string.games_completed),
                value = formatGameCount(uiState.gamesCompleted),
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            StatMetricCard(
                icon = R.drawable.ic_star_outline,
                iconTint = MaterialTheme.colorScheme.primary,
                label = stringResource(R.string.avg_rating),
                value = uiState.avgRatingText,
                modifier = Modifier.weight(1f)
            )
            StatMetricCard(
                icon = R.drawable.ic_desktop_windows,
                iconTint = MaterialTheme.colorScheme.primary,
                label = stringResource(R.string.currently_playing),
                value = formatGameCount(uiState.currentlyPlaying),
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(28.dp))

        Text(
            text = stringResource(R.string.library_breakdown),
            color = MaterialTheme.colorScheme.onBackground,
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(16.dp))

        if (uiState.gamesInLibrary.isNotEmpty()) {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 24.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(24.dp)
                ) {
                    DonutChart(
                        completedPercent = uiState.completedPercent,
                        playingPercent = uiState.playingPercent,
                        backlogPercent = uiState.backlogPercent,
                        modifier = Modifier.size(140.dp)
                    )

                    Column(
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        BreakdownLegendItem(
                            percent = uiState.completedPercent,
                            label = stringResource(R.string.filter_completed),
                            labelColor = CompletedGreen
                        )
                        BreakdownLegendItem(
                            percent = uiState.playingPercent,
                            label = stringResource(R.string.filter_playing),
                            labelColor = MaterialTheme.colorScheme.primary
                        )
                        BreakdownLegendItem(
                            percent = uiState.backlogPercent,
                            label = stringResource(R.string.filter_backlog),
                            labelColor = BacklogGray
                        )
                    }
                }
            }
        } else {
            Text(
                text = stringResource(R.string.no_games_in_library_yet),
                color = MaterialTheme.colorScheme.outline,
                fontSize = 16.sp,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun StatMetricCard(
    @DrawableRes icon: Int,
    iconTint: Color,
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 18.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    painter = painterResource(icon),
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = label,
                    color = MaterialTheme.colorScheme.outline,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = value,
                color = MaterialTheme.colorScheme.onSurface,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun formatGameCount(count: Int): String {
    return if (count == 1) stringResource(R.string.single_game) else stringResource(R.string.games_count, count)
}

//Reference: GenAI see prompt (15)
@Composable
private fun DonutChart(
    completedPercent: Int,
    playingPercent: Int,
    backlogPercent: Int,
    modifier: Modifier = Modifier
) {
    val playingColor = MaterialTheme.colorScheme.primary
    val total = (completedPercent + playingPercent + backlogPercent).coerceAtLeast(1)
    val completedSweep = (completedPercent.toFloat() / total) * 360f
    val playingSweep = (playingPercent.toFloat() / total) * 360f
    val backlogSweep = (backlogPercent.toFloat() / total) * 360f

    Canvas(modifier = modifier) {
        val strokeWidth = 20.dp.toPx()
        val inset = strokeWidth / 2f
        val arcSize = Size(
            width = size.width - strokeWidth,
            height = size.height - strokeWidth
        )
        val topLeft = Offset(inset, inset)
        val strokeStyle = Stroke(width = strokeWidth, cap = StrokeCap.Butt)

        var startAngle = -90f

        if (completedSweep > 0f) {
            drawArc(
                color = CompletedGreen,
                startAngle = startAngle,
                sweepAngle = completedSweep,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = strokeStyle
            )
            startAngle += completedSweep
        }

        if (backlogSweep > 0f) {
            drawArc(
                color = BacklogGray,
                startAngle = startAngle,
                sweepAngle = backlogSweep,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = strokeStyle
            )
            startAngle += backlogSweep
        }

        if (playingSweep > 0f) {
            drawArc(
                color = playingColor,
                startAngle = startAngle,
                sweepAngle = playingSweep,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = strokeStyle
            )
        }
    }
}

@Composable
private fun BreakdownLegendItem(
    percent: Int,
    label: String,
    labelColor: Color
) {
    val percentColor = MaterialTheme.colorScheme.onSurface

    Text(
        text = buildAnnotatedString {
            withStyle(SpanStyle(color = percentColor, fontWeight = FontWeight.Bold)) {
                append("$percent% - ")
            }
            withStyle(SpanStyle(color = labelColor, fontWeight = FontWeight.Bold)) {
                append(label)
            }
        },
        fontSize = 16.sp
    )
}