package com.example.gamevault.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.gamevault.domain.model.Favourite
import com.example.gamevault.domain.model.Game
import com.example.gamevault.presentation.FavouritesUiState
import com.example.gamevault.presentation.FavouritesViewModel
import com.example.gamevault.ui.components.EmptyState
import com.example.gamevault.ui.components.GameBottomBar
import com.example.gamevault.ui.components.GameCard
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

    LaunchedEffect(Unit) { favouritesViewModel.logScreen("favourites") }

    FavouritesScreen(
        state = state,
        onBackClick = onBackClick,
        onGameClick = onGameClick,
        onFavouriteClick = favouritesViewModel::onFavouriteClick,
        onPlayedChange = favouritesViewModel::onPlayedChange
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FavouritesScreen(
    state: FavouritesUiState,
    onBackClick: () -> Unit,
    onGameClick: (Int) -> Unit,
    onFavouriteClick: (Game) -> Unit,
    onPlayedChange: (Int, Boolean) -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Favourites") },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Go back")
                    }
                }
            )
        },
        bottomBar = {
            GameBottomBar(
                isLibrarySelected = false,
                favouriteCount = (state as? FavouritesUiState.Success)?.ids?.size ?: 0,
                onLibraryClick = onBackClick,
                onFavouritesClick = {}
            )
        }
    ) { innerPadding ->
        when (state) {
            FavouritesUiState.Loading -> {
                Box(
                    modifier = Modifier.padding(innerPadding).fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }

            is FavouritesUiState.Error -> {
                EmptyState(
                    icon = Icons.Default.Info,
                    title = "Something went wrong",
                    message = state.message,
                    modifier = Modifier.padding(innerPadding).fillMaxSize()
                )
            }

            is FavouritesUiState.Success -> {
                Column(
                    modifier = Modifier
                        .padding(innerPadding)
                        .padding(horizontal = Spacing.md)
                ) {
                    SectionHeader(text = "Your favourite games")
                    Spacer(modifier = Modifier.height(Spacing.sm))

                    if (state.favourites.isEmpty()) {
                        EmptyState(
                            icon = Icons.Default.Favorite,
                            title = "No favourites yet",
                            message = "Tap the heart on any game to save it here.",
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(Spacing.md),
                            contentPadding = PaddingValues(bottom = Spacing.md)
                        ) {
                            items(state.favourites, key = { it.game.id }) { favourite ->
                                Column {
                                    GameCard(
                                        game = favourite.game,
                                        isFavourite = true,
                                        onClick = { onGameClick(favourite.game.id) },
                                        onFavouriteClick = { onFavouriteClick(favourite.game) }
                                    )
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Checkbox(
                                            checked = favourite.played,
                                            onCheckedChange = { onPlayedChange(favourite.game.id, it) }
                                        )
                                        Text(
                                            text = "Played",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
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
        FavouritesScreen(state, {}, {}, {}, { _, _ -> })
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
fun FavouritesErrorPreview() =
    PreviewFavourites(FavouritesUiState.Error("Could not load your favourites. Check your connection."))

@Preview(showBackground = true)
@Composable
fun FavouritesEmptyDarkPreview() = PreviewFavourites(FavouritesUiState.Success(emptyList()), darkTheme = true)
