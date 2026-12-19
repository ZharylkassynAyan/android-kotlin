package com.example.gamevault.ui.screens

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyGridItemSpanScope
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.gamevault.R
import com.example.gamevault.domain.model.Game
import com.example.gamevault.domain.usecase.FilterGamesUseCase
import com.example.gamevault.presentation.FavouritesUiState
import com.example.gamevault.presentation.FavouritesViewModel
import com.example.gamevault.presentation.GameUiState
import com.example.gamevault.presentation.GameViewModel
import com.example.gamevault.presentation.LocationUiState
import com.example.gamevault.presentation.LocationViewModel
import com.example.gamevault.presentation.SettingsViewModel
import com.example.gamevault.ui.components.EmptyState
import com.example.gamevault.ui.components.GameBottomBar
import com.example.gamevault.ui.components.GameCard
import com.example.gamevault.ui.components.GenreChip
import com.example.gamevault.ui.components.MessageEffect
import com.example.gamevault.ui.components.RegionalWorkshopSection
import com.example.gamevault.ui.components.SectionHeader
import com.example.gamevault.ui.previewGames
import com.example.gamevault.ui.theme.GameVaultTheme
import com.example.gamevault.ui.theme.Spacing

// ROUTE: the only place that knows the ViewModels.
@Composable
fun LibraryRoute(
    gameViewModel: GameViewModel,
    favouritesViewModel: FavouritesViewModel,
    locationViewModel: LocationViewModel,
    settingsViewModel: SettingsViewModel,
    onGameClick: (Int) -> Unit,
    onFavouritesClick: () -> Unit,
    onSignedOut: () -> Unit
) {
    val uiState by gameViewModel.uiState.collectAsStateWithLifecycle()
    val locationUiState by locationViewModel.locationUiState.collectAsStateWithLifecycle()
    val favouritesState by favouritesViewModel.state.collectAsStateWithLifecycle()
    val darkSetting by settingsViewModel.darkTheme.collectAsStateWithLifecycle()
    val isDark = darkSetting ?: isSystemInDarkTheme()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) { favouritesViewModel.logScreen("library") }
    MessageEffect(favouritesViewModel.messages, snackbarHostState)

    LibraryScreen(
        uiState = uiState,
        locationUiState = locationUiState,
        favouriteIds = (favouritesState as? FavouritesUiState.Success)?.ids.orEmpty(),
        isDarkTheme = isDark,
        snackbarHostState = snackbarHostState,
        onSearchChange = gameViewModel::onSearchChange,
        onGenreSelected = gameViewModel::onGenreSelected,
        onFavouriteClick = favouritesViewModel::onFavouriteClick,
        onGameClick = onGameClick,
        onRetry = gameViewModel::onRetry,
        onFavouritesTabClick = onFavouritesClick,
        onFetchLocation = locationViewModel::fetchLocationAndCity,
        onPermissionDenied = locationViewModel::onPermissionDenied,
        onToggleTheme = { settingsViewModel.setDarkTheme(!isDark) },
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
    onSearchChange: (String) -> Unit,
    onGenreSelected: (String) -> Unit,
    onFavouriteClick: (Game) -> Unit,
    onGameClick: (Int) -> Unit,
    onRetry: () -> Unit,
    onFavouritesTabClick: () -> Unit,
    modifier: Modifier = Modifier,
    locationUiState: LocationUiState = LocationUiState.Idle,
    favouriteIds: Set<Int> = emptySet(),
    isDarkTheme: Boolean = false,
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() },
    onFetchLocation: (Context) -> Unit = {},
    onPermissionDenied: () -> Unit = {},
    onToggleTheme: () -> Unit = {},
    onSignOutClick: () -> Unit = {}
) {
    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.app_name)) },
                actions = {
                    var menuOpen by rememberSaveable { mutableStateOf(false) }
                    Box {
                        IconButton(onClick = { menuOpen = true }) {
                            Icon(
                                Icons.Default.Settings,
                                contentDescription = stringResource(R.string.action_settings)
                            )
                        }
                        DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        stringResource(
                                            if (isDarkTheme) R.string.action_light_theme
                                            else R.string.action_dark_theme
                                        )
                                    )
                                },
                                onClick = { menuOpen = false; onToggleTheme() }
                            )
                            DropdownMenuItem(
                                text = { Text(stringResource(R.string.action_sign_out)) },
                                onClick = { menuOpen = false; onSignOutClick() }
                            )
                        }
                    }
                }
            )
        },
        bottomBar = {
            GameBottomBar(
                isLibrarySelected = true,
                favouriteCount = favouriteIds.size,
                onLibraryClick = {},
                onFavouritesClick = onFavouritesTabClick
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
        ) {
            when (val state = uiState) {
                is GameUiState.Loading -> CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))

                is GameUiState.Error -> EmptyState(
                    icon = Icons.Default.Info,
                    title = stringResource(R.string.error_title),
                    message = stringResource(state.messageRes),
                    modifier = Modifier.fillMaxSize(),
                    actionText = stringResource(R.string.action_retry),
                    onActionClick = onRetry
                )

                is GameUiState.Success -> LibraryContent(
                    state = state,
                    locationUiState = locationUiState,
                    favouriteIds = favouriteIds,
                    onSearchChange = onSearchChange,
                    onGenreSelected = onGenreSelected,
                    onFavouriteClick = onFavouriteClick,
                    onGameClick = onGameClick,
                    onFetchLocation = onFetchLocation,
                    onPermissionDenied = onPermissionDenied
                )
            }
        }
    }
}

