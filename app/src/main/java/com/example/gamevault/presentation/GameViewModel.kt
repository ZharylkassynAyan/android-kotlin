package com.example.gamevault.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.gamevault.R
import com.example.gamevault.domain.repository.AuthRepository
import com.example.gamevault.domain.repository.GameRepository
import com.example.gamevault.domain.usecase.FilterGamesUseCase
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class GameViewModel(
    private val repository: GameRepository,
    private val authRepository: AuthRepository,
    private val filterGames: FilterGamesUseCase
) : ViewModel() {

    private enum class Refresh { Loading, Done, Failed }

    private val query = MutableStateFlow("")
    private val genre = MutableStateFlow(FilterGamesUseCase.ALL)
    private val refresh = MutableStateFlow(Refresh.Loading)

    // Saved games + search + genre + network status -> one UiState.
    // Saved games are shown even when the network fails, so the app works offline.
    val uiState: StateFlow<GameUiState> = combine(
        repository.observeGames(), query, genre, refresh
    ) { games, searchQuery, selectedGenre, refreshState ->
        when {
            games.isNotEmpty() || refreshState == Refresh.Done -> GameUiState.Success(
                games = filterGames(games, searchQuery, selectedGenre),
                allGames = games,
                genres = filterGames.genres(games),
                searchQuery = searchQuery,
                selectedGenre = selectedGenre,
                isOffline = refreshState == Refresh.Failed
            )
            refreshState == Refresh.Failed -> GameUiState.Error(R.string.error_load_games)
            else -> GameUiState.Loading
        }
    }
        .catch { emit(GameUiState.Error(R.string.error_load_games)) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), GameUiState.Loading)

    init {
        refreshGames()
    }

    fun onSearchChange(text: String) {
        query.value = text
    }

    fun onGenreSelected(selected: String) {
        genre.value = selected
    }

    fun onRetry() = refreshGames()

    fun signOut() = authRepository.signOut()

    private fun refreshGames() {
        viewModelScope.launch {
            refresh.value = Refresh.Loading
            refresh.value = try {
                repository.refresh()
                Refresh.Done
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Refresh.Failed
            }
        }
    }
}
