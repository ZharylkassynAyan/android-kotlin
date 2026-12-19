package com.example.gamevault.viewmodel

import com.example.gamevault.domain.model.Game

sealed interface GameUiState {
    data object Loading : GameUiState
    data class Error(val message: String) : GameUiState
    data class Success(
        val games: List<Game>,
        val allGames: List<Game> = emptyList(),
        val favouriteGames: List<Game> = emptyList(),
        val genres: List<String> = listOf("All"),
        val searchQuery: String = "",
        val selectedGenre: String = "All",
        val favouriteIds: Set<Int> = emptySet()
    ) : GameUiState
}

typealias GamesUiState = GameUiState