// Cards in a grid: one column on a phone, two or three in landscape, so nothing gets cut off.
@Composable
private fun LibraryContent(
    state: GameUiState.Success,
    locationUiState: LocationUiState,
    favouriteIds: Set<Int>,
    onSearchChange: (String) -> Unit,
    onGenreSelected: (String) -> Unit,
    onFavouriteClick: (Game) -> Unit,
    onGameClick: (Int) -> Unit,
    onFetchLocation: (Context) -> Unit,
    onPermissionDenied: () -> Unit
) {
    val fullWidth: LazyGridItemSpanScope.() -> GridItemSpan = { GridItemSpan(maxLineSpan) }

    LazyVerticalGrid(
        columns = GridCells.Adaptive(minSize = 300.dp),
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(Spacing.md),
        horizontalArrangement = Arrangement.spacedBy(Spacing.md),
        verticalArrangement = Arrangement.spacedBy(Spacing.md)
    ) {
        if (state.isOffline) {
            item(key = "offline", span = fullWidth) {
                Text(
                    text = stringResource(R.string.offline_banner),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier
                        .animateItem()
                        .fillMaxWidth()
                        .clip(MaterialTheme.shapes.small)
                        .background(MaterialTheme.colorScheme.primaryContainer)
                        .padding(Spacing.md)
                )
            }
        }

        item(key = "search", span = fullWidth) {
            // The text lives here so typing never waits for the ViewModel; the ViewModel only filters.
            var text by rememberSaveable { mutableStateOf(state.searchQuery) }
            OutlinedTextField(
                value = text,
                onValueChange = { text = it; onSearchChange(it) },
                placeholder = { Text(stringResource(R.string.search_hint)) },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                singleLine = true,
                shape = MaterialTheme.shapes.large,
                modifier = Modifier.fillMaxWidth()
            )
        }

        item(key = "workshop", span = fullWidth) {
            RegionalWorkshopSection(
                locationUiState = locationUiState,
                onFetchLocation = onFetchLocation,
                onPermissionDenied = onPermissionDenied
            )
        }

        item(key = "genres", span = fullWidth) {
            Column {
                SectionHeader(text = stringResource(R.string.section_genres))
                Spacer(modifier = Modifier.height(Spacing.sm))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                    items(state.genres, key = { it }) { genre ->
                        GenreChip(
                            text = if (genre == FilterGamesUseCase.ALL) stringResource(R.string.genre_all) else genre,
                            selected = genre == state.selectedGenre,
                            onClick = { onGenreSelected(genre) }
                        )
                    }
                }
            }
        }

        item(key = "all-games", span = fullWidth) {
            SectionHeader(text = stringResource(R.string.section_all_games))
        }

        if (state.games.isEmpty()) {
            item(key = "empty", span = fullWidth) {
                EmptyState(
                    icon = Icons.Default.Search,
                    title = stringResource(R.string.library_empty_title),
                    message = stringResource(R.string.library_empty_message)
                )
            }
        } else {
            items(state.games, key = { it.id }) { game ->
                GameCard(
                    game = game,
                    isFavourite = game.id in favouriteIds,
                    onClick = { onGameClick(game.id) },
                    onFavouriteClick = { onFavouriteClick(game) },
                    modifier = Modifier.animateItem()
                )
            }
        }
    }
}

// ---------- Previews: fake UiState objects, no ViewModel ----------
private val contentState = GameUiState.Success(
    games = previewGames,
    genres = listOf("All", "Action RPG", "Roguelike"),
    selectedGenre = "All"
)

@Composable
private fun PreviewLibrary(state: GameUiState, darkTheme: Boolean = false) {
    GameVaultTheme(darkTheme = darkTheme) {
        LibraryScreen(
            uiState = state,
            favouriteIds = setOf(1),
            isDarkTheme = darkTheme,
            onSearchChange = {}, onGenreSelected = {}, onFavouriteClick = {},
            onGameClick = {}, onRetry = {}, onFavouritesTabClick = {}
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
fun LibraryErrorPreview() = PreviewLibrary(GameUiState.Error(R.string.error_load_games))

@Preview(showBackground = true)
@Composable
fun LibraryOfflineDarkPreview() = PreviewLibrary(contentState.copy(isOffline = true), darkTheme = true)
