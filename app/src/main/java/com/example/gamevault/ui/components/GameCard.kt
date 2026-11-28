package com.example.gamevault.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.BiasAlignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.gamevault.R
import com.example.gamevault.ui.model.GameUiModel
import com.example.gamevault.ui.theme.StarGold

//Reference: GenAI see prompt (03)
@Composable
fun GameCard (
    modifier: Modifier = Modifier,
    game: GameUiModel,
    isInLibrary: Boolean = false,
    onAddClick: ((GameUiModel) -> Unit)? = null,
    onRemoveClick: (GameUiModel) -> Unit = {},
    onGameClick: (GameUiModel) -> Unit = {}
) {
    Column(
        modifier = modifier
            .width(150.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surfaceContainer)
    ) {
        AsyncImage(
            model = game.coverUrl,
            contentDescription = game.title,
            placeholder = painterResource(id = R.drawable.ic_videogame_placeholder),
            error = painterResource(id = R.drawable.ic_videogame_placeholder),
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxWidth()
                .height(185.dp)
                .background(MaterialTheme.colorScheme.surfaceContainerHighest)
                .clickable { (onGameClick(game)) }
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text (
                text = game.title,
                color = MaterialTheme.colorScheme.onSurface,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Row (
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon (
                    painter = painterResource(id = R.drawable.ic_star_outline),
                    contentDescription = stringResource(R.string.star),
                    tint = StarGold,
                    modifier = Modifier.size(18.dp)
                )

                val yoursText = stringResource(R.string.yours)
                val ratingAnnotatedString = buildAnnotatedString {
                    withStyle(SpanStyle(fontSize = 15.sp)) {
                        append("${game.rating}")
                    }
                    if (isInLibrary && game.userRating != null) {
                        withStyle(SpanStyle(fontSize = 12.sp)) {
                            append(" ")
                            append("${game.userRating}")
                            append(" ")
                            append(yoursText)
                        }
                    }
                }

                Text(
                    text = ratingAnnotatedString,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 15.sp
                )

                Spacer(modifier = Modifier.weight(1f))

                IconButton(
                    onClick = { if (isInLibrary) onRemoveClick(game) else onAddClick?.invoke(game) },
                    modifier = Modifier.size(24.dp)
                ) {
                    Icon (
                        painter = if (isInLibrary) painterResource(id = R.drawable.ic_delete) else painterResource(id = R.drawable.ic_add_circle),
                        contentDescription = if (isInLibrary) stringResource(R.string.remove_from_library) else stringResource(R.string.add_to_library),
                        tint = if(isInLibrary) MaterialTheme.colorScheme.errorContainer else MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}