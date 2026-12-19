package com.example.gamevault.ui.components

import androidx.compose.animation.Crossfade
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.example.gamevault.R

// One heart for the card and the detail screen. IconButton is 48 dp by default.
@Composable
fun FavouriteButton(
    isFavourite: Boolean,
    gameTitle: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    IconButton(onClick = onClick, modifier = modifier) {
        Crossfade(targetState = isFavourite, label = "favourite") { favourite ->
            Icon(
                imageVector = if (favourite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                contentDescription = stringResource(
                    if (favourite) R.string.remove_favourite else R.string.add_favourite,
                    gameTitle
                ),
                tint = if (favourite) MaterialTheme.colorScheme.primary
                else MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
