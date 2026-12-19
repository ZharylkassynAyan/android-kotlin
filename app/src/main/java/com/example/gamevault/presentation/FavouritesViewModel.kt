package com.example.gamevault.presentation

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.gamevault.domain.model.Favourite
import com.example.gamevault.domain.model.Game
import com.example.gamevault.domain.repository.FavouritesRepository
import com.google.firebase.analytics.FirebaseAnalytics
import com.google.firebase.analytics.logEvent
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface FavouritesUiState {
    data object Loading : FavouritesUiState
    data class Error(val message: String) : FavouritesUiState
    data class Success(val favourites: List<Favourite>) : FavouritesUiState {
        val ids: Set<Int> get() = favourites.map { it.game.id }.toSet()
    }
}

class FavouritesViewModel(
    private val repository: FavouritesRepository,
    private val analytics: FirebaseAnalytics
) : ViewModel() {

    // Live list: Firestore snapshots -> UiState. Errors are caught and shown.
    // ponytail: no Retry button. The listener restarts after the screen was left for 5+ seconds.
    val state: StateFlow<FavouritesUiState> = repository.observeFavourites()
        .map<List<Favourite>, FavouritesUiState> { FavouritesUiState.Success(it) }
        .catch { emit(FavouritesUiState.Error("Could not load your favourites. Check your connection.")) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), FavouritesUiState.Loading)

    fun onFavouriteClick(game: Game) {
        val current = (state.value as? FavouritesUiState.Success)?.favourites.orEmpty()
        val isFavourite = current.any { it.game.id == game.id }

        viewModelScope.launch {
            try {
                if (isFavourite) {
                    repository.remove(game.id)
                } else {
                    analytics.logEvent("favourite_added") { param("genre", game.genre) }
                    repository.add(game)
                }
            } catch (e: Exception) {
                // ponytail: write errors are only logged, no snackbar
                Log.e("GameVault", "Favourite write failed", e)
            }
        }
    }

    fun onPlayedChange(gameId: Int, played: Boolean) {
        analytics.logEvent("game_played_toggled") { param("played", if (played) "yes" else "no") }
        viewModelScope.launch {
            try {
                repository.setPlayed(gameId, played)
            } catch (e: Exception) {
                Log.e("GameVault", "Played update failed", e)
            }
        }
    }

    // ponytail: screen views for all screens are logged here, since this VM exists on all three.
    fun logScreen(name: String) {
        analytics.logEvent(FirebaseAnalytics.Event.SCREEN_VIEW) {
            param(FirebaseAnalytics.Param.SCREEN_NAME, name)
        }
    }
}
