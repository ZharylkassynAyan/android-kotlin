package com.example.gamevault.presentation

import androidx.annotation.StringRes
import com.example.gamevault.domain.model.Game

sealed interface GameUiState {
    data object Loading : GameUiState
    data class Error(@StringRes val messageRes: Int) : GameUiState
    data class Success(
        val games: List<Game>,
        val allGames: List<Game> = games,
        val genres: List<String>,
        val searchQuery: String = "",
        val selectedGenre: String,
        val isOffline: Boolean = false
    ) : GameUiState
}
