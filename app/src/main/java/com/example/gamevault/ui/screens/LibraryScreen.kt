package com.example.gamevault.ui.screens

import android.content.Context
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.gamevault.domain.model.Game
import com.example.gamevault.presentation.FavouritesUiState
import com.example.gamevault.presentation.FavouritesViewModel
import com.example.gamevault.ui.components.EmptyState
import com.example.gamevault.ui.components.GameBottomBar
import com.example.gamevault.ui.components.GameCard
import com.example.gamevault.ui.components.GenreChip
import com.example.gamevault.ui.components.RegionalWorkshopSection
import com.example.gamevault.ui.components.SectionHeader
import com.example.gamevault.ui.previewGames
import com.example.gamevault.ui.theme.GameVaultTheme
import com.example.gamevault.ui.theme.Spacing
import com.example.gamevault.viewmodel.GameUiState
import com.example.gamevault.viewmodel.GameViewModel
import com.example.gamevault.viewmodel.LocationUiState

// ROUTE: the only place that knows the ViewModel.
@Composable
fun LibraryRoute(
    gameViewModel: GameViewModel,
    favouritesViewModel: FavouritesViewModel,
    onGameClick: (Int) -> Unit,
    onFavouritesClick: () -> Unit,
    onSignedOut: () -> Unit
) {
    val uiState by gameViewModel.uiState.collectAsStateWithLifecycle()
    val locationUiState by gameViewModel.locationUiState.collectAsStateWithLifecycle()
    val favouritesState by favouritesViewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) { favouritesViewModel.logScreen("library") }

    val favouriteIds = (favouritesState as? FavouritesUiState.Success)?.ids.orEmpty()

    LibraryScreen(
        uiState = uiState,
        locationUiState = locationUiState,
        favouriteIds = favouriteIds,
        onSearchChange = gameViewModel::onSearchChange,
        onGenreSelected = gameViewModel::onGenreSelected,
        onFavouriteClick = { game -> favouritesViewModel.onFavouriteClick(game) },
        onGameClick = onGameClick,
        onRetry = gameViewModel::onRetry,
        onFavouritesTabClick = onFavouritesClick,
        onFetchLocation = gameViewModel::fetchLocationAndCity,
        onPermissionDenied = gameViewModel::onPermissionDenied,
        onSignOutClick = {
            gameViewModel.signOut()
            onSignedOut()
        }
    )
}

// SCREEN: stateless. Gets state + lambdas, no ViewModel, no logic.
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LibraryScreen(
    uiState: GameUiState,
    locationUiState: LocationUiState = LocationUiState.Idle,
    favouriteIds: Set<Int> = emptySet(),
    onSearchChange: (String) -> Unit,
    onGenreSelected: (String) -> Unit,
    onFavouriteClick: (Game) -> Unit,
    onGameClick: (Int) -> Unit,
    onRetry: () -> Unit,
    onFavouritesTabClick: () -> Unit,
    onFetchLocation: (Context) -> Unit = {},
    onPermissionDenied: () -> Unit = {},
    onSignOutClick: () -> Unit = {}
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("GameVault") },
                actions = { TextButton(onClick = onSignOutClick) { Text("Sign out") } }
            )
        },
        bottomBar = {
            GameBottomBar(
                isLibrarySelected = true,
                favouriteCount = favouriteIds.size,
                onLibraryClick = {},
                onFavouritesClick = onFavouritesTabClick
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
        ) {
            when (val state = uiState) {
                is GameUiState.Loading -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }
                is GameUiState.Error -> {
                    EmptyState(
                        icon = Icons.Default.Info,
                        title = "Something went wrong",
                        message = state.message,
                        modifier = Modifier.fillMaxSize(),
                        actionText = "Retry",
                        onActionClick = onRetry
                    )
                }
                is GameUiState.Success -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = Spacing.md)
                    ) {
                        OutlinedTextField(
                            value = state.searchQuery,
                            onValueChange = onSearchChange,
                            placeholder = { Text("Search games") },
                            leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search") },
                            singleLine = true,
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(modifier = Modifier.height(Spacing.sm))

                        RegionalWorkshopSection(
                            locationUiState = locationUiState,
                            onFetchLocation = onFetchLocation,
                            onPermissionDenied = onPermissionDenied
                        )

                        Spacer(modifier = Modifier.height(Spacing.sm))
                        SectionHeader(text = "Genres")

                        LazyRow(horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                            items(state.genres) { genre ->
                                GenreChip(
                                    text = genre,
                                    selected = genre == state.selectedGenre,
                                    onClick = { onGenreSelected(genre) }
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(Spacing.sm))
                        SectionHeader(text = "All games")
                        Spacer(modifier = Modifier.height(Spacing.sm))

                        if (state.games.isEmpty()) {
                            EmptyState(
                                icon = Icons.Default.Search,
                                title = "No games found",
                                message = "Try a different search or pick another genre.",
                                modifier = Modifier.fillMaxSize()
                            )
                        } else {
                            LazyColumn(
                                verticalArrangement = Arrangement.spacedBy(Spacing.md),
                                contentPadding = PaddingValues(bottom = Spacing.md)
                            ) {
                                items(state.games, key = { it.id }) { game ->
                                    GameCard(
                                        game = game,
                                        isFavourite = game.id in favouriteIds,
                                        onClick = { onGameClick(game.id) },
                                        onFavouriteClick = { onFavouriteClick(game) }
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

// ---------- Previews: fake UiState objects, no ViewModel ----------
private val contentState = GameUiState.Success(
    games = previewGames,
    genres = listOf("All", "Action RPG", "Roguelike"),
    searchQuery = "",
    selectedGenre = "All"
)

@Composable
private fun PreviewLibrary(state: GameUiState, darkTheme: Boolean = false) {
    GameVaultTheme(darkTheme = darkTheme) {
        LibraryScreen(
            uiState = state,
            favouriteIds = setOf(1),
            onSearchChange = {}, onGenreSelected = {}, onFavouriteClick = {},
            onGameClick = {}, onRetry = {}, onFavouritesTabClick = {},
            onSignOutClick = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
fun LibraryLoadingPreview() = PreviewLibrary(GameUiState.Loading)

@Preview(showBackground = true)
@Composable
fun LibraryContentPreview() = PreviewLibrary(contentState)

@Preview(showBackground = true)
@Composable
fun LibraryEmptyPreview() = PreviewLibrary(contentState.copy(games = emptyList(), searchQuery = "zzz"))

@Preview(showBackground = true)
@Composable
fun LibraryErrorPreview() =
    PreviewLibrary(GameUiState.Error("Could not load games."))

@Preview(showBackground = true)
@Composable
fun LibraryContentDarkPreview() = PreviewLibrary(contentState, darkTheme = true)
