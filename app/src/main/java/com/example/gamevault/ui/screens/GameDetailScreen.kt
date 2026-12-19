package com.example.gamevault.ui.screens

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.gamevault.R
import com.example.gamevault.domain.model.Game
import com.example.gamevault.presentation.FavouritesUiState
import com.example.gamevault.presentation.FavouritesViewModel
import com.example.gamevault.presentation.GameUiState
import com.example.gamevault.presentation.GameViewModel
import com.example.gamevault.ui.components.EmptyState
import com.example.gamevault.ui.components.FavouriteButton
import com.example.gamevault.ui.components.InfoCard
import com.example.gamevault.ui.components.MessageEffect
import com.example.gamevault.ui.components.SectionHeader
import com.example.gamevault.ui.previewGames
import com.example.gamevault.ui.theme.GameVaultTheme
import com.example.gamevault.ui.theme.Spacing

@Composable
fun GameDetailRoute(
    gameViewModel: GameViewModel,
    favouritesViewModel: FavouritesViewModel,
    gameId: Int,
    onBackClick: () -> Unit
) {
    val gamesState by gameViewModel.uiState.collectAsStateWithLifecycle()
    val favouritesState by favouritesViewModel.state.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) { favouritesViewModel.logScreen("game_details") }
    MessageEffect(favouritesViewModel.messages, snackbarHostState)

    val game = (gamesState as? GameUiState.Success)?.allGames?.find { it.id == gameId }

    GameDetailScreen(
        game = game,
        isLoading = gamesState is GameUiState.Loading,
        isFavourite = gameId in (favouritesState as? FavouritesUiState.Success)?.ids.orEmpty(),
        snackbarHostState = snackbarHostState,
        onBackClick = onBackClick,
        onToggleFavourite = { game?.let(favouritesViewModel::onFavouriteClick) }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GameDetailScreen(
    game: Game?,
    isFavourite: Boolean,
    onBackClick: () -> Unit,
    onToggleFavourite: () -> Unit,
    modifier: Modifier = Modifier,
    isLoading: Boolean = false,
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() }
) {
    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.detail_title)) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.action_back)
                        )
                    }
                },
                actions = {
                    if (game != null) {
                        FavouriteButton(
                            isFavourite = isFavourite,
                            gameTitle = game.title,
                            onClick = onToggleFavourite
                        )
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        when {
            isLoading -> Box(
                modifier = Modifier.padding(innerPadding).fillMaxSize(),
                contentAlignment = Alignment.Center
            ) { CircularProgressIndicator() }

            game == null -> EmptyState(
                icon = Icons.Default.Info,
                title = stringResource(R.string.detail_not_found_title),
                message = stringResource(R.string.detail_not_found_message),
                modifier = Modifier.padding(innerPadding).fillMaxSize()
            )

            else -> Column(
                modifier = Modifier
                    .padding(innerPadding)
                    .verticalScroll(rememberScrollState())
            ) {
                Image(
                    painter = painterResource(id = game.imageRes),
                    contentDescription = stringResource(R.string.cover_art, game.title),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(240.dp)
                )
                Column(modifier = Modifier.padding(Spacing.md)) {
                    Text(
                        text = game.title,
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
                        modifier = Modifier.padding(top = Spacing.md)
                    ) {
                        InfoCard(
                            label = stringResource(R.string.detail_rating),
                            value = "${game.rating}",
                            modifier = Modifier.weight(1f)
                        )
                        InfoCard(
                            label = stringResource(R.string.detail_year),
                            value = "${game.releaseYear}",
                            modifier = Modifier.weight(1f)
                        )
                        InfoCard(
                            label = stringResource(R.string.detail_genre),
                            value = game.genre,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    SectionHeader(
                        text = stringResource(R.string.detail_about),
                        modifier = Modifier.padding(top = Spacing.lg)
                    )
                    ExpandableText(
                        text = game.description,
                        modifier = Modifier.padding(top = Spacing.sm)
                    )
                }
            }
        }
    }
}

// Long text is cut to three lines. The button appears only when something is really cut.
@Composable
private fun ExpandableText(text: String, modifier: Modifier = Modifier) {
    var expanded by rememberSaveable { mutableStateOf(false) }
    var overflowing by remember { mutableStateOf(false) }

    Column(modifier = modifier.animateContentSize()) {
        Text(
            text = text,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = if (expanded) Int.MAX_VALUE else 3,
            overflow = TextOverflow.Ellipsis,
            onTextLayout = { if (!expanded) overflowing = it.hasVisualOverflow }
        )
        if (overflowing || expanded) {
            TextButton(onClick = { expanded = !expanded }) {
                Text(stringResource(if (expanded) R.string.detail_show_less else R.string.detail_read_more))
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun GameDetailScreenPreview() {
    GameVaultTheme {
        GameDetailScreen(game = previewGames[1], isFavourite = true, onBackClick = {}, onToggleFavourite = {})
    }
}

@Preview(showBackground = true)
@Composable
fun GameDetailScreenDarkPreview() {
    GameVaultTheme(darkTheme = true) {
        GameDetailScreen(game = previewGames[2], isFavourite = false, onBackClick = {}, onToggleFavourite = {})
    }
}

@Preview(showBackground = true)
@Composable
fun GameDetailScreenNotFoundPreview() {
    GameVaultTheme {
        GameDetailScreen(game = null, isFavourite = false, onBackClick = {}, onToggleFavourite = {})
    }
}
