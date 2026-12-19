package com.example.gamevault.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.gamevault.R
import com.example.gamevault.domain.model.Favourite
import com.example.gamevault.domain.model.Game
import com.example.gamevault.presentation.FavouritesUiState
import com.example.gamevault.presentation.FavouritesViewModel
import com.example.gamevault.ui.components.EmptyState
import com.example.gamevault.ui.components.GameBottomBar
import com.example.gamevault.ui.components.GameCard
import com.example.gamevault.ui.components.MessageEffect
import com.example.gamevault.ui.components.SectionHeader
import com.example.gamevault.ui.previewGames
import com.example.gamevault.ui.theme.GameVaultTheme
import com.example.gamevault.ui.theme.Spacing

@Composable
fun FavouritesRoute(
    favouritesViewModel: FavouritesViewModel,
    onBackClick: () -> Unit,
    onGameClick: (Int) -> Unit
) {
    val state by favouritesViewModel.state.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) { favouritesViewModel.logScreen("favourites") }
    MessageEffect(favouritesViewModel.messages, snackbarHostState)

    FavouritesScreen(
        state = state,
        snackbarHostState = snackbarHostState,
        onBackClick = onBackClick,
        onGameClick = onGameClick,
        onFavouriteClick = favouritesViewModel::onFavouriteClick,
        onPlayedChange = favouritesViewModel::onPlayedChange,
        onRetry = favouritesViewModel::onRetry
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FavouritesScreen(
    state: FavouritesUiState,
    onBackClick: () -> Unit,
    onGameClick: (Int) -> Unit,
    onFavouriteClick: (Game) -> Unit,
    onPlayedChange: (Int, Boolean) -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() }
) {
    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.favourites_title)) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.action_back)
                        )
                    }
                }
            )
        },
        bottomBar = {
            GameBottomBar(
                isLibrarySelected = false,
                favouriteCount = (state as? FavouritesUiState.Success)?.favourites?.size ?: 0,
                onLibraryClick = onBackClick,
                onFavouritesClick = {}
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
        ) {
            when (state) {
                FavouritesUiState.Loading ->
                    CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))

                is FavouritesUiState.Error -> EmptyState(
                    icon = Icons.Default.Info,
                    title = stringResource(R.string.error_title),
                    message = stringResource(state.messageRes),
                    modifier = Modifier.fillMaxSize(),
                    actionText = stringResource(R.string.action_retry),
                    onActionClick = onRetry
                )

                is FavouritesUiState.Success -> if (state.favourites.isEmpty()) {
                    EmptyState(
                        icon = Icons.Default.Favorite,
                        title = stringResource(R.string.favourites_empty_title),
                        message = stringResource(R.string.favourites_empty_message),
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    LazyVerticalGrid(
                        columns = GridCells.Adaptive(minSize = 300.dp),
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(Spacing.md),
                        horizontalArrangement = Arrangement.spacedBy(Spacing.md),
                        verticalArrangement = Arrangement.spacedBy(Spacing.md)
                    ) {
                        item(key = "header", span = { GridItemSpan(maxLineSpan) }) {
                            SectionHeader(text = stringResource(R.string.favourites_header))
                        }
                        items(state.favourites, key = { it.game.id }) { favourite ->
                            Column(modifier = Modifier.animateItem()) {
                                GameCard(
                                    game = favourite.game,
                                    isFavourite = true,
                                    onClick = { onGameClick(favourite.game.id) },
                                    onFavouriteClick = { onFavouriteClick(favourite.game) }
                                )
                                PlayedRow(
                                    played = favourite.played,
                                    onChange = { onPlayedChange(favourite.game.id, it) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

// The whole row is the touch target, not just the small box.
@Composable
private fun PlayedRow(played: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .toggleable(value = played, role = Role.Checkbox, onValueChange = onChange),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Checkbox(checked = played, onCheckedChange = null, modifier = Modifier.padding(horizontal = Spacing.sm))
        Text(
            text = stringResource(R.string.played),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

// ---------- Previews ----------
private val favourites = listOf(
    Favourite(previewGames[0], played = true),
    Favourite(previewGames[1], played = false)
)

@Composable
private fun PreviewFavourites(state: FavouritesUiState, darkTheme: Boolean = false) {
    GameVaultTheme(darkTheme = darkTheme) {
        FavouritesScreen(state, {}, {}, {}, { _, _ -> }, {})
    }
}

@Preview(showBackground = true)
@Composable
fun FavouritesContentPreview() = PreviewFavourites(FavouritesUiState.Success(favourites))

@Preview(showBackground = true)
@Composable
fun FavouritesLoadingPreview() = PreviewFavourites(FavouritesUiState.Loading)

@Preview(showBackground = true)
@Composable
fun FavouritesErrorPreview() = PreviewFavourites(FavouritesUiState.Error(R.string.error_load_favourites))

@Preview(showBackground = true)
@Composable
fun FavouritesEmptyDarkPreview() =
    PreviewFavourites(FavouritesUiState.Success(emptyList()), darkTheme = true)
